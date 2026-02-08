#!/bin/bash

# Compilation avec Ant
echo "==> Compilation du projet avec Ant..."
ant compile

# Vérification que la compilation a réussi
if [ $? -ne 0 ]; then
    echo "❌ La compilation a échoué. Abandon."
    exit 1
fi

# Exécution directe avec Java
echo ""
echo "==> Lancement du programme..."
java -cp build/bin hashlife.MainHashlife
