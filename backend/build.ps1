# PlantCare Windows PowerShell Build Script
Write-Host "==========================================================" -ForegroundColor Green
Write-Host "[BUILD] Building PlantCare Desktop Application..." -ForegroundColor Green
Write-Host "==========================================================" -ForegroundColor Green

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ScriptDir

# Check Java
java -version 2>&1 | Out-Null
if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Java is not in PATH! Please install JDK 17+." -ForegroundColor Red
    exit 1
}

# Ensure lib dependencies exist
if (-not (Test-Path "lib\sqlite-jdbc-3.46.1.3.jar") -or -not (Test-Path "lib\flatlaf-3.5.4.jar") -or -not (Test-Path "lib\gson-2.11.0.jar")) {
    Write-Host "Downloading dependencies to lib/..." -ForegroundColor Yellow
    New-Item -ItemType Directory -Force -Path "lib" | Out-Null
    if (-not (Test-Path "lib\sqlite-jdbc-3.46.1.3.jar")) {
        Invoke-WebRequest -Uri "https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.46.1.3/sqlite-jdbc-3.46.1.3.jar" -OutFile "lib\sqlite-jdbc-3.46.1.3.jar"
    }
    if (-not (Test-Path "lib\flatlaf-3.5.4.jar")) {
        Invoke-WebRequest -Uri "https://repo1.maven.org/maven2/com/formdev/flatlaf/3.5.4/flatlaf-3.5.4.jar" -OutFile "lib\flatlaf-3.5.4.jar"
    }
    if (-not (Test-Path "lib\gson-2.11.0.jar")) {
        Invoke-WebRequest -Uri "https://repo1.maven.org/maven2/com/google/code/gson/gson/2.11.0/gson-2.11.0.jar" -OutFile "lib\gson-2.11.0.jar"
    }
}

# Compile main source code
New-Item -ItemType Directory -Force -Path "bin" | Out-Null
$sources = Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName
Write-Host "Compiling $($sources.Count) Java classes..." -ForegroundColor Cyan
javac -encoding UTF-8 -cp "lib\*" -d bin $sources

if ($LASTEXITCODE -eq 0) {
    if (Test-Path "src\main\resources") {
        Copy-Item -Path "src\main\resources\*" -Destination "bin" -Recurse -Force
    }
    Write-Host "[SUCCESS] Main sources compiled successfully to bin/" -ForegroundColor Green
} else {
    Write-Host "[ERROR] Compilation failed." -ForegroundColor Red
    exit 1
}

# Compile test classes
if (Test-Path "src\test\java") {
    $tests = Get-ChildItem -Path "src\test\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName
    if ($tests.Count -gt 0) {
        Write-Host "Compiling automated test suite..." -ForegroundColor Cyan
        javac -encoding UTF-8 -cp "bin;lib\*" -d bin $tests
    }
}

Write-Host "==========================================================" -ForegroundColor Green
Write-Host "Build complete! To run the app, execute: .\run.ps1" -ForegroundColor Green
Write-Host "==========================================================" -ForegroundColor Green
