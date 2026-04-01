#!/bin/bash

echo "╔══════════════════════════════════════════╗"
echo "║  ESIGELEC - Build et Lancement           ║"
echo "╚══════════════════════════════════════════╝"
echo ""

# Vérifier Java
if ! command -v java &> /dev/null; then
    echo "[ERREUR] Java n'est pas installé."
    echo "Installez Java 17+ : https://adoptium.net/"
    exit 1
fi

if ! command -v javac &> /dev/null; then
    echo "[ERREUR] javac (JDK) n'est pas installé."
    echo "Installez le JDK 17+ : https://adoptium.net/"
    exit 1
fi

echo "Java détecté :"
java -version
echo ""

# Créer dossier de sortie
mkdir -p out

echo "[1/2] Compilation en cours..."
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt
EXIT_CODE=$?
rm sources.txt

if [ $EXIT_CODE -ne 0 ]; then
    echo "[ERREUR] Compilation échouée."
    exit 1
fi

echo "[2/2] Lancement de l'application..."
echo ""
java -cp out esigelec.Main
