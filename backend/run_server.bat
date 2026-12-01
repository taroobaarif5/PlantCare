@echo off
title PlantCare Backend API Server
cd /d "%~dp0"
echo ========================================================
echo   Starting PlantCare Java REST Backend (Port 8080)...
echo ========================================================

java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Java is not installed or not in PATH!
    pause
    exit /b 1
)

if not exist "bin\com\plantcare\server\ApiServer.class" (
    echo Compiling backend sources...
    call build.bat
)

if "%GEMINI_API_KEY%"=="" (
    echo [NOTICE] GEMINI_API_KEY is not set.
    echo          PlantCare will run in OFFLINE fallback mode (rule-based diagnosis).
    echo          To enable Gemini AI vision: set GEMINI_API_KEY=your_key_here
    echo.
) else (
    echo [OK] GEMINI_API_KEY detected. Real Google Gemini AI vision diagnosis enabled.
    echo.
)

echo Java REST API server listening at http://localhost:8080/api
java -cp "bin;lib\*" com.plantcare.server.ApiServer
pause
