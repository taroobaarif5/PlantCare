@echo off
title PlantCare - Botanical Plant Care Application
echo ======================================================================
echo          PLANTCARE - BOTANICAL APPLICATION LAUNCHER
echo ======================================================================
echo.
cd /d "%~dp0"
rem The servers are run by the Windows Task Scheduler task "PlantCare Servers" (service\supervisor.ps1),
rem NOT by this window - closing this window, a terminal or Claude Desktop does not stop them.

powershell -NoProfile -Command "$t = Get-ScheduledTask -TaskName 'PlantCare Servers' -ErrorAction SilentlyContinue; if ($t -and $t.Actions[0].Arguments -like ('*' + '%~dp0'.TrimEnd('\') + '*')) { exit 0 } else { exit 1 }"
if errorlevel 1 (
    echo [1/3] Installing the PlantCare background task for this folder - it then starts at every Windows login...
    powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0service\install.ps1"
    if errorlevel 1 (
        echo [ERROR] Could not register the scheduled task. See the message above.
        pause
        exit /b 1
    )
) else (
    echo [1/3] Starting the PlantCare background task - no duplicates are created if it is already running...
    schtasks /Run /TN "PlantCare Servers" >nul
)

echo [2/3] Waiting for the servers - AI models can take 1-2 minutes on first start...
set /a tries=0
:wait
curl -s -f -m 5 http://127.0.0.1:5173/ >nul 2>&1
if errorlevel 1 goto notyet
curl -s -m 5 http://127.0.0.1:8000/health 2>nul | findstr /C:"healthy" >nul
if errorlevel 1 goto notyet
goto ready
:notyet
set /a tries+=1
if %tries% geq 90 goto timeout_
ping -n 3 127.0.0.1 >nul
goto wait

:timeout_
echo [WARNING] Not all servers are ready yet. Status:
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0service\status.ps1"
echo Check the logs in "%~dp0logs".
pause
exit /b 1

:ready
echo [3/3] Opening PlantCare in your default browser...
start "" http://localhost:5173
echo.
echo ======================================================================
echo  PlantCare is RUNNING in the background:
echo  - Web app:  http://localhost:5173
echo  - Backend:  http://localhost:8080/api   (used by the mobile app too)
echo  - AI API:   http://localhost:8000/docs
echo  Mobile app: PlantCare-Mobile\start_mobile.bat
echo  Status: service\status.ps1   Stop: service\stop.ps1   Logs: logs\
echo ======================================================================
ping -n 9 127.0.0.1 >nul
