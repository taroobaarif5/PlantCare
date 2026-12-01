@echo off
title PlantCare Builder
cd /d "%~dp0"
echo Compiling PlantCare Java sources...
if not exist "bin" mkdir bin
javac -encoding UTF-8 -cp "lib\*" -d bin src\main\java\com\plantcare\config\*.java src\main\java\com\plantcare\model\*.java src\main\java\com\plantcare\db\*.java src\main\java\com\plantcare\service\*.java src\main\java\com\plantcare\server\*.java src\main\java\com\plantcare\ui\components\*.java src\main\java\com\plantcare\ui\views\*.java src\main\java\com\plantcare\ui\*.java src\main\java\com\plantcare\*.java
if %errorlevel% neq 0 (
    echo [ERROR] Compilation failed!
    exit /b %errorlevel%
)
if exist "src\main\resources" (
    xcopy /E /I /Y "src\main\resources" "bin\" >nul 2>&1
)
echo [SUCCESS] PlantCare compiled successfully to bin\
