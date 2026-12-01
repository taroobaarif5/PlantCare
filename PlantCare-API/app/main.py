import time
from contextlib import asynccontextmanager
from typing import Optional

from fastapi import FastAPI, File, UploadFile, Form, HTTPException, Query
from fastapi.middleware.cors import CORSMiddleware

from app.config import API_PORT, API_HOST, CLIP_DIR, DISEASE_MODEL_DIR
from app.schemas.scan_schema import ScanRequest, DiagnosisResponse
from app.models.classifier import get_classifier_model, is_model_loaded
from app.models.catalog import CATALOG, CATEGORY_UR
from app.services.image_processor import decode_image
from app.services.botanical_kb import build_response, _species_info, species_validation
from app.services.kaggle_service import get_kaggle_service

_load_error: Optional[str] = None


@asynccontextmanager
async def lifespan(_app: FastAPI):
    global _load_error
    try:
        t = time.time()
        get_classifier_model()
        print(f"[PlantCare] AI models loaded in {time.time() - t:.1f}s")
    except Exception as e:  # keep the server up so /health can explain the problem
        _load_error = f"{type(e).__name__}: {e}"
        print(f"[PlantCare] Model loading failed: {_load_error}")
    yield


app = FastAPI(
    title="PlantCare Plant & Flower Detection API",
    description="Local, free AI plant & flower identification and visible-health analysis "
                "(PlantVillage MobileNetV2 + OpenAI CLIP ViT-B/32) with English and Urdu results.",
    version="3.0.0", lifespan=lifespan)
app.add_middleware(CORSMiddleware, allow_origins=["*"], allow_methods=["*"], allow_headers=["*"])


def _model():
    if _load_error:
        raise HTTPException(status_code=503, detail=f"AI models are not available: {_load_error}. "
                                                    f"Check that {CLIP_DIR.name} and {DISEASE_MODEL_DIR.name} exist in PlantCare-API/weights.")
    return get_classifier_model()


def _decode(image_bytes=None, b64=None):
    try:
        return decode_image(image_bytes=image_bytes, base64_str=b64)
    except ValueError as ve:
        raise HTTPException(status_code=400, detail=str(ve))
    except Exception:
        raise HTTPException(status_code=400, detail="The file could not be read as an image. Use JPG, PNG or WEBP.")


def _scan(img, hint=None) -> DiagnosisResponse:
    t = time.time()
    pred = _model().predict(img, user_hint_species=hint)
    pred["inferenceSeconds"] = round(time.time() - t, 2)
    return build_response(pred)


@app.get("/")
def read_root():
    return {"service": "PlantCare Plant & Flower Recognition + Health API", "version": "3.0.0", "docsUrl": "/docs",
            "status": "online", "supportedSpecies": len(CATALOG),
            "endpoints": ["/health", "/api/scan", "/api/upload-scan", "/api/identify", "/api/health-analysis",
                          "/api/care/{species_key}", "/api/supported-species", "/api/kaggle/status"]}


@app.get("/health")
def health_check():
    m = get_classifier_model() if is_model_loaded() else None
    return {"status": "healthy" if m else "degraded", "modelLoaded": m is not None, "loadError": _load_error,
            "models": {"clip": CLIP_DIR.exists(), "plantVillage": DISEASE_MODEL_DIR.exists(),
                       "trainedHeads": sorted(m.heads.keys()) if m else []},
            "kaggleIntegration": get_kaggle_service().is_authenticated}


@app.get("/api/supported-species")
def get_supported_species(category: Optional[str] = None):
    items = []
    for key in CATALOG:
        s = _species_info(key)
        if category and s["category"].lower() != category.lower():
            continue
        items.append({"key": key, "nameEn": s["nameEn"], "nameUr": s["nameUr"], "scientificName": s["scientificName"],
                      "category": s["category"], "categoryUr": CATEGORY_UR[s["category"]],
                      "identificationValidation": species_validation(key), **s["care"].model_dump()})
    return items


@app.post("/api/scan", response_model=DiagnosisResponse)
@app.post("/api/predict", response_model=DiagnosisResponse)
def scan_plant_json(payload: ScanRequest):
    """Full scan (identification + health + care, English & Urdu) from a base64 image."""
    if not payload.imageBase64:
        raise HTTPException(status_code=400, detail="No image provided. Please supply 'imageBase64'.")
    return _scan(_decode(b64=payload.imageBase64), payload.plantSpecies)


@app.post("/api/upload-scan", response_model=DiagnosisResponse)
async def scan_plant_upload(file: UploadFile = File(...), plantSpecies: Optional[str] = Form(None)):
    """Full scan from a multipart file upload."""
    return _scan(_decode(image_bytes=await file.read()), plantSpecies)


@app.post("/api/identify")
async def identify(file: UploadFile = File(...)):
    """Plant / flower identification only."""
    r = _scan(_decode(image_bytes=await file.read()))
    return {k: getattr(r, k) for k in ("plantNameEn", "plantNameUr", "scientificName", "category", "categoryUr",
                                       "speciesConfidence", "speciesValidated", "alternatives", "healthStatus")}


@app.post("/api/health-analysis")
async def health_analysis(file: UploadFile = File(...), plantSpecies: Optional[str] = Form(None)):
    """Visible health / disease analysis only."""
    r = _scan(_decode(image_bytes=await file.read()), plantSpecies)
    keys = ("plantNameEn", "plantNameUr", "healthStatus", "diagnosisType", "diseaseNameEn", "diseaseNameUr", "confidence",
            "confidenceLevel", "confidenceNoteEn", "confidenceNoteUr", "symptomsEn", "symptomsUr", "causesEn", "causesUr",
            "treatmentEn", "treatmentUr", "homeRemediesEn", "homeRemediesUr", "preventionEn", "preventionUr",
            "medicinesEn", "medicinesUr")
    return {k: getattr(r, k) for k in keys}


@app.get("/api/care/{species_key}")
def care(species_key: str, lang: str = Query("both", pattern="^(en|ur|both)$")):
    """Care recommendations (watering, sunlight, general) for a catalog species."""
    if species_key not in CATALOG:
        raise HTTPException(status_code=404, detail=f"Unknown species '{species_key}'. See /api/supported-species.")
    s = _species_info(species_key)
    c = s["care"].model_dump()
    if lang != "both":
        sfx = "En" if lang == "en" else "Ur"
        c = {k[:-2]: v for k, v in c.items() if k.endswith(sfx)}
    return {"key": species_key, "nameEn": s["nameEn"], "nameUr": s["nameUr"], "scientificName": s["scientificName"],
            "category": s["category"], "care": c}


@app.get("/api/kaggle/status")
def get_kaggle_status():
    return get_kaggle_service().get_status()


@app.post("/api/kaggle/download")
def download_kaggle_dataset(dataset_key: str):
    return get_kaggle_service().download_dataset(dataset_key)


if __name__ == "__main__":
    import uvicorn
    uvicorn.run("app.main:app", host=API_HOST, port=API_PORT, reload=False)
