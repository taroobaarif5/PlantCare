# PlantCare Backend API Server Launcher
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ScriptDir

Write-Host "========================================================" -ForegroundColor Green
Write-Host "  Starting PlantCare Java REST Backend (Port 8080)..." -ForegroundColor Green
Write-Host "========================================================" -ForegroundColor Green

if (-not (Test-Path "bin\com\plantcare\server\ApiServer.class")) {
    Write-Host "Compiling backend sources..." -ForegroundColor Cyan
    .\build.ps1
}

if ([string]::IsNullOrWhiteSpace($env:GEMINI_API_KEY)) {
    Write-Host "[NOTICE] GEMINI_API_KEY is not set." -ForegroundColor Yellow
    Write-Host "         PlantCare will run in OFFLINE fallback mode (rule-based diagnosis)." -ForegroundColor Yellow
    Write-Host "         To enable Google Gemini vision: `$env:GEMINI_API_KEY='your_api_key'`n" -ForegroundColor Yellow
} else {
    Write-Host "[OK] GEMINI_API_KEY detected. Real Google Gemini AI vision diagnosis enabled.`n" -ForegroundColor Green
}

Write-Host "Java REST API server listening at http://localhost:8080/api" -ForegroundColor Cyan
java -cp "bin;lib\*" com.plantcare.server.ApiServer
