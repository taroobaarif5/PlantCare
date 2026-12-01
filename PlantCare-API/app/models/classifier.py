"""
PlantCare real AI inference engine (local, CPU, free/open-source models only).

Models
------
1. MobileNetV2 fine-tuned on PlantVillage (Kaggle "New Plant Diseases Dataset"), 38 classes, 95.4%
   reported eval accuracy (weights/plant_disease_mobilenetv2) - specific crop disease diagnosis.
2. OpenAI CLIP ViT-B/32 (weights/clip-vit-base-patch32)
   - plant / flower vs non-plant gating (unsupported images)
   - open-vocabulary species identification over app/models/catalog.py
   - zero-shot visible-health estimate for plants outside the 14 PlantVillage crops
3. Optional linear heads trained on Kaggle datasets with training/train_heads.py
   (weights/heads/flower_head.pt, weights/heads/disease_head.pt) on top of CLIP embeddings.

Nothing is random or hard-coded: every label comes from a model output, and low-confidence results
are reported as "uncertain" instead of being forced into a disease.
"""
import hashlib
import json
import threading
from typing import Any, Dict, List, Optional

import numpy as np
import torch
from PIL import Image

from app.config import (WEIGHTS_DIR, CLIP_DIR, DISEASE_MODEL_DIR, HEADS_DIR, BLUR_THRESHOLD,
                        PLANT_DOMAIN_THRESHOLD, SPECIES_MIN_CONFIDENCE, HEALTH_MIN_CONFIDENCE,
                        PV_MIN_CONFIDENCE, PV_MIN_CROP_MASS, ZERO_SHOT_DISEASE_MIN, SPECIES_PV_FUSION_WEIGHT,
                        DISTRACTOR_BIAS, HIGH_CONFIDENCE_THRESHOLD)
from app.models.catalog import CATALOG, PLANT_DOMAIN_PROMPTS, NON_PLANT_PROMPTS, UNKNOWN_DISTRACTORS
from app.models.disease_map import (PLANTVILLAGE_CLASSES, PLANTVILLAGE_CROPS,
                                    LEAF_CONDITION_PROMPTS, FLOWER_CONDITION_PROMPTS)
from app.services.image_processor import compute_blur_score

CLIP_LOGIT_SCALE = 100.0


def _species_templates(prompt: str, category: str) -> List[str]:
    if category == "Flower":
        return [f"a photo of a {prompt}.", f"a close-up photo of a {prompt} flower.", f"a photo of {prompt} flowers in a garden."]
    return [f"a photo of a {prompt}.", f"a photo of {prompt} leaves.", f"a photo of a {prompt}, a type of plant."]


class PlantCareEngine:
    def __init__(self):
        from transformers import CLIPModel, CLIPProcessor, AutoImageProcessor, AutoModelForImageClassification

        torch.set_num_threads(4)
        self.clip = CLIPModel.from_pretrained(str(CLIP_DIR)).eval()
        self.clip_proc = CLIPProcessor.from_pretrained(str(CLIP_DIR))
        self.pv_model = AutoModelForImageClassification.from_pretrained(str(DISEASE_MODEL_DIR)).eval()
        self.pv_proc = AutoImageProcessor.from_pretrained(str(DISEASE_MODEL_DIR))

        self.species_keys = list(CATALOG.keys())
        self._build_text_embeddings()
        self.heads = self._load_heads()
        self.lock = threading.Lock()

    # ------------------------------------------------------------------ setup
    def _build_text_embeddings(self):
        groups = {
            "domain": [[p] for p in PLANT_DOMAIN_PROMPTS + NON_PLANT_PROMPTS],
            "species": [_species_templates(CATALOG[k][4], CATALOG[k][3]) for k in self.species_keys],
            "distractor": [_species_templates(p, c) for p, c in UNKNOWN_DISTRACTORS],
            "leaf": [[p[0]] for p in LEAF_CONDITION_PROMPTS],
            "flower": [[p[0]] for p in FLOWER_CONDITION_PROMPTS],
            "view": [["a close-up photo of a flower blossom"], ["a photo of plant leaves and foliage"]],
        }
        digest = hashlib.sha1(json.dumps(groups, sort_keys=True).encode("utf-8")).hexdigest()[:16]
        cache = WEIGHTS_DIR / f"text_embeddings_{digest}.pt"
        if cache.exists():
            self.text = torch.load(cache)
            return
        self.text = {}
        with torch.no_grad():
            for name, prompt_lists in groups.items():
                embs = []
                for prompts in prompt_lists:
                    tok = self.clip_proc.tokenizer(prompts, padding=True, return_tensors="pt")
                    e = self.clip.get_text_features(**tok)
                    e = e / e.norm(dim=-1, keepdim=True)
                    e = e.mean(dim=0)
                    embs.append(e / e.norm())
                self.text[name] = torch.stack(embs)
        torch.save(self.text, cache)

    def _load_heads(self) -> Dict[str, Any]:
        heads = {}
        if HEADS_DIR.exists():
            for f in HEADS_DIR.glob("*_head.pt"):
                try:
                    heads[f.stem] = torch.load(f)
                except Exception as e:  # a corrupted head must never break the API
                    print(f"[PlantCare] Could not load head {f.name}: {e}")
        return heads

    # -------------------------------------------------------------- inference
    @torch.no_grad()
    def _image_embedding(self, img: Image.Image) -> torch.Tensor:
        e = self.clip.get_image_features(**self.clip_proc(images=img, return_tensors="pt"))[0]
        return e / e.norm()

    def _softmax(self, emb: torch.Tensor, group: str) -> np.ndarray:
        return torch.softmax(CLIP_LOGIT_SCALE * (self.text[group] @ emb), dim=0).numpy()

    def _apply_head(self, name: str, emb: torch.Tensor):
        head = self.heads.get(name)
        if head is None:
            return None
        probs = torch.softmax(emb @ head["W"].T + head["b"], dim=0).numpy()
        i = int(probs.argmax())
        return head["classes"][i], float(probs[i]), head

    @torch.no_grad()
    def features(self, img: Image.Image) -> Dict[str, Any]:
        """All model outputs needed for a decision (can be cached for threshold tuning)."""
        pv_probs = torch.softmax(self.pv_model(**self.pv_proc(images=img, return_tensors="pt")).logits[0], dim=0).numpy()
        return {"blur": compute_blur_score(img), "emb": self._image_embedding(img), "pv_probs": pv_probs}

    def predict(self, img: Image.Image, user_hint_species: Optional[str] = None) -> Dict[str, Any]:
        with self.lock:
            return self._predict(self.features(img), user_hint_species)

    def _predict(self, feats: Dict[str, Any], user_hint_species: Optional[str] = None) -> Dict[str, Any]:
        blur, emb = feats["blur"], feats["emb"]

        # 1. Is this a plant / flower at all?
        dom = self._softmax(emb, "domain")
        p_plant = float(dom[: len(PLANT_DOMAIN_PROMPTS)].sum())
        result: Dict[str, Any] = {"blurScore": round(blur, 1), "plantProbability": round(p_plant, 3)}
        is_blurry = blur < BLUR_THRESHOLD
        if p_plant < PLANT_DOMAIN_THRESHOLD and not is_blurry:
            idx = int(dom[len(PLANT_DOMAIN_PROMPTS):].argmax())
            result.update(status="unsupported", confidence=round(1 - p_plant, 3),
                          detectedObject=NON_PLANT_PROMPTS[idx].replace("a photo of ", ""))
            return result

        # 2. Species identification (open vocabulary + generic "unknown plant" distractors)
        n_sp = len(self.species_keys)
        logits = CLIP_LOGIT_SCALE * (torch.cat([self.text["species"], self.text["distractor"]]) @ emb)
        logits[n_sp:] += DISTRACTOR_BIAS
        sp_all = torch.softmax(logits, dim=0).numpy()
        sp, dist = sp_all[:n_sp], sp_all[n_sp:]
        order = sp.argsort()[::-1]
        species_key, species_conf, species_source = self.species_keys[order[0]], float(sp[order[0]]), "clip_zero_shot"
        alternatives = [{"key": self.species_keys[i], "probability": round(float(sp[i]), 3)} for i in order[:3]]
        cat_probs: Dict[str, float] = {}
        for i, k in enumerate(self.species_keys):
            cat_probs[CATALOG[k][3]] = cat_probs.get(CATALOG[k][3], 0.0) + float(sp[i])
        for (_, c), pr in zip(UNKNOWN_DISTRACTORS, dist):
            cat_probs[c] = cat_probs.get(c, 0.0) + float(pr)
        category = max(cat_probs, key=cat_probs.get)

        view = self._softmax(emb, "view")
        # Optional crop-leaf fusion with the PlantVillage model (off by default: no held-out gain).
        if SPECIES_PV_FUSION_WEIGHT > 0 and float(view[0]) < 0.5:
            crops = sorted(PLANTVILLAGE_CROPS)
            idx = [self.species_keys.index(c) for c in crops]
            crop_mass = float(sp[idx].sum())
            if crop_mass >= PV_MIN_CROP_MASS:
                pv_crop = np.array([sum(float(feats["pv_probs"][i]) for i, v in PLANTVILLAGE_CLASSES.items() if v[0] == c) for c in crops])
                fused = np.log(sp[idx] / crop_mass + 1e-6) + SPECIES_PV_FUSION_WEIGHT * np.log(pv_crop + 1e-6)
                fused = np.exp(fused - fused.max()); fused /= fused.sum()
                sp = sp.copy(); sp[idx] = fused * crop_mass
                order = sp.argsort()[::-1]
                species_key, species_conf, species_source = self.species_keys[order[0]], float(sp[order[0]]), "clip+plantvillage"
                alternatives = [{"key": self.species_keys[i], "probability": round(float(sp[i]), 3)} for i in order[:3]]

        flower_head = self._apply_head("flower_head", emb)
        if flower_head and category == "Flower" and flower_head[1] >= 0.6 and flower_head[0] in CATALOG:
            species_key, species_conf, species_source = flower_head[0], flower_head[1], "kaggle_flower_head"

        if user_hint_species and user_hint_species.strip().lower() not in ("", "auto-detect", "auto"):
            hint = user_hint_species.strip().lower()
            for k, v in CATALOG.items():
                if hint == k or hint in v[0].lower() or v[4] in hint:
                    species_key, species_conf, species_source = k, max(species_conf, 0.9), "user_hint"
                    break

        species_known = species_conf >= SPECIES_MIN_CONFIDENCE or species_source in ("user_hint", "kaggle_flower_head")
        if species_known:
            category = CATALOG[species_key][3]
        result.update(speciesKey=species_key if species_known else None, speciesConfidence=round(species_conf, 3),
                      speciesSource=species_source, category=category, alternatives=alternatives,
                      unknownSpeciesProbability=round(float(dist.sum()), 3),
                      categoryProbabilities={k: round(v, 3) for k, v in sorted(cat_probs.items(), key=lambda x: -x[1])})

        # 3. Blurry photos: identification is reported, but no health verdict is forced.
        if is_blurry:
            if p_plant < PLANT_DOMAIN_THRESHOLD:
                result.update(speciesKey=None, category="Unidentified")
            result.update(status="uncertain", reason="blurry", diagnosisKey="uncertain", confidence=round(min(species_conf, 0.4), 3))
            return result

        # 4. Health analysis
        is_flower_view = category == "Flower" and float(view[0]) >= 0.5
        pv_probs = feats["pv_probs"]
        pv = [(int(i), float(pv_probs[i])) for i in pv_probs.argsort()[::-1][:3]]
        pv_idx, pv_prob = pv[0]
        pv_crop, pv_family, pv_en, pv_ur = PLANTVILLAGE_CLASSES[pv_idx]
        # Gate the PlantVillage model: it only knows 14 crops and is over-confident on anything else,
        # so CLIP must agree that the photo plausibly shows a PlantVillage crop.
        crop_mass = float(sum(sp[self.species_keys.index(k)] for k in PLANTVILLAGE_CROPS))
        clip_p_crop = float(sp[self.species_keys.index(pv_crop)])
        pv_applicable = (not is_flower_view) and crop_mass >= PV_MIN_CROP_MASS and clip_p_crop >= 0.003
        result["pvGate"] = {"cropMass": round(crop_mass, 3), "clipProbOfPvCrop": round(clip_p_crop, 4)}
        result["plantVillageTop3"] = [{"label": self.pv_model.config.id2label[i], "probability": round(p, 3)} for i, p in pv]

        disease_head = self._apply_head("disease_head", emb)
        diag_key, diag_conf, name_en, name_ur, health_source = None, 0.0, None, None, None
        if pv_applicable and pv_prob >= PV_MIN_CONFIDENCE:
            diag_key, diag_conf, name_en, name_ur, health_source = pv_family, pv_prob, pv_en, pv_ur, "plantvillage_mobilenetv2"
            if not species_known or species_key != pv_crop:
                species_key = pv_crop
                result.update(speciesKey=pv_crop, category=CATALOG[pv_crop][3], speciesSource="plantvillage_mobilenetv2",
                              speciesConfidence=round(max(species_conf, pv_prob * 0.9), 3))
        elif disease_head and not is_flower_view and disease_head[1] >= HEALTH_MIN_CONFIDENCE:
            label, prob, head = disease_head
            fam, en, ur = head["class_map"][label]
            diag_key, diag_conf, name_en, name_ur, health_source = fam, prob, en, ur, "kaggle_disease_head"
        else:
            prompts = FLOWER_CONDITION_PROMPTS if is_flower_view else LEAF_CONDITION_PROMPTS
            probs = self._softmax(emb, "flower" if is_flower_view else "leaf")
            fam_probs: Dict[str, float] = {}
            for (_, fam, _, _), pr in zip(prompts, probs):
                fam_probs[fam] = fam_probs.get(fam, 0.0) + float(pr)
            diag_key = max(fam_probs, key=fam_probs.get)
            diag_conf = fam_probs[diag_key]
            best = max((i for i, pp in enumerate(prompts) if pp[1] == diag_key), key=lambda i: probs[i])
            name_en, name_ur = prompts[best][2], prompts[best][3]
            health_source = "clip_zero_shot"
            result["conditionProbabilities"] = {k: round(v, 3) for k, v in sorted(fam_probs.items(), key=lambda x: -x[1])}

        # Zero-shot problem calls need stronger evidence than "healthy" before we report a problem.
        if health_source == "clip_zero_shot" and diag_key != "healthy" and diag_conf < ZERO_SHOT_DISEASE_MIN:
            result.update(status="uncertain", reason="low_confidence", diagnosisKey="uncertain",
                          possibleDiagnosisKey=diag_key, confidence=round(diag_conf, 3), healthSource=health_source)
            return result
        if diag_conf < HEALTH_MIN_CONFIDENCE:
            result.update(status="uncertain", reason="low_confidence", diagnosisKey="uncertain",
                          possibleDiagnosisKey=diag_key, confidence=round(diag_conf, 3), healthSource=health_source)
            return result

        level = "high" if diag_conf >= HIGH_CONFIDENCE_THRESHOLD else "medium" if diag_conf >= 0.5 else "low"
        result.update(status="ok", diagnosisKey=diag_key, diseaseNameEn=name_en, diseaseNameUr=name_ur,
                      confidence=round(diag_conf, 3), confidenceLevel=level, healthSource=health_source,
                      isFlowerView=is_flower_view)
        return result


_engine: Optional[PlantCareEngine] = None
_engine_lock = threading.Lock()


def get_classifier_model() -> PlantCareEngine:
    global _engine
    with _engine_lock:
        if _engine is None:
            _engine = PlantCareEngine()
    return _engine


def is_model_loaded() -> bool:
    return _engine is not None
