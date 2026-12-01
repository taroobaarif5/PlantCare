from typing import Any, Dict, List, Optional
from pydantic import BaseModel, Field


class ScanRequest(BaseModel):
    userId: Optional[int] = 1
    plantSpecies: Optional[str] = None
    symptom: Optional[str] = None
    imageBase64: Optional[str] = None
    mimeType: Optional[str] = "image/jpeg"


class CareInstructions(BaseModel):
    wateringEn: str
    wateringUr: str
    sunlightEn: str
    sunlightUr: str
    generalEn: str
    generalUr: str


class DiagnosisResponse(BaseModel):
    # Identification
    plantNameEn: str
    plantNameUr: str
    scientificName: Optional[str] = None
    category: str
    categoryUr: Optional[str] = None
    speciesConfidence: float = 0.0
    speciesValidated: Optional[bool] = None  # species identification measured on labelled photos
    alternatives: List[Dict[str, Any]] = []

    # Health
    healthStatus: str  # healthy, diseased, possibly_diseased, physical_damage, uncertain, unsupported
    diagnosisType: Optional[str] = None  # trained_model | visual_estimate (CLIP zero-shot) | healthy
    diseaseNameEn: Optional[str] = None
    diseaseNameUr: Optional[str] = None

    confidence: float = Field(..., ge=0.0, le=1.0)
    confidenceLevel: str  # low, medium, high
    confidenceNoteEn: str
    confidenceNoteUr: str

    symptomsEn: List[str] = []
    symptomsUr: List[str] = []
    causesEn: List[str] = []
    causesUr: List[str] = []
    treatmentEn: List[str] = []
    treatmentUr: List[str] = []
    homeRemediesEn: List[str] = []
    homeRemediesUr: List[str] = []
    preventionEn: List[str] = []
    preventionUr: List[str] = []

    care: CareInstructions

    # Compatibility with the existing PlantCare UI / Java DiagnosisResult
    detectedSpecies: str
    problemEn: str
    problemUr: str
    explanationEn: str
    explanationUr: str
    remediesEn: List[str] = []
    remediesUr: List[str] = []
    medicinesEn: List[str] = []
    medicinesUr: List[str] = []
    warningsEn: List[str] = []
    warningsUr: List[str] = []
    source: str = "plantcare_api_local"
    modelEngine: str = "PlantVillage MobileNetV2 + OpenAI CLIP ViT-B/32 (local)"
    analysis: Dict[str, Any] = {}  # raw model outputs for transparency
