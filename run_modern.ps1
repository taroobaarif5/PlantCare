# PlantCare Modern Vertical UI Launcher
Write-Host "==========================================================" -ForegroundColor Green
Write-Host "       PLANTCARE - BOTANICAL APPLICATION LAUNCHER         " -ForegroundColor Green
Write-Host "==========================================================" -ForegroundColor Green

Set-Location $PSScriptRoot

if ([string]::IsNullOrWhiteSpace($env:GEMINI_API_KEY)) {
    Write-Host "[NOTICE] GEMINI_API_KEY is not set." -ForegroundColor Yellow
    Write-Host "         PlantCare will run in OFFLINE fallback mode (rule-based diagnosis)." -ForegroundColor Yellow
    Write-Host "         To enable Google Gemini vision: `$env:GEMINI_API_KEY='your_api_key'`n" -ForegroundColor Yellow
} else {
    Write-Host "[OK] GEMINI_API_KEY detected. Real Google Gemini AI vision diagnosis enabled.`n" -ForegroundColor Green
}

# 1. Start Java Backend
Write-Host "[1/3] Starting Java SQLite Backend Server on http://localhost:8080..." -ForegroundColor Cyan
Set-Location "backend"
$javaJob = Start-Process -FilePath "java" -ArgumentList "-cp `"bin;lib\*`" com.plantcare.server.ApiServer" -PassThru -WindowStyle Hidden
Set-Location ..

Start-Sleep -Seconds 2

# 2. Start Frontend Dev Server
Write-Host "[2/3] Starting Modern Vertical React Frontend on http://localhost:5173..." -ForegroundColor Cyan
Set-Location "frontend"
$npmJob = Start-Process -FilePath "cmd.exe" -ArgumentList "/c npm run dev" -PassThru -WindowStyle Hidden
Set-Location ..

Start-Sleep -Seconds 3

# 3. Open Browser
Write-Host "[3/3] Opening PlantCare in default browser..." -ForegroundColor Green
Start-Process "http://localhost:5173"

Write-Host "`nPlantCare is now active! Close the browser when done." -ForegroundColor Green
