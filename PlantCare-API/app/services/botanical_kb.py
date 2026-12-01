"""
Turns a raw model prediction (app/models/classifier.py) into the full bilingual (English + Urdu)
PlantCare diagnosis response.
"""
import json
from typing import Any, Dict

from app.config import WEIGHTS_DIR
from app.models.labels import SPECIES_REGISTRY, DIAGNOSES_REGISTRY
from app.models.catalog import CATALOG, CATEGORY_CARE, CATEGORY_UR
from app.models.disease_map import EXTRA_DIAGNOSES
from app.schemas.scan_schema import DiagnosisResponse, CareInstructions

DIAGNOSES = {**DIAGNOSES_REGISTRY, **EXTRA_DIAGNOSES}
HIGH_CONF = 0.75

SOURCE_NAMES = {
    "clip_zero_shot": "OpenAI CLIP ViT-B/32 (zero-shot)",
    "plantvillage_mobilenetv2": "MobileNetV2 trained on PlantVillage (38 classes)",
    "clip+plantvillage": "CLIP ViT-B/32 + PlantVillage MobileNetV2 (crop leaf)",
    "kaggle_flower_head": "CLIP + flower head trained on Kaggle/Oxford flower datasets",
    "kaggle_disease_head": "CLIP + disease head trained on PlantVillage/PlantDoc",
    "user_hint": "Species selected by user",
}

# Medicine suggestions per disease family (generic, widely available products; always "as per label").
MEDICINES = {
    "powdery_mildew": (["Sulphur-based fungicide (wettable sulphur)", "Potassium bicarbonate spray", "Cold-pressed neem oil"],
                       ["سلفر والی فنگس کش دوا (ویٹیبل سلفر)", "پوٹاشیم بائی کاربونیٹ سپرے", "خالص نیم کا تیل"]),
    "leaf_spot": (["Copper oxychloride fungicide", "Mancozeb fungicide", "Neem oil (mild cases)"],
                  ["کاپر آکسی کلورائیڈ فنگس کش دوا", "مینکوزیب فنگس کش دوا", "نیم کا تیل (ہلکی صورت میں)"]),
    "bacterial_spot": (["Copper-based bactericide (copper hydroxide / oxychloride)"],
                       ["کاپر والی جراثیم کش دوا (کاپر ہائیڈرو آکسائیڈ / آکسی کلورائیڈ)"]),
    "rust": (["Sulphur or copper fungicide", "Mancozeb fungicide"], ["سلفر یا کاپر والی فنگس کش دوا", "مینکوزیب فنگس کش دوا"]),
    "blight": (["Copper oxychloride or chlorothalonil fungicide", "Mancozeb fungicide (early blight)"],
               ["کاپر آکسی کلورائیڈ یا کلوروتھالونل فنگس کش دوا", "مینکوزیب فنگس کش دوا (اگیتا جھلساؤ)"]),
    "fungal_rot": (["Captan or copper fungicide", "Sulphur fungicide"], ["کیپٹان یا کاپر والی فنگس کش دوا", "سلفر فنگس کش دوا"]),
    "viral_infection": (["No medicine cures plant viruses - control insect carriers with neem oil or insecticidal soap"],
                        ["پودوں کے وائرس کا کوئی علاج نہیں - کیڑوں کو قابو کرنے کے لیے نیم کا تیل یا کیڑے مار صابن استعمال کریں"]),
    "physical_pest_damage": (["Neem oil spray", "Insecticidal soap"], ["نیم کے تیل کا سپرے", "کیڑے مار صابن"]),
    "chlorosis_yellowing": (["Balanced NPK fertilizer", "Chelated iron / micronutrient mix (if new leaves are yellow)"],
                            ["متوازن این پی کے کھاد", "آئرن / مائیکرو نیوٹرینٹ مکس (اگر نئے پتے پیلے ہوں)"]),
    "flower_damage": (["Neem oil spray (if insects are present)"], ["نیم کے تیل کا سپرے (اگر کیڑے موجود ہوں)"]),
}

try:
    SPECIES_VALIDATION = json.loads((WEIGHTS_DIR / "species_validation.json").read_text(encoding="utf-8"))["species"]
except Exception:
    SPECIES_VALIDATION = {}


def species_validation(key):
    v = SPECIES_VALIDATION.get(key)
    if v is None:
        return {"status": "not_measured"}
    out = {"status": "validated" if v["validated"] else "measured_low_accuracy"}
    out.update({k: v[k] for k in ("accuracy", "n") if v.get(k) is not None})
    return out


def _species_info(key):
    if not key:
        return None
    nameEn, nameUr, sci, cat, _ = CATALOG[key]
    care = SPECIES_REGISTRY.get(key) or CATEGORY_CARE[cat]
    return {"nameEn": nameEn, "nameUr": nameUr, "scientificName": sci, "category": cat,
            "care": CareInstructions(wateringEn=care["wateringEn"], wateringUr=care["wateringUr"],
                                     sunlightEn=care["sunlightEn"], sunlightUr=care["sunlightUr"],
                                     generalEn=care["generalEn"], generalUr=care["generalUr"])}


def _care_for_category(cat):
    c = CATEGORY_CARE.get(cat)
    if not c:
        na = ("Not available", "دستیاب نہیں")
        return CareInstructions(wateringEn=na[0], wateringUr=na[1], sunlightEn=na[0], sunlightUr=na[1], generalEn=na[0], generalUr=na[1])
    return CareInstructions(**c)


def build_response(pred: Dict[str, Any]) -> DiagnosisResponse:
    status = pred["status"]
    conf = float(pred.get("confidence", 0.0))
    alts = []
    for a in pred.get("alternatives", []):
        n = CATALOG[a["key"]]
        alts.append({"nameEn": n[0], "nameUr": n[1], "scientificName": n[2], "category": n[3], "probability": a["probability"]})
    analysis = {k: v for k, v in pred.items() if k != "alternatives"}

    # ---------- Unsupported image ----------
    if status == "unsupported":
        d = DIAGNOSES["unsupported"]
        obj = pred.get("detectedObject", "non-plant object")
        return DiagnosisResponse(
            plantNameEn="Not a plant or flower", plantNameUr="یہ پودا یا پھول نہیں ہے", scientificName=None,
            category="Unsupported / Non-plant", categoryUr=CATEGORY_UR["Unsupported / Non-plant"],
            healthStatus="unsupported", diseaseNameEn=d["diseaseNameEn"], diseaseNameUr=d["diseaseNameUr"],
            confidence=conf, confidenceLevel="high" if conf >= 0.75 else "medium",
            confidenceNoteEn=f"The AI model sees this as '{obj}' rather than a plant (plant probability {pred['plantProbability']:.0%}). Please photograph a real plant, leaf or flower.",
            confidenceNoteUr=f"اے آئی ماڈل کے مطابق یہ تصویر پودے کی نہیں ہے (پودا ہونے کا امکان {pred['plantProbability']:.0%})۔ براہ کرم اصلی پودے، پتے یا پھول کی تصویر لیں۔",
            symptomsEn=d["symptomsEn"], symptomsUr=d["symptomsUr"], causesEn=d["causesEn"], causesUr=d["causesUr"],
            treatmentEn=d["treatmentEn"], treatmentUr=d["treatmentUr"], preventionEn=d["preventionEn"], preventionUr=d["preventionUr"],
            care=_care_for_category(None), detectedSpecies="Non-plant object", problemEn=d["diseaseNameEn"], problemUr=d["diseaseNameUr"],
            explanationEn="No plant or flower was recognised in this image.", explanationUr="اس تصویر میں کوئی پودا یا پھول نظر نہیں آیا۔",
            remediesEn=d["treatmentEn"], remediesUr=d["treatmentUr"],
            warningsEn=["Scan a living plant in good light."], warningsUr=["اچھی روشنی میں زندہ پودے کی تصویر لیں۔"],
            modelEngine=SOURCE_NAMES["clip_zero_shot"], analysis=analysis)

    spec = _species_info(pred.get("speciesKey"))
    cat = pred.get("category", "Garden Plant")
    if spec:
        nameEn, nameUr, sci, care = spec["nameEn"], spec["nameUr"], spec["scientificName"], spec["care"]
    else:
        nameEn = "Unidentified (image unclear)" if cat == "Unidentified" else f"Unidentified {cat.lower()}"
        nameUr = "نامعلوم (تصویر واضح نہیں)" if cat == "Unidentified" else f"نامعلوم {CATEGORY_UR.get(cat, 'پودا')}"
        sci, care = None, _care_for_category(cat)
    species_conf = float(pred.get("speciesConfidence", 0.0))
    engine = " + ".join(dict.fromkeys(SOURCE_NAMES.get(s, s) for s in (pred.get("speciesSource"), pred.get("healthSource")) if s))
    common = dict(plantNameEn=nameEn, plantNameUr=nameUr, scientificName=sci, category=cat,
                  categoryUr=CATEGORY_UR.get(cat, cat), speciesConfidence=species_conf, alternatives=alts,
                  speciesValidated=bool(spec) and species_validation(pred.get("speciesKey"))["status"] == "validated",
                  care=care, detectedSpecies=nameEn, modelEngine=engine or SOURCE_NAMES["clip_zero_shot"], analysis=analysis)

    # ---------- Uncertain (blurry or low confidence) ----------
    if status == "uncertain":
        d = DIAGNOSES["uncertain"]
        if pred.get("reason") == "blurry":
            titleEn, titleUr = "Image too blurry for a reliable diagnosis", "تصویر دھندلی ہے، درست تشخیص ممکن نہیں"
            noteEn = f"The photo is out of focus (sharpness score {pred['blurScore']}). Retake a sharp, close photo of the leaf or flower."
            noteUr = f"تصویر واضح نہیں ہے (وضاحت اسکور {pred['blurScore']})۔ پتے یا پھول کی قریب سے صاف تصویر دوبارہ لیں۔"
        else:
            possible = DIAGNOSES.get(pred.get("possibleDiagnosisKey") or "", {})
            titleEn, titleUr = d["diseaseNameEn"], d["diseaseNameUr"]
            noteEn = (f"The AI could not reach a confident health verdict (best guess: {possible.get('diseaseNameEn', 'n/a')} at {conf:.0%}). "
                      "Try another photo closer to the affected area in daylight.")
            noteUr = (f"اے آئی صحت کے بارے میں یقینی نتیجہ نہیں دے سکا (ممکنہ اندازہ: {possible.get('diseaseNameUr', 'نامعلوم')}، {conf:.0%})۔ "
                      "دن کی روشنی میں متاثرہ حصے کی قریب سے تصویر لیں۔")
        return DiagnosisResponse(
            **common, healthStatus="uncertain", diseaseNameEn=titleEn, diseaseNameUr=titleUr,
            confidence=conf, confidenceLevel="low", confidenceNoteEn=noteEn, confidenceNoteUr=noteUr,
            symptomsEn=d["symptomsEn"], symptomsUr=d["symptomsUr"], causesEn=d["causesEn"], causesUr=d["causesUr"],
            treatmentEn=d["treatmentEn"], treatmentUr=d["treatmentUr"], homeRemediesEn=d["homeRemediesEn"],
            homeRemediesUr=d["homeRemediesUr"], preventionEn=d["preventionEn"], preventionUr=d["preventionUr"],
            problemEn=titleEn, problemUr=titleUr, explanationEn=noteEn, explanationUr=noteUr,
            remediesEn=d["treatmentEn"], remediesUr=d["treatmentUr"],
            warningsEn=["Result is uncertain - do not apply chemical treatment based on this scan alone."],
            warningsUr=["نتیجہ غیر یقینی ہے - صرف اس اسکین کی بنیاد پر کیمیائی دوا استعمال نہ کریں۔"])

    # ---------- Healthy / diseased / physical damage ----------
    key = pred["diagnosisKey"]
    d = DIAGNOSES[key]
    health = d["status"]
    zero_shot = pred.get("healthSource") == "clip_zero_shot"
    if health == "diseased" and (zero_shot or conf < HIGH_CONF):
        health = "possibly_diseased"  # a zero-shot model can only suggest a symptom type
    if health == "healthy":
        disEn, disUr = "Healthy - no visible disease", "صحت مند - کوئی ظاہری بیماری نہیں"
    else:
        disEn = pred.get("diseaseNameEn") or d["diseaseNameEn"]
        disUr = pred.get("diseaseNameUr") or d["diseaseNameUr"]
        if zero_shot:
            disEn, disUr = f"Possible: {disEn}", f"ممکنہ: {disUr}"
    pct = f"{conf:.0%}"
    if zero_shot and health != "healthy":
        noteEn = (f"Visual symptom estimate ({pct}) from a general-purpose image model (CLIP, zero-shot). It is NOT a confirmed "
                  "disease diagnosis: this plant type is not covered by the trained disease model. Compare the symptoms below "
                  "with your plant and ask a local nursery or agriculture expert before using chemical treatments.")
        noteUr = (f"یہ ایک عمومی اے آئی ماڈل (CLIP) کا ظاہری علامات پر مبنی اندازہ ہے ({pct})، بیماری کی تصدیق شدہ تشخیص نہیں۔ "
                  "یہ پودا تربیت یافتہ بیماری ماڈل میں شامل نہیں۔ نیچے دی گئی علامات اپنے پودے سے ملائیں اور کیمیائی دوا سے پہلے "
                  "کسی نرسری یا زرعی ماہر سے مشورہ کریں۔")
    else:
        noteEn = (f"Health result from {SOURCE_NAMES.get(pred.get('healthSource'), 'AI model')} with {pct} confidence; "
                  f"plant identified with {species_conf:.0%} confidence. This is a visual estimate only - hidden root problems cannot be seen in a photo.")
        noteUr = (f"صحت کا نتیجہ اے آئی ماڈل سے {pct} یقین کے ساتھ؛ پودے کی شناخت {species_conf:.0%} یقین کے ساتھ۔ "
                  "یہ صرف ظاہری تجزیہ ہے - جڑوں کی چھپی بیماریاں تصویر سے معلوم نہیں ہو سکتیں۔")
    medEn, medUr = MEDICINES.get(key, ([], [])) if health != "healthy" else ([], [])
    warnEn = ["Test any spray on one leaf first and follow product labels.", "Hidden root diseases cannot be detected from photos."]
    warnUr = ["کوئی بھی سپرے پہلے ایک پتے پر آزمائیں اور دوا کے لیبل پر عمل کریں۔", "جڑوں کی چھپی بیماریاں تصویر سے معلوم نہیں کی جا سکتیں۔"]
    common["diagnosisType"] = ("visual_estimate" if zero_shot else "trained_model") if health != "healthy" else "healthy"
    return DiagnosisResponse(
        **common, healthStatus=health, diseaseNameEn=disEn, diseaseNameUr=disUr,
        confidence=conf, confidenceLevel=pred.get("confidenceLevel", "medium"),
        confidenceNoteEn=noteEn, confidenceNoteUr=noteUr,
        symptomsEn=d["symptomsEn"], symptomsUr=d["symptomsUr"], causesEn=d["causesEn"], causesUr=d["causesUr"],
        treatmentEn=d["treatmentEn"], treatmentUr=d["treatmentUr"], homeRemediesEn=d["homeRemediesEn"],
        homeRemediesUr=d["homeRemediesUr"], preventionEn=d["preventionEn"], preventionUr=d["preventionUr"],
        problemEn=disEn, problemUr=disUr,
        explanationEn="; ".join(d["symptomsEn"][:2]), explanationUr="؛ ".join(d["symptomsUr"][:2]),
        remediesEn=d["treatmentEn"] + d["homeRemediesEn"], remediesUr=d["treatmentUr"] + d["homeRemediesUr"],
        medicinesEn=medEn, medicinesUr=medUr,
        warningsEn=warnEn if health != "healthy" else [], warningsUr=warnUr if health != "healthy" else [])
