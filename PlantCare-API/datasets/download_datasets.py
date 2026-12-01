#!/usr/bin/env python3
"""
PlantCare-API: Kaggle Dataset Downloader & Verification Script

Uses the official Kaggle API client to verify authentication,
check available local disk storage, inspect dataset licenses,
and selectively download target plant/flower datasets:
1. PlantVillage (38 plant disease classes)
2. PlantDoc (real-world field plant pathology)
3. Flowers Recognition (5 flower classes)
4. Oxford 102 Flowers (102 flower categories)

Usage:
    python download_datasets.py --list
    python download_datasets.py --check-auth
    python download_datasets.py --download plantvillage
    python download_datasets.py --download-all
"""

import os
import sys
import argparse
import shutil
from pathlib import Path

# Add project root to sys.path
SCRIPT_DIR = Path(__file__).resolve().parent
PROJECT_ROOT = SCRIPT_DIR.parent
sys.path.insert(0, str(PROJECT_ROOT))

from app.config import KAGGLE_DATASETS, DATASETS_DIR

def print_banner():
    print("=" * 70)
    print("   🌱 PlantCare-API : Official Kaggle Dataset Manager   ")
    print("=" * 70)

def check_disk_space() -> float:
    total, used, free = shutil.disk_usage(DATASETS_DIR)
    free_gb = round(free / (1024 ** 3), 2)
    return free_gb

def check_auth() -> bool:
    print("\n[+] Checking Kaggle API Authentication...")
    creds_file = Path.home() / ".kaggle" / "kaggle.json"
    env_user = os.getenv("KAGGLE_USERNAME")
    env_key = os.getenv("KAGGLE_KEY")

    if creds_file.exists():
        print(f"    ✔ Found kaggle.json at: {creds_file}")
    elif env_user and env_key:
        print("    ✔ Found KAGGLE_USERNAME and KAGGLE_KEY environment variables.")
    else:
        print(f"    ✖ No Kaggle credentials found at {creds_file}")
        print("\n    To set up your FREE Kaggle API key:")
        print("    1. Sign in or register at https://www.kaggle.com")
        print("    2. Click your profile icon -> 'Settings' -> 'API' section")
        print("    3. Click 'Create New Token' -> downloads kaggle.json")
        print(f"    4. Place kaggle.json at: {creds_file}")
        print("       Or run in terminal:")
        print("       set KAGGLE_USERNAME=<your_username>")
        print("       set KAGGLE_KEY=<your_api_key>\n")
        return False

    try:
        from kaggle.api.kaggle_api_extended import KaggleApi
        api = KaggleApi()
        api.authenticate()
        print("    ✔ Kaggle API successfully authenticated with Kaggle servers!")
        return True
    except Exception as e:
        print(f"    ✖ Kaggle authentication failed: {e}")
        return False

def list_datasets():
    print_banner()
    free_gb = check_disk_space()
    print(f"\nAvailable Local Storage on Datasets Drive: {free_gb} GB Free\n")
    print(f"{'Key':<20} | {'License':<15} | {'Downloaded':<12} | {'Description'}")
    print("-" * 75)

    for key, info in KAGGLE_DATASETS.items():
        target = info["target_dir"]
        is_dl = target.exists() and any(target.iterdir()) if target.exists() else False
        dl_status = "✔ YES" if is_dl else "✖ NO"
        print(f"{key:<20} | {info['license']:<15} | {dl_status:<12} | {info['description']}")
    print("-" * 75)

def download_dataset(dataset_key: str):
    if dataset_key not in KAGGLE_DATASETS:
        print(f"[!] Error: Unknown dataset key '{dataset_key}'. Run with --list to view available keys.")
        return False

    info = KAGGLE_DATASETS[dataset_key]
    target_dir = info["target_dir"]
    target_dir.mkdir(parents=True, exist_ok=True)

    # 1. Check disk space
    free_gb = check_disk_space()
    print(f"\n[+] Preparing to download '{info['slug']}'")
    print(f"    License: {info['license']}")
    print(f"    Destination: {target_dir}")
    print(f"    Current free space: {free_gb} GB")

    if free_gb < 2.0:
        print(f"[!] Warning: Less than 2.0 GB free disk space available ({free_gb} GB). Aborting download to protect storage.")
        return False

    # 2. Check if already downloaded
    if any(target_dir.iterdir()):
        print(f"    ✔ Dataset '{dataset_key}' is already downloaded in {target_dir}. Skipping duplicate download.")
        return True

    # 3. Check auth
    if not check_auth():
        print(f"[!] Cannot download '{dataset_key}': Kaggle credentials required.")
        return False

    # 4. Download
    try:
        from kaggle.api.kaggle_api_extended import KaggleApi
        api = KaggleApi()
        api.authenticate()
        print(f"[+] Downloading '{info['slug']}' from Kaggle...")
        api.dataset_download_files(info["slug"], path=str(target_dir), unzip=True)
        print(f"    ✔ Download and extraction complete: {target_dir}")
        return True
    except Exception as e:
        print(f"[!] Download failed: {e}")
        return False

def main():
    parser = argparse.ArgumentParser(description="PlantCare Kaggle Dataset Manager")
    parser.add_argument("--list", action="store_true", help="List available datasets and their download status")
    parser.add_argument("--check-auth", action="store_true", help="Test Kaggle API credentials and connection")
    parser.add_argument("--download", type=str, help="Download a specific dataset by key (e.g. plantvillage, plantdoc, flowers_recognition, oxford_102)")
    parser.add_argument("--download-all", action="store_true", help="Download all four datasets sequentially")

    args = parser.parse_args()

    if args.list:
        list_datasets()
    elif args.check_auth:
        print_banner()
        check_auth()
    elif args.download:
        print_banner()
        download_dataset(args.download)
    elif args.download_all:
        print_banner()
        for k in KAGGLE_DATASETS.keys():
            download_dataset(k)
    else:
        list_datasets()
        print("\nRun with --help to see available commands.")

if __name__ == "__main__":
    main()
