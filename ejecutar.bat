@echo off
chcp 65001 >nul
cd /d "%~dp0"
where javac >nul 2>&1
if errorlevel 1 (
    echo No se encontro javac. Instala JDK 17 o superior y configura PATH.
    pause
    exit /b 1
)
echo Compilando archivos Java...
powershell -NoProfile -Command "javac -encoding UTF-8 -d . (Get-ChildItem -Recurse -Filter *.java).FullName; exit $LASTEXITCODE"
if errorlevel 1 (
    echo Error al compilar. Revisa los mensajes anteriores.
    pause
    exit /b 1
)
echo Abriendo interfaz grafica del Sistema de Torneos...
java Main
if errorlevel 1 pause
