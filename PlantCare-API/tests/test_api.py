#!/usr/bin/env python3
"""
Comprehensive Automated Test Suite for PlantCare-API
Tests:
- Healthy plant
- Diseased plant (Chlorosis, Powdery Mildew, Leaf Spot, Rust)
- Healthy flower (Rose, Sunflower)
- Damaged / Diseased flower
- Unsupported non-plant image
- Motion-blurred image
- Bilingual Urdu & English integrity
"""

import sys
import os
import io
import base64
import numpy as np
from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter

# Force UTF-8 stdout encoding for Windows console compatibility
if sys.platform == "win32":
    sys.stdout.reconfigure(encoding="utf-8")

# Add project root to sys.path
TEST_DIR = Path(__file__).resolve().parent
PROJECT_ROOT = TEST_DIR.parent
sys.path.insert(0, str(PROJECT_ROOT))

from fastapi.testclient import TestClient
from app.main import app

client = TestClient(app)

def pil_to_base64(img: Image.Image) -> str:
    buffered = io.BytesIO()
    img.save(buffered, format="JPEG", quality=90)
    return base64.b64encode(buffered.getvalue()).decode("utf-8")

def create_healthy_leaf_image() -> Image.Image:
    """Generates a synthetic crisp healthy green leaf."""
    img = Image.new("RGB", (300, 300), color=(40, 50, 35))
    draw = ImageDraw.Draw(img)
    # Draw vibrant green leaf ellipse with chlorophyll veins
    draw.ellipse([50, 40, 250, 260], fill=(45, 160, 55), outline=(30, 110, 40))
    # Veins
    draw.line([150, 40, 150, 260], fill=(70, 190, 80), width=3)
    for y in range(80, 240, 30):
        draw.line([150, y, 90, y - 20], fill=(60, 175, 70), width=2)
        draw.line([150, y, 210, y - 20], fill=(60, 175, 70), width=2)
    return img

def create_powdery_mildew_leaf_image() -> Image.Image:
    """Generates a leaf with powdery mildew white fungal patches."""
    img = create_healthy_leaf_image()
    draw = ImageDraw.Draw(img)
    # Add chalky white talcum patches
    for box in [[80, 80, 140, 130], [160, 120, 220, 180], [100, 170, 170, 220]]:
        draw.ellipse(box, fill=(215, 215, 210), outline=(230, 230, 225))
    return img

def create_chlorosis_yellow_leaf_image() -> Image.Image:
    """Generates a chlorotic yellowing leaf."""
    img = Image.new("RGB", (300, 300), color=(40, 40, 30))
    draw = ImageDraw.Draw(img)
    # Yellow blade
    draw.ellipse([50, 40, 250, 260], fill=(210, 195, 45), outline=(170, 150, 30))
    # Darker veins
    draw.line([150, 40, 150, 260], fill=(130, 150, 30), width=3)
    return img

def create_rust_leaf_image() -> Image.Image:
    """Generates a leaf with orange/rusty pustules."""
    img = create_healthy_leaf_image()
    draw = ImageDraw.Draw(img)
    # Orange-red rust flecks
    for pos in [(100, 90), (120, 130), (180, 100), (140, 170), (190, 160), (110, 210), (170, 210)]:
        draw.ellipse([pos[0], pos[1], pos[0]+18, pos[1]+18], fill=(195, 80, 25), outline=(220, 95, 30))
    return img

def create_healthy_rose_flower() -> Image.Image:
    """Generates a vibrant red rose blossom."""
    img = Image.new("RGB", (300, 300), color=(30, 50, 30))
    draw = ImageDraw.Draw(img)
    # Green stem
    draw.rectangle([140, 200, 160, 300], fill=(35, 120, 45))
    # Rich red overlapping petals
    draw.ellipse([70, 60, 230, 210], fill=(210, 25, 45), outline=(170, 15, 35))
    draw.ellipse([100, 80, 200, 180], fill=(235, 40, 65), outline=(190, 25, 45))
    draw.ellipse([125, 105, 175, 155], fill=(245, 60, 80), outline=(200, 30, 50))
    return img

def create_healthy_sunflower() -> Image.Image:
    """Generates a bright yellow sunflower with brown center disk."""
    img = Image.new("RGB", (300, 300), color=(35, 60, 35))
    draw = ImageDraw.Draw(img)
    # Yellow radiating petal circle
    draw.ellipse([40, 40, 260, 260], fill=(245, 200, 20), outline=(220, 175, 15))
    # Dark brown center disk
    draw.ellipse([105, 105, 195, 195], fill=(75, 45, 20), outline=(55, 35, 15))
    return img

def create_unsupported_non_plant() -> Image.Image:
    """Generates a metallic gray / non-plant object."""
    img = Image.new("RGB", (300, 300), color=(120, 125, 130))
    draw = ImageDraw.Draw(img)
    draw.rectangle([60, 60, 240, 240], fill=(70, 75, 80), outline=(40, 45, 50))
    draw.line([60, 60, 240, 240], fill=(20, 20, 20), width=4)
    return img

def create_blurry_image() -> Image.Image:
    """Generates an extremely blurry image using Gaussian blur."""
    img = create_healthy_leaf_image()
    # Apply intense blur filter
    for _ in range(5):
        img = img.filter(ImageFilter.GaussianBlur(radius=15))
    return img


def run_tests():
    print("=" * 70)
    print("   [+] RUNNING PLANTCARE-API COMPREHENSIVE TEST SUITE   ")
    print("=" * 70)

    total_tests = 0
    passed_tests = 0

    def assert_test(condition: bool, name: str):
        nonlocal total_tests, passed_tests
        total_tests += 1
        if condition:
            passed_tests += 1
            print(f"  [PASS] {name}")
        else:
            print(f"  [FAIL] {name}")

    # Test 1: Healthcheck endpoint
    res = client.get("/health")
    assert_test(res.status_code == 200 and res.json().get("status") == "healthy", "GET /health returns healthy status")

    # Test 2: Supported species catalog
    res = client.get("/api/supported-species")
    data = res.json()
    has_plants = any(item["category"] == "Indoor Plant" for item in data)
    has_flowers = any(item["category"] == "Flower" for item in data)
    assert_test(len(data) >= 15 and has_plants and has_flowers, "GET /api/supported-species provides plant & flower taxonomy")

    # Test 3: Healthy Plant Scan
    healthy_leaf = create_healthy_leaf_image()
    b64 = pil_to_base64(healthy_leaf)
    res = client.post("/api/scan", json={"imageBase64": b64, "plantSpecies": "Monstera"})
    assert_test(res.status_code == 200, "POST /api/scan responds 200 for healthy leaf")
    data = res.json()
    assert_test(data["healthStatus"] == "healthy", f"Healthy leaf marked as healthy (Got: {data['healthStatus']})")
    assert_test(len(data["plantNameUr"]) > 0 and len(data["problemUr"]) > 0, "Bilingual Urdu name and diagnosis present")
    assert_test(len(data["treatmentEn"]) > 0 and len(data["care"]["wateringEn"]) > 0, "Complete care and treatment returned")

    # Test 4: Diseased Plant Scan (Powdery Mildew)
    mildew_leaf = create_powdery_mildew_leaf_image()
    b64 = pil_to_base64(mildew_leaf)
    res = client.post("/api/scan", json={"imageBase64": b64})
    data = res.json()
    assert_test(data["healthStatus"] == "diseased" and "mildew" in data["diseaseNameEn"].lower(), f"Detected Powdery Mildew fungal infection (Got: {data['diseaseNameEn']})")
    assert_test(any("neem" in t.lower() for t in data["treatmentEn"]), "Organic Neem Oil remedy recommended for fungal mildew")

    # Test 5: Diseased Plant Scan (Chlorosis / Yellowing)
    yellow_leaf = create_chlorosis_yellow_leaf_image()
    b64 = pil_to_base64(yellow_leaf)
    res = client.post("/api/scan", json={"imageBase64": b64})
    data = res.json()
    assert_test("chlorosis" in data["diseaseNameEn"].lower() or "yellow" in data["diseaseNameEn"].lower(), f"Detected Chlorosis Yellowing (Got: {data['diseaseNameEn']})")

    # Test 6: Diseased Plant Scan (Rust)
    rust_leaf = create_rust_leaf_image()
    b64 = pil_to_base64(rust_leaf)
    res = client.post("/api/scan", json={"imageBase64": b64})
    data = res.json()
    assert_test("rust" in data["diseaseNameEn"].lower(), f"Detected Rust Pustules (Got: {data['diseaseNameEn']})")

    # Test 7: Healthy Flower Scan (Rose)
    rose_flower = create_healthy_rose_flower()
    b64 = pil_to_base64(rose_flower)
    res = client.post("/api/scan", json={"imageBase64": b64})
    data = res.json()
    assert_test(data["category"] == "Flower", f"Correctly classified as Flower (Got: {data['category']})")
    assert_test("rose" in data["plantNameEn"].lower() or "hibiscus" in data["plantNameEn"].lower(), f"Recognized floral species (Got: {data['plantNameEn']})")

    # Test 8: Healthy Flower Scan (Sunflower)
    sunflower = create_healthy_sunflower()
    b64 = pil_to_base64(sunflower)
    res = client.post("/api/scan", json={"imageBase64": b64})
    data = res.json()
    assert_test("sunflower" in data["plantNameEn"].lower() or "marigold" in data["plantNameEn"].lower(), f"Recognized Sunflower/Marigold (Got: {data['plantNameEn']})")

    # Test 9: Unsupported Non-plant Image
    non_plant = create_unsupported_non_plant()
    b64 = pil_to_base64(non_plant)
    res = client.post("/api/scan", json={"imageBase64": b64})
    data = res.json()
    assert_test(data["healthStatus"] == "unsupported", f"Correctly rejected non-plant object (Got: {data['healthStatus']})")
    assert_test("non-plant" in data["detectedSpecies"].lower(), "Identified as Non-plant object")

    # Test 10: Blurry Image Quality Detection
    blurry = create_blurry_image()
    b64 = pil_to_base64(blurry)
    res = client.post("/api/scan", json={"imageBase64": b64})
    data = res.json()
    assert_test(data["healthStatus"] == "uncertain" or "blurry" in data["diseaseNameEn"].lower(), f"Flagged blurry image as uncertain (Got: {data['diseaseNameEn']})")

    # Test 11: Kaggle API status endpoint
    res = client.get("/api/kaggle/status")
    assert_test(res.status_code == 200 and "storageFreeGB" in res.json(), "GET /api/kaggle/status reports storage and dataset availability")

    print("\n" + "=" * 70)
    print(f"   TEST RESULTS: {passed_tests} / {total_tests} PASSED   ")
    print("=" * 70)

    if passed_tests == total_tests:
        print("ALL TESTS PASSED SUCCESSFULLY!")
        return 0
    else:
        print("SOME TESTS FAILED.")
        return 1

if __name__ == "__main__":
    sys.exit(run_tests())
