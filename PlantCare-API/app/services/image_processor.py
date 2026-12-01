import base64
import io
import math
import numpy as np
from PIL import Image, ImageFilter
from app.config import BLUR_THRESHOLD, MAX_IMAGE_SIZE_MB

def decode_image(image_bytes: bytes = None, base64_str: str = None) -> Image.Image:
    """
    Decodes an image from raw bytes or a base64 string (including data URL prefix).
    Converts to RGB.
    """
    if base64_str:
        if "," in base64_str:
            base64_str = base64_str.split(",", 1)[1]
        raw_bytes = base64.b64decode(base64_str)
    elif image_bytes:
        raw_bytes = image_bytes
    else:
        raise ValueError("No image data provided.")

    if len(raw_bytes) > MAX_IMAGE_SIZE_MB * 1024 * 1024:
        raise ValueError(f"Image exceeds maximum allowed size of {MAX_IMAGE_SIZE_MB} MB.")

    img = Image.open(io.BytesIO(raw_bytes))
    return img.convert("RGB")

def compute_blur_score(img: Image.Image) -> float:
    """
    Computes image sharpness using a Laplacian variance approximation via PIL and NumPy.
    A higher variance indicates sharp edges; a very low score indicates blurry/out-of-focus imagery.
    """
    # Resize to moderate resolution for consistent blur scoring
    gray = img.convert("L").resize((256, 256), Image.Resampling.BILINEAR)
    arr = np.array(gray, dtype=np.float32)

    # 3x3 Discrete Laplacian kernel convolution
    laplacian_kernel = np.array([[0, 1, 0], [1, -4, 1], [0, 1, 0]], dtype=np.float32)
    # Fast 2D convolution via NumPy slicing
    h, w = arr.shape
    lap = (
        arr[0:h-2, 1:w-1] +
        arr[2:h,   1:w-1] +
        arr[1:h-1, 0:w-2] +
        arr[1:h-1, 2:w] -
        4.0 * arr[1:h-1, 1:w-1]
    )
    variance = float(lap.var())
    return variance

def evaluate_botanical_domain(img: Image.Image) -> dict:
    """
    Analyzes whether the image contains authentic botanical material (foliage, leaves, flowers)
    versus non-plant objects (faces, indoor rooms, electronics, blank walls).
    Uses color-space distributions, chroma variance, and edge density.
    """
    blur_score = compute_blur_score(img)
    is_blurry = blur_score < BLUR_THRESHOLD

    # Sample image down to 128x128 for statistical analysis
    thumb = img.resize((128, 128), Image.Resampling.BILINEAR)
    arr = np.array(thumb, dtype=np.float32)
    r = arr[:, :, 0]
    g = arr[:, :, 1]
    b = arr[:, :, 2]

    # Pixel count
    total_pixels = 128 * 128

    # Check 1: Solid color or completely blank/dark image
    std_r = float(r.std())
    std_g = float(g.std())
    std_b = float(b.std())
    overall_std = (std_r + std_g + std_b) / 3.0

    if overall_std < 10.0:
        return {
            "is_plant": False,
            "is_blurry": is_blurry,
            "blur_score": blur_score,
            "reason": "solid_or_blank_image",
            "botanical_score": 0.05
        }

    # Check 2: Plant foliar chlorophyll spectrum (green dominance)
    # g > r and g > b with sufficient intensity
    green_mask = (g > r * 0.95) & (g > b * 1.05) & (g > 35)
    green_ratio = float(green_mask.sum()) / total_pixels

    # Check 3: Flower floral pigments (reds, pinks, yellows, purples, oranges, whites with floral centers)
    # Red/Pink flower: r > g and r > b
    red_flower_mask = (r > g * 1.2) & (r > b * 1.1) & (r > 70)
    # Yellow/Orange flower: r > 120 and g > 100 and b < 100
    yellow_flower_mask = (r > 110) & (g > 90) & (b < 110) & (abs(r - g) < 70)
    # Purple/Violet flower: r > 70 and b > 70 and g < (r + b) * 0.45
    purple_flower_mask = (r > 60) & (b > 60) & (g < (r + b) * 0.45)
    # White flower with green background
    white_flower_mask = (r > 190) & (g > 190) & (b > 185)

    floral_ratio = float((red_flower_mask | yellow_flower_mask | purple_flower_mask | white_flower_mask).sum()) / total_pixels

    # Check 4: Foliar Pathology Symptoms (Chlorosis, Necrosis, Rust)
    yellow_chlorosis_mask = (r > 120) & (g > 120) & (b < 95)
    brown_necrosis_mask = (r > g) & (g > b) & (r < 180) & (r > 45) & (b < 90)
    rust_mask = (r > 140) & (g > 60) & (g < 130) & (b < 60)

    pathology_ratio = float((yellow_chlorosis_mask | brown_necrosis_mask | rust_mask).sum()) / total_pixels

    # Combined botanical presence index
    botanical_score = green_ratio * 1.4 + floral_ratio * 1.1 + pathology_ratio * 0.6
    botanical_score = min(1.0, max(0.0, botanical_score))

    # Strict botanical gating
    is_plant = (botanical_score >= 0.15) or (green_ratio > 0.08) or (floral_ratio > 0.12)

    return {
        "is_plant": is_plant,
        "is_blurry": is_blurry,
        "blur_score": round(blur_score, 2),
        "green_ratio": round(green_ratio, 4),
        "floral_ratio": round(floral_ratio, 4),
        "pathology_ratio": round(pathology_ratio, 4),
        "botanical_score": round(botanical_score, 4),
        "reason": "botanical_content_detected" if is_plant else "non_botanical_object"
    }
