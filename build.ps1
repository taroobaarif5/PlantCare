# PlantCare Root Build Script
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ScriptDir

Write-Host "==========================================================" -ForegroundColor Green
Write-Host "  Building PlantCare (Backend & Frontend)..." -ForegroundColor Green
Write-Host "==========================================================" -ForegroundColor Green

Write-Host "`n[1/2] Building Java SQLite Backend..." -ForegroundColor Cyan
Set-Location "$ScriptDir\backend"
& .\build.ps1

if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Backend build failed!" -ForegroundColor Red
    Set-Location $ScriptDir
    exit 1
}

Write-Host "`n[2/2] Checking React Frontend..." -ForegroundColor Cyan
Set-Location "$ScriptDir\frontend"
if (-not (Test-Path "node_modules")) {
    Write-Host "Installing npm dependencies..." -ForegroundColor Yellow
    npm install
}
Write-Host "[SUCCESS] Frontend ready." -ForegroundColor Green

Set-Location $ScriptDir
Write-Host "`n==========================================================" -ForegroundColor Green
Write-Host "All components built! Run .\run_modern.ps1 or .\run_modern.bat to launch." -ForegroundColor Green
Write-Host "==========================================================" -ForegroundColor Green
