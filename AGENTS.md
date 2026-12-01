# AGENTS.md

## Stack y restricción crítica
- **Godot 4.3+ (GDScript)**, sin plugins ni dependencias externas (el framework de pruebas es propio).
  UI y textos en **español**.
- **No usar** estas tecnologías (las usan otros grupos del curso): JavaScript/React, Python (Flask/NumPy/OpenCV),
  C#/Unity, C++/OpenCV/COLMAP/Ceres, Java/JavaFX.
- Fuente de verdad del planning: `KANBAN.md`. Mapa del repo: `README.md`. Diseño: `Docs/ARQUITECTURA.md`.

## Comandos
- `godot --headless --path . -s tests/ejecutar_pruebas.gd` — **única verificación** (suite headless, sale con
  código 0/1). Es la "prueba" del proyecto: no hay lint/typecheck aparte.
- `godot --path .` — abre la app (carga el preset «lente delgada + objeto»).
- Si Godot no está instalado, basta con descargar el binario estándar de godotengine.org
  (no requiere instalación ni sudo). La primera apertura importa recursos y crea `.godot/` (ya en .gitignore).

## Arquitectura — reglas de dependencias
- `scripts/core/` = matemática pura: **sin UI** y sin importar otros paquetes.
- `scripts/optics/` = modelo y motor de trazado: solo depende de `core`, **nunca de `ui`**.
- `scripts/analysis/` = resultados y mediciones (sensor, aberraciones, exportación).
- `scripts/ui/` = Control/Node3D + lógica de dibujo testeable (devuelve datos, no es la fuente de verdad).
- La escena de prueba se construye en `BancoOptico.escena_lente_delgada()` y sus variantes
  (`escena_microscopio`, `escena_lente_gruesa`, `escena_espejo`).
- Toda la lógica vive en clases testeables; `scripts/ui/main.gd` solo orquesta. Las pruebas son headless:
  **no se puede probar la UI renderizada**, así que no pongas lógica de negocio allí.

## Convenciones de la óptica (se aprendieron a golpes)
- Unidades: **mm** (banco), λ en **nm**, radianes. Eje óptico = **+X**; la luz viaja +X.
  En el diagrama 2D el Y del mundo apunta arriba (el canvas lo invierte).
- Las normales geométricas apuntan **hacia afuera** (lado `indiceExterno`). «Entra» ⇔ `dot(dir, N_geom) < 0`.
  `refractar`/`reflexionar` esperan N orientada **contra** el rayo (I·N ≤ 0).
- Los planos como cuádrica son **degenerados**: su gradiente se anula en la superficie.
  Crearlos siempre con `Cuadrica.crear_plano()` (rellena `normal_explicita`, el fallback que usa `normal_en`).
- `LENTE_DELGADA` = modelo ideal por pendientes (`m' = m − y/f`): imagen exacta sin aberración — es el
  "modo paraxial ideal" que verifican las pruebas con `1/f = 1/s + 1/s'`.
- `LENTE_GRUESA` = 2 superficies esféricas + grosor + índice n (fórmula del fabricante de lentes).
- El motor clasifica rayos: `PRINCIPAL` (altura 0), `MARGINAL` (borde de apertura), `ORDINARIO`.
  El diagrama 2D y la vista 3D los colorean por esa clase.

## Convenciones de código
- Archivos `.gd` en `snake_case`; clases/`class_name` en `PascalCase` cuando aplique; métodos y variables
  en **español** (`trazar_rayo`, `distancia_imagen`), siguiendo la regla: nombres técnicos en inglés para
  paquetes/estructura, español para métodos, variables y UI.
- Sin `class_name` globales: se usa `preload("res://...")` en cada archivo para mantener las dependencias
  explícitas y el proyecto headless-compatible.
- Compatibilidad: Godot **4.3** (formato `gd_scene format=3`).

## Metodología y tablero (Kanban, 4 sprints)
- 7 HUs, 24 tareas `T1.1…T4.6` (tabla completa en `KANBAN.md`).
- Estado actual: los 4 sprints están **implementados y verificados** con la suite headless.
- Cierre de sprint: implementar → `godot --headless --path . -s tests/ejecutar_pruebas.gd` verde →
  commit + push → mover las issues a «Hecho» en Projects #1 y cerrarlas con comentario de evidencia
  (archivos tocados + resultado de pruebas + hash del commit).
