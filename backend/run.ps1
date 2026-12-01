# PlantCare Windows PowerShell Launcher Script
Write-Host "==========================================================" -ForegroundColor Green
Write-Host "[LAUNCH] Launching PlantCare Desktop Application..." -ForegroundColor Green
Write-Host "==========================================================" -ForegroundColor Green

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ScriptDir

# Check Java installation
java -version 2>&1 | Out-Null
if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Java is not found in PATH! Please install JDK 17+ and add it to PATH." -ForegroundColor Red
    pause
    exit 1
}

# Ensure lib directory contains dependencies
if (-not (Test-Path "lib\sqlite-jdbc-3.46.1.3.jar") -or -not (Test-Path "lib\flatlaf-3.5.4.jar")) {
    Write-Host "Downloading required dependencies to lib/..." -ForegroundColor Yellow
    New-Item -ItemType Directory -Force -Path "lib" | Out-Null
    Invoke-WebRequest -Uri "https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.46.1.3/sqlite-jdbc-3.46.1.3.jar" -OutFile "lib\sqlite-jdbc-3.46.1.3.jar"
    Invoke-WebRequest -Uri "https://repo1.maven.org/maven2/com/formdev/flatlaf/3.5.4/flatlaf-3.5.4.jar" -OutFile "lib\flatlaf-3.5.4.jar"
}

# Build if bin does not exist or Main.class is missing
if (-not (Test-Path "bin\com\plantcare\Main.class")) {
    Write-Host "Compiling PlantCare source files..." -ForegroundColor Cyan
    New-Item -ItemType Directory -Force -Path "bin" | Out-Null
    $sources = Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName
    javac -encoding UTF-8 -cp "lib\*" -d bin $sources
    if ($LASTEXITCODE -ne 0) {
        Write-Host "[ERROR] Compilation failed!" -ForegroundColor Red
        pause
        exit 1
    }
}

# Run Application
Write-Host "Opening PlantCare GUI..." -ForegroundColor Green
java -cp "bin;lib\*" com.plantcare.Main
