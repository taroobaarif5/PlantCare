"""
Verifies the restored PlantCare AI on REAL labelled photos (not synthetic images).

  python tests/verify_detection.py            # downloads ~40 labelled photos once, then tests the API in-process

Sources (free Hugging Face datasets-server, no account):
  - PlantDoc field photos (agyaatcoder/PlantDoc): label = crop + disease / healthy, from the dataset itself
  - Oxford 102 Flowers (dpdl-benchmark/oxford_flowers102): healthy flowers with species label
  - Food-101 + cats_vs_dogs: non-plant photos (must be rejected)
Scores every result against the dataset label and exits 1 on hard failures (Urdu missing, non-plant accepted).
"""
import base64
import io
import json
import re
import sys
import time
import urllib.parse
import urllib.request
from pathlib import Path

from PIL import Image, ImageFilter

if sys.platform == "win32":
    sys.stdout.reconfigure(encoding="utf-8")
ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT))
IMG_DIR = Path(__file__).resolve().parent / "verify_images"
API = "https://datasets-server.huggingface.co/rows"
UA = {"User-Agent": "PlantCare-verify/1.0"}

PLANTDOC_WANT = {  # dataset class -> (expected crop key, expected health, expected disease keyword or None)
    "Tomato leaf late blight": ("tomato", "diseased", "late blight"), "Tomato Septoria leaf spot": ("tomato", "diseased", "septoria"),
    "Tomato Early blight leaf": ("tomato", "diseased", "early blight"), "Potato leaf early blight": ("potato", "diseased", "early blight"),
    "Apple Scab Leaf": ("apple", "diseased", "scab"), "Corn rust leaf": ("corn", "diseased", "rust"),
    "Squash Powdery mildew leaf": ("pumpkin", "diseased", "powdery mildew"), "Bell_pepper leaf spot": ("pepper", "diseased", "spot"),
    "Tomato leaf": ("tomato", "healthy", None), "grape leaf": ("grape", "healthy", None),
    "Bell_pepper leaf": ("pepper", "healthy", None), "Apple leaf": ("apple", "healthy", None),
}
OXFORD_WANT = {73: "rose", 53: "sunflower", 82: "hibiscus", 1: "orchid", 46: "marigold", 77: "lotus"}


def get(url):
    for a in range(5):
        try:
            return urllib.request.urlopen(urllib.request.Request(url, headers=UA), timeout=60).read()
        except Exception as e:
            err = e
            time.sleep(2 + 3 * a)
    raise RuntimeError(err)


def rows(ds, split, offset, n=100):
    q = urllib.parse.urlencode({"dataset": ds, "config": "default", "split": split, "offset": offset, "length": n})
    return json.loads(get(f"{API}?{q}"))["rows"]


def save(name, src, label):
    p = IMG_DIR / f"{name}.jpg"
    if not p.exists():
        im = Image.open(io.BytesIO(get(src))).convert("RGB")
        im.thumbnail((768, 768))
        im.save(p, quality=90)
    (IMG_DIR / f"{name}.json").write_text(json.dumps(label), encoding="utf-8")


def fetch():
    IMG_DIR.mkdir(exist_ok=True)
    if len(list(IMG_DIR.glob("*.jpg"))) >= 30:
        return
    got = {}
    for off in range(0, 240, 100):
        for r in rows("agyaatcoder/PlantDoc", "test", off):
            cats = set(r["row"]["objects"]["category"])
            if len(cats) == 1 and (c := cats.pop()) in PLANTDOC_WANT and got.get(c, 0) < 2:
                got[c] = got.get(c, 0) + 1
                crop, health, dis = PLANTDOC_WANT[c]
                save(f"plantdoc_{re.sub(r'[^a-z]+', '_', c.lower())}_{got[c]}", r["row"]["image"]["src"],
                     {"source": "PlantDoc", "class": c, "crop": crop, "health": health, "disease": dis})
    got = {}
    for off in range(0, 1020, 100):
        for r in rows("dpdl-benchmark/oxford_flowers102", "validation", off):
            lab = r["row"]["label"]
            if lab in OXFORD_WANT and got.get(lab, 0) < 1:
                got[lab] = 1
                save(f"oxford_{OXFORD_WANT[lab]}", r["row"]["image"]["src"],
                     {"source": "Oxford102", "crop": OXFORD_WANT[lab], "health": "healthy", "disease": None})
    for ds, split, tag in (("ethz/food101", "validation", "food"), ("microsoft/cats_vs_dogs", "train", "pet")):
        for i, r in enumerate(rows(ds, split, 0, 2)):
            save(f"nonplant_{tag}_{i}", r["row"]["image"]["src"], {"source": ds, "crop": None, "health": "nonplant", "disease": None})


def b64(img):
    buf = io.BytesIO()
    img.convert("RGB").save(buf, format="JPEG", quality=90)
    return base64.b64encode(buf.getvalue()).decode()


def has_urdu(t):
    return any("؀" <= ch <= "ۿ" for ch in t or "")


def main():
    fetch()
    from fastapi.testclient import TestClient
    from app.main import app
    cases = []
    for p in sorted(IMG_DIR.glob("*.jpg")):
        cases.append((p.stem, Image.open(p), json.loads(p.with_suffix(".json").read_text(encoding="utf-8"))))
    src = next((c for c in cases if c[0].startswith("plantdoc_tomato_leaf_late")), cases[0])
    cases.append(("blurry_" + src[0], src[1].filter(ImageFilter.GaussianBlur(6)), {"health": "blurry"}))

    score = {"disease_flagged": [0, 0], "disease_named": [0, 0], "healthy_ok": [0, 0], "crop_ok": [0, 0],
             "flower_species_ok": [0, 0], "nonplant_rejected": [0, 0], "blurry_uncertain": [0, 0]}
    hard = []
    with TestClient(app) as client:
        h = client.get("/health").json()
        print("API health:", h["status"], "| models:", h["models"])
        if not h["modelLoaded"]:
            print("MODELS NOT LOADED:", h["loadError"]); return 1
        print(f"\n{'image':44s} {'label':34s} -> {'plant':22s} {'health':17s} {'disease / condition':36s} conf  engine")
        print("-" * 175)
        for name, img, lab in cases:
            r = client.post("/api/scan", json={"imageBase64": b64(img)})
            if r.status_code != 200:
                hard.append(f"{name}: HTTP {r.status_code} {r.text[:150]}"); continue
            d = r.json()
            key = d["analysis"].get("speciesKey")
            labtxt = lab.get("class") or f"{lab.get('crop')} {lab.get('health')}"
            print(f"{name[:44]:44s} {labtxt[:34]:34s} -> {d['plantNameEn'][:22]:22s} {d['healthStatus']:17s} "
                  f"{(d['diseaseNameEn'] or '')[:36]:36s} {d['confidence']:.0%}  {d['diagnosisType'] or d['analysis'].get('healthSource', '')}")
            if d["healthStatus"] != "unsupported" and not (has_urdu(d["plantNameUr"]) and has_urdu(d["diseaseNameUr"])):
                hard.append(f"{name}: Urdu text missing")
            hs = lab["health"]
            if hs == "nonplant":
                # Rejected = "unsupported", or "uncertain" with no plant claimed (e.g. too blurry to judge)
                rejected = d["healthStatus"] == "unsupported" or (d["healthStatus"] == "uncertain" and d["plantNameEn"].startswith("Unidentified"))
                score["nonplant_rejected"][1] += 1; score["nonplant_rejected"][0] += rejected
                if not rejected: hard.append(f"{name}: non-plant photo accepted as a plant")
            elif hs == "blurry":
                score["blurry_uncertain"][1] += 1; score["blurry_uncertain"][0] += d["healthStatus"] == "uncertain"
            elif hs == "diseased":
                score["disease_flagged"][1] += 1
                score["disease_flagged"][0] += d["healthStatus"] in ("diseased", "possibly_diseased", "physical_damage")
                score["disease_named"][1] += 1
                score["disease_named"][0] += bool(lab["disease"]) and lab["disease"] in (d["diseaseNameEn"] or "").lower()
            elif hs == "healthy":
                score["healthy_ok"][1] += 1; score["healthy_ok"][0] += d["healthStatus"] == "healthy"
            if lab.get("crop") and lab.get("source") == "PlantDoc":
                score["crop_ok"][1] += 1; score["crop_ok"][0] += key == lab["crop"]
            if lab.get("source") == "Oxford102":
                score["flower_species_ok"][1] += 1; score["flower_species_ok"][0] += key == lab["crop"]

    print("\nResults against dataset labels:")
    names = {"disease_flagged": "Diseased leaves flagged as a problem", "disease_named": "Diseased leaves with the correct disease name",
             "healthy_ok": "Healthy leaves/flowers called healthy", "crop_ok": "PlantDoc crop identified correctly",
             "flower_species_ok": "Flower species identified correctly", "nonplant_rejected": "Non-plant photos rejected",
             "blurry_uncertain": "Blurred photo reported as uncertain"}
    for k, (a, n) in score.items():
        print(f"  {names[k]:48s} {a}/{n}")
    if hard:
        print("\nHARD FAILURES:"); [print("  -", x) for x in hard]; return 1
    print("\nNo hard failures (Urdu present, non-plants rejected, every request answered).")
    return 0


if __name__ == "__main__":
    sys.exit(main())
