#!/usr/bin/env bash
# ==========================================================
# scripts/instalar-unreal.sh — Instalación de Unreal Engine 5.6 desde código fuente
# Sistema: Fedora Linux 44
#
# REQUISITO PREVIO (manual, una sola vez):
#   Tu cuenta GitHub debe tener acceso al repositorio privado EpicGames/UnrealEngine:
#     1. Crea una cuenta en https://www.unrealengine.com
#     2. Vincula tu GitHub: https://www.unrealengine.com/account/connections
#     3. Acepta el EULA: https://www.unrealengine.com/eula
#   Verifica el acceso con:  gh api repos/EpicGames/UnrealEngine --jq .full_name
#
# Uso:  ./scripts/instalar-unreal.sh [rama]
#       rama por defecto: 5.6   (también válidas: 5.5, 5.4, ue5-main)
#
# NOTA: el clonado (~50 GB) y la compilación (1-3 h en 16 núcleos) tardan.
# ==========================================================
set -euo pipefail

RAMA="${1:-5.6}"
DIR_UE="$HOME/UnrealEngine"
NPROC="$(nproc)"

echo "== Comprobando acceso a EpicGames/UnrealEngine =="
if ! gh api repos/EpicGames/UnrealEngine --jq .full_name >/dev/null 2>&1; then
    echo "❌ Tu cuenta GitHub NO tiene acceso al código fuente de Unreal Engine."
    echo "   Sigue estos pasos y vuelve a ejecutar este script:"
    echo "     1. https://www.unrealengine.com/account/connections  (vincula GitHub)"
    echo "     2. https://www.unrealengine.com/eula                  (acepta el EULA)"
    exit 1
fi
echo "✅ Acceso confirmado."

if [ ! -d "$DIR_UE" ]; then
    echo "== Clonando Unreal Engine $RAMA (~50 GB, puede tardar 30-60 min) =="
    git clone --branch "$RAMA" --single-branch --depth 1 \
        git@github.com:EpicGames/UnrealEngine.git "$DIR_UE"
fi

cd "$DIR_UE"

echo "== Ejecutando Setup.sh (descarga toolchain y SDKs) =="
./Setup.sh

echo "== Generando archivos de proyecto =="
./GenerateProjectFiles.sh

echo "== Compilando el editor de Unreal Engine con $Nproc núcleos (1-3 h) =="
make -C Engine/Build/BatchFiles/Linux -j"$NPROC" UnrealEditor

echo ""
echo "=========================================================="
echo "✅ Unreal Engine $RAMA compilado en: $DIR_UE"
echo "   Editor: $DIR_UE/Engine/Binaries/Linux/UnrealEditor"
echo "   Abre el proyecto: $DIR_UE/Engine/Binaries/Linux/UnrealEditor \\\n     /home/saulcr0co/Documents/Graficacion/ProyectoGraficacionUltimoParcial/LaboratorioOptica.uproject"
echo "=========================================================="
