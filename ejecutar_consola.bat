@echo off
chcp 65001 >nul
cd /d "%~dp0"
where javac >nul 2>&1
if errorlevel 1 (
    echo No se encontro javac. Instala JDK 17 o superior y configura PATH.
    pause
    exit /b 1
)
powershell -NoProfile -Command "javac -encoding UTF-8 -d . (Get-ChildItem -Recurse -Filter *.java).FullName; exit $LASTEXITCODE"
if errorlevel 1 (
    pause
    exit /b 1
)
java Main --consola
pause
