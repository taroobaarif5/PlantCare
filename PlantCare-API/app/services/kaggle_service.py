import json
import os
import shutil
import zipfile
from pathlib import Path
from typing import Any, Dict

from app.config import KAGGLE_DATASETS, DATASETS_DIR

IMG_EXT = {".jpg", ".jpeg", ".png", ".webp", ".bmp"}


class KaggleDatasetService:
    """Official Kaggle API: credential checks, disk-space checks, resumable dataset downloads."""

    MARKER = ".plantcare_complete.json"

    def __init__(self):
        self.kaggle_api = None
        self.is_authenticated = False
        self._init_api()

    @staticmethod
    def credentials_present() -> bool:
        """Any credential form supported by the official Kaggle CLI (1.x and 2.x)."""
        k = Path.home() / ".kaggle"
        return ((k / "kaggle.json").exists() or (k / "access_token").exists() or (k / "credentials.json").exists()
                or bool(os.getenv("KAGGLE_API_TOKEN")) or bool(os.getenv("KAGGLE_USERNAME") and os.getenv("KAGGLE_KEY")))

    def _init_api(self):
        """Authenticates the official Kaggle API without ever crashing the server."""
        if not self.credentials_present():
            return
        try:
            from kaggle.api.kaggle_api_extended import KaggleApi
            api = KaggleApi()
            api.authenticate()
            self.kaggle_api, self.is_authenticated = api, True
        except BaseException:  # kaggle 2.x calls exit(1) on auth failure
            self.kaggle_api, self.is_authenticated = None, False

    @staticmethod
    def inspect_dataset(target_dir: Path) -> Dict[str, Any]:
        """Cheap status check. 'complete' only after a verified extraction wrote the marker file."""
        marker = target_dir / KaggleDatasetService.MARKER
        if marker.exists():
            try:
                return {"complete": True, "usable": True, "zips": [], **json.loads(marker.read_text())}
            except Exception:
                pass
        zips = []
        if target_dir.exists():
            for p in target_dir.glob("*.zip"):
                try:
                    with zipfile.ZipFile(p):
                        readable = True
                except Exception:
                    readable = False  # truncated / still downloading
                zips.append({"file": p.name, "readable": readable, "sizeMB": round(p.stat().st_size / 2**20, 1)})
        images = sum(1 for p in target_dir.rglob("*") if p.suffix.lower() in IMG_EXT) if target_dir.exists() else 0
        return {"complete": False, "usable": False, "images": images, "zips": zips}

    def get_status(self) -> Dict[str, Any]:
        free_gb = round(shutil.disk_usage(DATASETS_DIR).free / (1024 ** 3), 2)
        datasets = {}
        for key, info in KAGGLE_DATASETS.items():
            st = self.inspect_dataset(info["target_dir"])
            datasets[key] = {"name": info["description"], "slug": info["slug"], "license": info["license"],
                             "downloaded": st["complete"], "images": st.get("images", 0), "zips": st["zips"],
                             "local_path": str(info["target_dir"])}
        return {"authenticated": self.is_authenticated, "credentialsConfigured": self.credentials_present(),
                "credentialsFilePath": str(Path.home() / ".kaggle" / "kaggle.json"), "storageFreeGB": free_gb,
                "datasets": datasets}

    def download_dataset(self, dataset_key: str, min_free_gb: float = 5.0) -> Dict[str, Any]:
        """Downloads ONLY missing/incomplete datasets; a partial zip is resumed by the Kaggle client (force=False)."""
        if dataset_key not in KAGGLE_DATASETS:
            return {"success": False, "error": f"Unknown dataset key '{dataset_key}'."}
        info = KAGGLE_DATASETS[dataset_key]
        target_dir = info["target_dir"]
        target_dir.mkdir(parents=True, exist_ok=True)
        state = self.inspect_dataset(target_dir)
        if state["complete"]:
            return {"success": True, "message": f"Already downloaded and verified ({state.get('images')} images) - skipped.", **state}
        if not info.get("slug"):
            return {"success": False, "error": f"'{dataset_key}' is not a Kaggle dataset (official source {info.get('url')})."}
        if not self.is_authenticated:
            return {"success": False, "error": "Kaggle API is not authenticated. Place kaggle.json in C:/Users/<you>/.kaggle/ "
                                               "(Kaggle -> Settings -> API -> Create New Token) or run: kaggle auth login"}
        free_gb = shutil.disk_usage(target_dir).free / (1024 ** 3)
        if free_gb < min_free_gb:
            return {"success": False, "error": f"Insufficient disk space: {free_gb:.1f} GB free, {min_free_gb} GB required."}
        try:
            slug_zip = target_dir / (info["slug"].split("/")[-1] + ".zip")
            self.kaggle_api.dataset_download_files(info["slug"], path=str(target_dir), unzip=False, quiet=False, force=False)
            with zipfile.ZipFile(slug_zip) as z:
                bad = z.testzip()
                if bad is not None:
                    raise RuntimeError(f"archive member {bad} failed CRC check")
                members = [m for m in z.infolist() if not m.is_dir()]
                for m in members:
                    dest = target_dir / m.filename
                    if not (dest.exists() and dest.stat().st_size == m.file_size):
                        z.extract(m, target_dir)
            images = sum(1 for m in members if Path(m.filename).suffix.lower() in IMG_EXT)
            (target_dir / self.MARKER).write_text(json.dumps({"images": images, "files": len(members), "source": info["slug"]}))
            slug_zip.unlink()
            return {"success": True, "message": f"Downloaded, verified and extracted '{info['slug']}'.", **self.inspect_dataset(target_dir)}
        except BaseException as e:
            return {"success": False, "error": f"Kaggle download incomplete ({e}). Run again to resume - the partial archive was kept."}


_kaggle_service = None


def get_kaggle_service() -> KaggleDatasetService:
    global _kaggle_service
    if _kaggle_service is None:
        _kaggle_service = KaggleDatasetService()
    return _kaggle_service
