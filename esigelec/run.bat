@echo off
echo ╔══════════════════════════════════════════╗
echo ║  ESIGELEC - Build et Lancement           ║
echo ╚══════════════════════════════════════════╝
echo.

:: Vérifier Java
java -version >nul 2>&1
if errorlevel 1 (
    echo [ERREUR] Java n'est pas installé ou pas dans le PATH.
    echo Téléchargez Java 17+ sur https://adoptium.net/
    pause
    exit /b 1
)

:: Créer dossier de sortie
if not exist "out" mkdir out

echo [1/2] Compilation...
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
del sources.txt

if errorlevel 1 (
    echo [ERREUR] Compilation échouée.
    pause
    exit /b 1
)

echo [2/2] Lancement...
echo.
java -cp out esigelec.Main

pause
