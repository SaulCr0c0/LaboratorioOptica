#!/usr/bin/env bash
# ==========================================================
# scripts/instalar-deps.sh — Dependencias del Laboratorio de Óptica Geométrica
# Sistema: Fedora Linux 44 (funciona también en Fedora/RHEL/CentOS con dnf)
#
# Instala:
#   1. Toolchain de compilación C++ (clang es el compilador que usa UE5 en Linux)
#   2. Librerías de desarrollo gráfico (X11, OpenGL, Vulkan) que requiere el editor de Unreal
#   3. Utilidades de compresión y red que requiere Setup.sh de Unreal Engine
#   4. Utilidades del flujo de trabajo (git, gh, ninja)
#
# Uso:  sudo ./scripts/instalar-deps.sh
# ==========================================================
set -euo pipefail

echo "== [1/4] Toolchain de compilación C++ (clang/lld/llvm + gcc) =="
dnf install -y --skip-unavailable \
    clang \
    lld \
    llvm \
    gcc \
    gcc-c++ \
    make \
    cmake \
    ninja-build \
    binutils-devel \
    libatomic

echo "== [2/4] Librerías de desarrollo gráfico (para el editor de Unreal Engine) =="
dnf install -y --skip-unavailable \
    libX11-devel \
    libXcursor-devel \
    libXinerama-devel \
    libXi-devel \
    libXrandr-devel \
    libXcomposite-devel \
    libXrender-devel \
    mesa-libGL-devel \
    mesa-libGLU-devel \
    mesa-libEGL-devel \
    vulkan-loader-devel \
    mesa-vulkan-drivers \
    freetype-devel \
    fontconfig-devel \
    SDL2-devel \
    gtk3-devel

echo "== [3/4] Utilidades de compresión, red y sistema (Setup.sh de UE) =="
dnf install -y --skip-unavailable \
    bzip2 \
    tar \
    unzip \
    zip \
    curl \
    wget \
    openssl-devel \
    zlib-devel \
    ncurses-devel \
    python3

echo "== [4/4] Utilidades del flujo de trabajo =="
dnf install -y --skip-unavailable git gh ninja-build

echo ""
echo "=========================================================="
echo "✅ Dependencias instaladas correctamente."
echo ""
echo "Siguientes pasos para Unreal Engine 5 (fuente en Linux):"
echo "  1. Vincula tu cuenta GitHub con tu cuenta Epic Games en:"
echo "     https://www.unrealengine.com/account/connections"
echo "  2. Acepta el EULA de Unreal Engine en:"
echo "     https://www.unrealengine.com/eula"
echo "  3. Ejecuta:  ./scripts/instalar-unreal.sh"
echo "     (clona UE 5.6, ejecuta Setup.sh y compila el editor)"
echo "=========================================================="
