@echo off
title PlantCare - build Android APK (EAS, free)
cd /d "%~dp0"
rem Upload ONLY this PlantCare-Mobile folder to EAS (files listed in .easignore are skipped).
rem Without these two lines EAS would upload the whole git repository, including backend\plantcare.db.
set EAS_NO_VCS=1
set EAS_PROJECT_ROOT=%~dp0
if "%EAS_PROJECT_ROOT:~-1%"=="\" set EAS_PROJECT_ROOT=%EAS_PROJECT_ROOT:~0,-1%

echo Checking Expo login...
call npx eas-cli@latest whoami >nul 2>&1
if errorlevel 1 (
    echo Please log in to your free Expo account first:
    call npx eas-cli@latest login
)
echo.
echo Starting the APK build in the Expo cloud (preview profile)...
echo When it finishes, open the link shown below on your phone to download and install the APK.
call npx eas-cli@latest build -p android --profile preview
pause
