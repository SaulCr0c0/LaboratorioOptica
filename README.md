# 🔬 Laboratorio Virtual de Óptica Geométrica — Ray Tracing Educativo en 3D

> **Propuesta 5 · Proyecto de Graficación (Último Parcial)**
> Aplicación interactiva construida en **Godot 4 (GDScript)** donde el usuario diseña sistemas ópticos
> (lentes, espejos, diafragmas y fuentes de luz) sobre un **banco óptico virtual 3D** y el sistema traza
> haces de rayos luminosos en tiempo real, forma la imagen sobre un **sensor virtual** y explica cada paso
> mediante su fundamento geométrico y matricial.

El documento original del proyecto es [`propuesta5.html`](propuesta5.html).

---

## 📌 Estado actual

| Fase | Estado |
|---|---|
| Definición de arquitectura y documentación | ✅ Completada |
| Pivote de stack → **Godot 4 + GDScript** (vistas 3D) | ✅ Completado |
| Núcleo matemático y motor de trazado | ✅ Completado |
| Banco óptico interactivo + diagrama 2D | ✅ Completado |
| Microscopio compuesto + mediciones + vista 3D orbital | ✅ Completado |
| Sensor, aberraciones, exportación y pulido | ✅ Completado |
| Suite de pruebas headless (Godot Test Runner propio) | ✅ Completado |

> 📜 **Historial de stack:** el proyecto se inició con **Unreal Engine 5** (inestable en el equipo), se
> migró a **Java + JavaFX** y finalmente se reescribió en **Godot 4** para lograr **vistas 3D de calidad**
> con un motor de render moderno. El tablero Kanban, las HUs y las tareas no cambiaron: solo el stack.
> El historial completo de la versión Java queda en el historial de git.

El avance detallado se gestiona en **[`KANBAN.md`](KANBAN.md)**.

---

## 🚀 Cómo ejecutarlo

### Requisitos
- **Godot 4.3+** (descarga estándar, sin plugins ni dependencias externas).

### Abrir el proyecto
```bash
godot --path .            # abre el editor con el proyecto
godot --path . --editor   # explícito
```
O desde el Gestor de Proyectos de Godot: *Importar* → seleccionar `project.godot` → *Editar*.

### Ejecutar la aplicación
```bash
godot --path .
```
Al arrancar carga el preset **«Lente delgada + objeto»** y se puede:
- **Orbitar la cámara 3D** (arrastrar), hacer **zoom** (rueda) y **desplazar** (clic derecho).
- Cambiar la escena (lente delgada, microscopio, lente gruesa, espejo) desde el panel.
- Ajustar distancia objeto, altura, foco y apertura con los deslizadores.
- Ver el **diagrama de rayos 2D** y el **diagrama de manchas** (plano focal) actualizarse en vivo.
- **Exportar JSON** (escena + mediciones) y **PNG** (captura de la vista 3D).

### Ejecutar las pruebas (headless)
```bash
godot --headless --path . -s tests/ejecutar_pruebas.gd
```
Sale con código `0` si todas pasan y `1` si hay fallos — el equivalente a `mvn test`.

---

## 🗂️ Dónde está todo (mapa del repositorio)

```
LaboratorioOptica/
├── README.md                    ← Estás aquí: mapa general del proyecto
├── KANBAN.md                    ← Metodología: sprints, HUs y tareas (para GitHub Projects)
├── AGENTS.md                    ← Contexto operativo para agentes / colaboradores
├── propuesta5.html              ← Propuesta original del proyecto (documento de referencia)
│
├── project.godot                ← Configuración del proyecto Godot
├── icon.svg                     ← Icono de la aplicación
│
├── Docs/
│   └── ARQUITECTURA.md          ← Arquitectura técnica: módulos, flujos y decisiones
│
├── scenes/
│   └── main.tscn                ← Escena principal (raíz de la UI)
│
├── scripts/
│   ├── core/                    ← Matemática pura (sin dependencias de UI)
│   │   ├── rayo_optico.gd       ← Rayo: origen + dirección + pendientes
│   │   ├── cuadrica.gd          ← Intersección rayo-esfera / rayo-plano + normales
│   │   ├── optica_matematica.gd ← Snell, reflexión, TIR, lente delgada
│   │   └── window_viewport.gd   ← Transformación window-viewport 2D
│   │
│   ├── optics/                  ← Modelo óptico y motor de trazado
│   │   ├── elemento_optico.gd   ← Lente delgada/gruesa, espejo, diafragma, sensor
│   │   ├── superficie_optica.gd ← Cara esférica/planas de una lente gruesa
│   │   ├── motor_trazado.gd     ← Trazado de rayos por la cadena de elementos
│   │   ├── segmento_trazado.gd  ← Tramo recto entre interacciones
│   │   ├── matriz_abcd.gd       ← Matriz óptica paraxial ABCD
│   │   └── banco_optico.gd      ← Banco óptico + escenas predefinidas
│   │
│   ├── analysis/                ← Resultados y mediciones
│   │   ├── sensor_tensor.gd     ← Sensor virtual + diagrama de manchas (RMS, r90)
│   │   ├── mapa_aberraciones.gd ← Mapeo de aberraciones por altura de campo
│   │   ├── mediciones_opticas.gd← ABCD vs trazado, explicación paso a paso
│   │   └── exportador.gd        ← Exportación JSON + PNG
│   │
│   └── ui/                      ← Interfaz y visualización (JavaFX → Control/Node3D)
│       ├── main.gd              ← Orquestador de la app (equivalente a App.java)
│       ├── panel_control.gd     ← Escenas, deslizadores, mediciones, exportar
│       ├── visualizador_3d.gd   ← Mesa, elementos, haces de rayos (3D)
│       ├── camara_orbital.gd    ← Cámara 3D orbital (orbitar/zoom/pan)
│       ├── diagrama_rayos_2d.gd ← Diagrama window-viewport de rayos
│       └── plano_focal_2d.gd    ← Spot diagram + círculos RMS/r90
│
├── tests/                       ← Suite de pruebas headless (framework propio, sin dependencias)
│   ├── prueba_base.gd           ← Micro-framework (afirmar, afirmar_cerca, …)
│   ├── ejecutar_pruebas.gd      ← Runner: godot --headless -s tests/ejecutar_pruebas.gd
│   └── test_*.gd                ← 12 suites: núcleo, Snell, intersecciones, lentes,
│                                  ABCD, motor, window-viewport, banco, sensor,
│                                  aberraciones, exportación, escena UI
│
└── scripts/                     ← Utilidades de GitHub / instalación
    ├── armar-tablero.py         ← Crea etiquetas, issues y tablero (GitHub Projects)
    └── sincronizar-stack.py     ← Sincroniza el mapa de sustitución de términos
```

---

## 🧠 Conceptos que implementa

- **Trazado de rayos (ray tracing) geométrico** en el plano y en 3D: intersección rayo-esfera/plano,
  ley de **Snell** vectorial, **reflexión** especular y **reflexión total interna (TIR)**.
- **Lente delgada** ideal (`m' = m − y/f`, `1/f = 1/s + 1/s'`) y **lente gruesa** real por caras esféricas.
- **Matriz ABCD paraxial** para verificar el comportamiento del sistema frente al trazado real.
- **Sensor virtual** con diagrama de **manchas** (spot diagram), radio **RMS**, **r90** y centroide.
- **Mapa de aberraciones** por altura de campo (esférica, coma, astimastismo, curvatura de campo).
- **Vista 3D** del banco óptico con materiales de cristal, iluminación con sombras y haces emisivos.

## ⚙️ Convenciones

- Unidades: **mm** en todo el banco óptico; λ en **nm**; ángulos en **radianes**.
- El **eje óptico es +X** y la luz viaja hacia +X. En el diagrama 2D el Y del mundo apunta arriba.
- Las **normales geométricas apuntan hacia afuera** (lado `indiceExterno`).
  «Entra» ⇔ `dot(dir, N_geom) < 0`; `refractar`/`reflexionar` esperan la normal **contra** el rayo (`I·N ≤ 0`).
- Los planos como cuádrica son **degenerados**: usar `Cuadrica.crear_plano()` (rellena `normal_explicita`).
