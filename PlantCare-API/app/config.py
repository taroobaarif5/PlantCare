import os
from pathlib import Path

# Paths
BASE_DIR = Path(__file__).resolve().parent.parent
APP_DIR = BASE_DIR / "app"
WEIGHTS_DIR = Path(os.getenv("PLANTCARE_WEIGHTS_DIR", str(BASE_DIR / "weights"))).expanduser().resolve()
DATASETS_DIR = BASE_DIR / "datasets"
CLIP_DIR = WEIGHTS_DIR / "clip-vit-base-patch32"
DISEASE_MODEL_DIR = WEIGHTS_DIR / "plant_disease_mobilenetv2"
HEADS_DIR = WEIGHTS_DIR / "heads"

# Ensure directories exist
WEIGHTS_DIR.mkdir(parents=True, exist_ok=True)
DATASETS_DIR.mkdir(parents=True, exist_ok=True)

# API Server Settings
API_HOST = os.getenv("PLANTCARE_API_HOST", "127.0.0.1")
API_PORT = int(os.getenv("PORT", os.getenv("PLANTCARE_API_PORT", "8000")))
DEBUG = os.getenv("PLANTCARE_API_DEBUG", "false").lower() == "true"

# Inference thresholds. Values were tuned on a labelled validation set (Oxford 102, PlantDoc,
# houseplants healthy/wilted, non-plant photos) and checked once on a separate held-out test set.
BLUR_THRESHOLD = float(os.getenv("BLUR_THRESHOLD", "40.0"))  # Laplacian variance at 256px; below -> blurry
PLANT_DOMAIN_THRESHOLD = float(os.getenv("PLANT_DOMAIN_THRESHOLD", "0.5"))  # CLIP P(plant) below -> unsupported
SPECIES_MIN_CONFIDENCE = float(os.getenv("SPECIES_MIN_CONFIDENCE", "0.4"))  # below -> species "unidentified"
HEALTH_MIN_CONFIDENCE = float(os.getenv("HEALTH_MIN_CONFIDENCE", "0.35"))  # below -> health "uncertain"
PV_MIN_CONFIDENCE = float(os.getenv("PV_MIN_CONFIDENCE", "0.5"))  # PlantVillage model min prob to trust
PV_MIN_CROP_MASS = float(os.getenv("PV_MIN_CROP_MASS", "0.10"))  # CLIP prob mass on PlantVillage crops needed
SPECIES_PV_FUSION_WEIGHT = float(os.getenv("SPECIES_PV_FUSION_WEIGHT", "0"))  # 0 = off (did not help on held-out test)
DISTRACTOR_BIAS = float(os.getenv("DISTRACTOR_BIAS", "0"))  # logit bias of generic "unknown plant" entries (-100 = off)
ZERO_SHOT_DISEASE_MIN = float(os.getenv("ZERO_SHOT_DISEASE_MIN", "0.4"))  # zero-shot problem call needs >= this
MIN_CONFIDENCE_THRESHOLD = HEALTH_MIN_CONFIDENCE
HIGH_CONFIDENCE_THRESHOLD = float(os.getenv("HIGH_CONFIDENCE_THRESHOLD", "0.75"))
MAX_IMAGE_SIZE_MB = int(os.getenv("MAX_IMAGE_SIZE_MB", "10"))

# Kaggle Dataset References (optional - used only to train extra classifier heads)
KAGGLE_DATASETS = {
    "plantvillage": {
        "slug": "abdallahalidev/plantvillage-dataset",
        "description": "PlantVillage Crop Leaf Health & Pathology (38 classes)",
        "license": "CC-BY-4.0",
        "target_dir": DATASETS_DIR / "plantvillage"
    },
    "plantdoc": {
        "slug": "nirmalsankalana/plantdoc-dataset",
        "description": "PlantDoc Real-World Field Foliar Disease Dataset",
        "license": "CC-BY-SA-4.0",
        "target_dir": DATASETS_DIR / "plantdoc"
    },
    "flowers_recognition": {
        "slug": "alxmamaev/flowers-recognition",
        "description": "Flowers Recognition Dataset (daisy, dandelion, rose, sunflower, tulip)",
        "license": "CC0-Public-Domain",
        "target_dir": DATASETS_DIR / "flowers_recognition"
    },
    "five_flowers": {
        "slug": "kausthubkannan/5-flower-types-classification-dataset",
        "description": "5 Flower Types Classification (Lilly, Lotus, Orchid, Sunflower, Tulip)",
        "license": "See Kaggle page",
        "target_dir": DATASETS_DIR / "five_flowers"
    },
    "oxford_102": {
        "slug": None,  # official Oxford VGG source (no Kaggle account needed)
        "url": "https://www.robots.ox.ac.uk/~vgg/data/flowers/102/",
        "description": "Oxford 102 Category Flower Dataset (official VGG source)",
        "license": "Academic / Non-Commercial Free",
        "target_dir": DATASETS_DIR / "oxford_102"
    }
}
