@echo off
title PlantCare Builder
cd /d "%~dp0"
echo ========================================================
echo   Building PlantCare (Backend + Frontend)...
echo ========================================================

echo [1/2] Building Backend...
cd backend
call build.bat
if %errorlevel% neq 0 (
    echo [ERROR] Backend compilation failed!
    cd ..
    exit /b %errorlevel%
)
cd ..

echo [2/2] Checking Frontend...
cd frontend
if not exist "node_modules" (
    echo Installing frontend dependencies...
    call npm install
)
echo [SUCCESS] PlantCare build completed!
cd ..
