@echo off
title PlantCare AI API (port 8000)
cd /d "%~dp0"
python -c "import fastapi, transformers, torch" >nul 2>&1
if errorlevel 1 python -m pip install -r requirements.txt
python -m uvicorn app.main:app --host 127.0.0.1 --port 8000
pause
