@echo off
title PlantCare - Botanical Plant Care Assistant
echo ========================================================
echo   Launching PlantCare Desktop Application...
echo ========================================================
cd /d "%~dp0"

java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Java is not installed or not in your PATH!
    echo Please install Java JDK 17 or higher from https://adoptium.net/
    pause
    exit /b 1
)

if not exist "bin\com\plantcare\Main.class" (
    echo Compiling PlantCare project...
    call build.bat
)

echo Starting PlantCare GUI...
java -cp "bin;lib\*" com.plantcare.Main
pause
