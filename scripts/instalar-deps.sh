#!/usr/bin/env bash
# ==========================================================
# scripts/instalar-deps.sh — Dependencias del Laboratorio de Óptica Geométrica
# Sistema: Fedora Linux (funciona en Fedora 40+)
#
# Instala:
#   1. JDK de Java (21 o superior) — lenguaje del proyecto
#   2. Maven — compilación y gestión de dependencias
#   (JavaFX y JUnit se descargan automáticamente por Maven vía pom.xml)
#
# Uso:  sudo ./scripts/instalar-deps.sh
# ==========================================================
set -euo pipefail

echo "== [1/2] JDK de Java (21+) =="
dnf install -y --skip-unavailable java-25-openjdk-devel

echo "== [2/2] Maven =="
dnf install -y --skip-unavailable maven

echo ""
echo "=========================================================="
echo "✅ Dependencias instaladas correctamente."
echo ""
echo "Verificación:"
java -version
mvn -version
echo ""
echo "Comandos del proyecto:"
echo "  mvn compile     # compilar"
echo "  mvn test        # probar el núcleo matemático"
echo "  mvn javafx:run  # ejecutar el laboratorio"
echo "=========================================================="
