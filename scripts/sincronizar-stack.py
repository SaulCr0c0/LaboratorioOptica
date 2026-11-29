#!/usr/bin/env python3
"""
scripts/sincronizar-stack.py — Sincroniza los textos del proyecto al stack Java + JavaFX.

Aplica un mapa de sustituciones (términos de Unreal Engine/C++ → Java/JavaFX) a:
  1. KANBAN.md (en el archivo, en el sitio)
  2. Títulos y cuerpos de las 24 issues del repositorio de GitHub

Uso:
  python3 scripts/sincronizar-stack.py

Requisitos: GitHub CLI (gh) autenticado. Es re-ejecutable (idempotente).
"""

import json
import subprocess
import sys

REPO = "SaulCr0c0/LaboratorioOptica"
KANBAN = "KANBAN.md"

# Orden = prioridad: las frases específicas primero, los términos generales al final.
REEMPLAZOS = [
    # --- Frases completas (específicas) ---
    ("Repo Git + proyecto UE5 (C++) + tablero GitHub Projects",
     "Repo Git + proyecto Java + JavaFX (Maven) + tablero GitHub Projects"),
    ("el proyecto de Unreal Engine con módulo C++", "el proyecto Java + JavaFX con Maven"),
    ("Proyecto UE5 con módulo C++ y esqueleto de la arquitectura",
     "Proyecto Java + JavaFX con estructura Maven y esqueleto de la arquitectura"),
    ("Trazado por lotes en C++ (nunca en Blueprints)", "Trazado por lotes en Java (nunca en la capa de UI)"),
    ("Actores C++: ALensActor, AMirrorActor, AApertureActor, ALightSourceActor con gizmos",
     "Clases de elementos: Lente, Espejo, Diafragma y Fuente con gizmos de edición"),
    ("ALensActor, AMirrorActor, AApertureActor, ALightSourceActor", "Lente, Espejo, Diafragma y Fuente"),
    ("URayDiagramWidget (UMG/Slate)", "DiagramaRayos2D sobre Canvas de JavaFX"),
    ("URayDiagramWidget", "DiagramaRayos2D"),
    ("widget principal (WBP_MainLab)", "panel principal (App.java)"),
    ("WBP_MainLab", "App.java"),
    ("actores de Unreal", "clases Java"),
    ("Actores C++", "Clases Java"),
    ("UI UMG en español", "UI JavaFX en español"),
    ("Widget C++", "Componente JavaFX"),
    ("panel de detalles", "panel de propiedades"),
    ("Escena de prueba guardada como nivel del proyecto",
     "Escena de prueba guardada como caso de prueba del proyecto"),
    ("el editor de Unreal", "la aplicación"),
    ("como textura dinámica", "como imagen WritableImage"),
    ("→ textura", "→ imagen (WritableImage)"),
    # --- Tipos C++ → clases Java ---
    ("FVector3d", "vectores double[]"),
    ("FHomogPoint", "PuntoHomogeneo"),
    ("FRayOptico", "RayoOptico"),
    ("FQuadrica", "Cuadrica"),
    ("FSuperficieOptica", "SuperficieOptica"),
    ("FElementoOptico", "ElementoOptico"),
    ("FMatrizABCD", "MatrizABCD"),
    ("FSensorTensor", "SensorTensor"),
    ("FMedicionesOpticas", "MedicionesOpticas"),
    ("FMapaAberraciones", "MapaAberraciones"),
    ("FWindowViewport", "WindowViewport"),
    ("FDiagramaRayos2D", "DiagramaRayos2D"),
    ("FConfigTrazado", "ConfigTrazado"),
    ("FQuat4d", "Cuaternio"),
    ("Source/LaboratorioOptica/Core/", "src/main/java/edu/graficacion/optica/core/"),
    # --- Términos generales (al final) ---
    ("Blueprints", "JavaFX"),
    ("UMG", "JavaFX"),
    ("Slate", "JavaFX"),
    ("Unreal Engine", "Java + JavaFX"),
    ("Unreal", "JavaFX"),
    ("UE5", "Java + JavaFX"),
    ("C++", "Java"),
]


def aplicar(texto: str) -> str:
    for viejo, nuevo in REEMPLAZOS:
        texto = texto.replace(viejo, nuevo)
    return texto


def gh(*args, stdin=None):
    r = subprocess.run(["gh", *args], capture_output=True, text=True, input=stdin)
    if r.returncode != 0:
        print(f"  ⚠ gh {' '.join(args[:3])}…: {r.stderr.strip()[:200]}", file=sys.stderr)
    return r.stdout.strip()


def sincronizar_kanban():
    print(f"== [1/2] Sincronizando {KANBAN} ==")
    with open(KANBAN, encoding="utf-8") as f:
        contenido = f.read()
    nuevo = aplicar(contenido)
    if nuevo != contenido:
        with open(KANBAN, "w", encoding="utf-8") as f:
            f.write(nuevo)
        print(f"  ✓ {KANBAN} actualizado")
    else:
        print(f"  ↷ {KANBAN} ya estaba sincronizado")


def sincronizar_issues():
    print("== [2/2] Sincronizando issues de GitHub ==")
    for num in range(1, 25):
        try:
            datos = json.loads(gh("issue", "view", str(num), "--repo", REPO, "--json", "title,body"))
        except (ValueError, KeyError):
            print(f"  ⚠ #{num}: no se pudo leer")
            continue
        nuevo_titulo = aplicar(datos["title"])
        nuevo_cuerpo = aplicar(datos["body"])
        if nuevo_titulo == datos["title"] and nuevo_cuerpo == datos["body"]:
            print(f"  ↷ #{num} ya estaba sincronizado")
            continue
        gh("issue", "edit", str(num), "--repo", REPO, "--title", nuevo_titulo,
           "--body-file", "-", stdin=nuevo_cuerpo)
        print(f"  ✓ #{num} actualizado")


def main():
    print("Sincronizando textos al stack Java + JavaFX\n")
    sincronizar_kanban()
    sincronizar_issues()
    print("\n🎉 Sincronización completada.")


if __name__ == "__main__":
    main()
