# 🔬 Laboratorio Virtual de Óptica Geométrica — Ray Tracing Educativo

> **Propuesta 5 · Proyecto de Graficación (Último Parcial)**
> Plataforma interactiva construida en **Unreal Engine 5 (Blueprints + C++)** donde el usuario diseña sistemas ópticos (lentes, espejos, diafragmas y fuentes de luz) sobre un **banco óptico virtual** y el sistema traza haces de rayos luminosos en tiempo real, forma la imagen sobre un **sensor virtual** y explica cada paso mediante su fundamento geométrico y matricial.

El documento original del proyecto es [`propuesta5.html`](propuesta5.html).

---

## 📌 Estado actual

| Fase | Estado |
|---|---|
| Definición de arquitectura y documentación | ✅ Completada |
| Sprint 1 — Núcleo matemático y motor de trazado | ⏳ Pendiente |
| Sprint 2 — Banco óptico interactivo + diagrama 2D | ⏳ Pendiente |
| Sprint 3 — Microscopio compuesto + mediciones + vista 3D | ⏳ Pendiente |
| Sprint 4 — Sensor, aberraciones, exportación y pulido | ⏳ Pendiente |

El avance detallado se gestiona en el tablero Kanban: ver **[`KANBAN.md`](KANBAN.md)**.

---

## 🗂️ Dónde está todo (mapa del repositorio)

```
LaboratorioOptica/
├── README.md                    ← Estás aquí: mapa general del proyecto
├── KANBAN.md                    ← Metodología completa: sprints, HUs y tareas (para GitHub Projects)
├── propuesta5.html              ← Propuesta original del proyecto (documento de referencia)
│
├── Docs/
│   └── ARQUITECTURA.md          ← Arquitectura técnica: clases, flujos y decisiones
│
├── scripts/                     ← Utilidades de instalación y automatización
│   ├── instalar-deps.sh         ← Instala toolchain C++ y librerías del editor (Fedora)
│   ├── instalar-unreal.sh       ← Compila Unreal Engine 5.6 desde el código fuente
│   └── armar-tablero.py         ← Arma el tablero Kanban en GitHub (etiquetas + issues + Projects)
│
├── LaboratorioOptica.uproject   ← Archivo de proyecto de Unreal Engine (ábrelo para trabajar)
├── Config/                      ← Configuración del proyecto UE (motor y juego)
│   ├── DefaultEngine.ini
│   └── DefaultGame.ini
│
├── Content/                     ← Assets de Unreal creados en el editor
│   │                              (niveles, materiales, Blueprints, widgets UMG)
│   └── .gitkeep                   ← Se llena en el Sprint 2 en adelante
│
└── Source/                      ← ★ Todo el código C++ del motor ★
    ├── LaboratorioOptica.Target.cs        ← Target de juego (compilación)
    ├── LaboratorioOpticaEditor.Target.cs  ← Target de editor
    └── LaboratorioOptica/                 ← Módulo principal
        ├── LaboratorioOptica.Build.cs     ← Dependencias del módulo (UMG, Slate, RenderCore…)
        │
        ├── Public/                        ← Cabeceras (interfaz de cada componente)
        │   ├── LaboratorioOptica.h        ← Definición del módulo
        │   ├── Core/                      ← Núcleo matemático
        │   │   ├── OpticRay.h             ← Rayos (origen+dir.) y coordenadas homogéneas [3.3, 3.5]
        │   │   ├── OpticMath.h            ← Snell vectorial, reflexión, TIR, cuaternios, window-viewport
        │   │   └── Quadric.h              ← Cuádricas y matrices 4×4 homogéneas [3.5, 3.11]
        │   ├── Optics/                    ← Modelado óptico
        │   │   ├── OpticSurface.h         ← Superficies: esfera, plano, cuádrica + intersecciones
        │   │   ├── OpticalElements.h      ← Lente, espejo, diafragma (punto-en-círculo), fuente
        │   │   ├── TracingEngine.h        ← Motor de trazado: Snell, reflexión, RIT, recortes
        │   │   └── OpticalMatrix.h        ← Matrices ABCD paraxiales y mediciones [3.1, 3.7]
        │   ├── Analysis/                  ← Resultados
        │   │   ├── SensorTensor.h         ← Sensor virtual H×W (tensor de radiancia) [3.1]
        │   │   ├── Measurements.h         ← Imagen real/virtual, aumento, focal efectiva
        │   │   └── Aberrations.h          ← Esférica, cromática (Cauchy), coma [3.9]
        │   └── UI/
        │       └── RayDiagramWidget.h     ← Diagrama de rayos 2D y window-viewport [3.10]
        │
        └── Private/                       ← Implementaciones (.cpp) — se llenan durante los sprints
            └── LaboratorioOptica.cpp      ← Implementación del módulo
```

**Los números entre corchetes `[3.x]`** referencian los temas del temario del curso (ver tabla de trazabilidad más abajo).

---

## 🧭 Cómo navegar el proyecto según lo que busques

| Si quieres saber… | Mira… |
|---|---|
| Qué se va a hacer y en qué orden | [`KANBAN.md`](KANBAN.md) → planning de sprints |
| Qué es cada HU y sus criterios de aceptación | [`KANBAN.md`](KANBAN.md) → historias de usuario |
| Cómo se organiza el código y por qué | [`Docs/ARQUITECTURA.md`](Docs/ARQUITECTURA.md) |
| Qué hace una clase específica | Su cabecera en `Source/LaboratorioOptica/Public/` (cada una documenta su HU, sprint y tareas) |
| El enunciado original del proyecto | [`propuesta5.html`](propuesta5.html) |
| Cómo se arma el tablero en GitHub | [`KANBAN.md`](KANBAN.md) → sección "Tablero en GitHub Projects" |
| Cómo instalar las dependencias y Unreal | [`scripts/`](scripts/) → `instalar-deps.sh` e `instalar-unreal.sh` |

---

## 🛠️ Requisitos

- **Unreal Engine 5.3 o superior** (el `.uproject` está asociado a 5.6; si tu versión es otra, cambia el campo `EngineAssociation` en `LaboratorioOptica.uproject`)
- IDE: **Visual Studio 2022** (Windows) con el workload "Game development with C++", **Rider**, o un editor C++ en Linux
- **Git** (y cuenta GitHub para el tablero Kanban)

> 💡 En Fedora hay scripts listos: `sudo ./scripts/instalar-deps.sh` instala el toolchain C++ y las librerías del editor, y `./scripts/instalar-unreal.sh` clona y compila Unreal Engine 5.6 desde el código fuente (requiere vincular tu cuenta Epic: <https://www.unrealengine.com/account/connections>).

## ▶️ Cómo abrir y ejecutar

1. Clona el repositorio:
   ```bash
   git clone git@github.com:SaulCr0c0/LaboratorioOptica.git
   ```
2. Genera los archivos de proyecto:
   - **Windows:** clic derecho sobre `LaboratorioOptica.uproject` → *Generate Visual Studio project files*
   - **Linux:** `./GenerateProjectFiles.sh` desde el directorio del motor, o abre el `.uproject` directamente
3. Abre `LaboratorioOptica.uproject` (primera apertura: compila el módulo C++).
4. Para probar el código: botón derecho en el Content Browser → *C++ Class* no es necesario; cada sprint documenta su escena de prueba en las tarjetas del Kanban.

> ⚠️ Las carpetas `Binaries/`, `Intermediate/` y `Saved/` son generadas por el motor y están excluidas de Git (ver `.gitignore`).

---

## 📐 Resumen de la arquitectura

El motor sigue la cadena de trazado de la propuesta:

```
Fuente de luz (haces de rayos)
      │  rayo = (origen homogéneo, dirección)          [3.3, 3.5]
      ▼
Intersección rayo–superficie (ecuación de 2.º grado)   [3.11]
      │  esfera / plano / cuádrica (matriz 4×4)         [3.5]
      ▼
Encuentro óptico
      ├─ Reflexión especular   R = I − 2(I·N)N          [3.3]
      ├─ Refracción (Snell vectorial)                   [3.3]
      └─ Reflexión interna total si θ > θc = asin(n₂/n₁) [3.11]
      ▼
Recorte por diafragmas (punto-en-círculo) + culling     [3.11]
      ▼
Acumulación en el sensor H×W (tensor de radiancia)      [3.1, 3.7]
      ▼
Visualización multi-viewport                            [3.8, 3.10]
      ├─ Diagrama de rayos 2D (window-viewport, marginales/principales)
      ├─ Vista 3D del banco (órbita de cámara con cuaterniones)
      └─ Plano focal / sensor (imagen + mapa de aberraciones)
      ▼
Exportación PNG + JSON (mediciones ópticas)
```

El detalle completo —clases, fórmulas, decisiones técnicas y plan de implementación por sprint— está en [`Docs/ARQUITECTURA.md`](Docs/ARQUITECTURA.md).

---

## 🧪 Entregable del proyecto (según la propuesta)

1. **Diagrama de rayos interactivo** (rayos marginales y principales) en tiempo real
2. **Cálculo automático**: imagen real/virtual, aumento lateral y distancia focal efectiva
3. **Mapa de aberraciones** (esférica, cromática, coma) sobre el plano focal
4. **Visualización multi-viewport**: diagrama 2D · vista 3D del banco óptico · sensor con la imagen formada
5. **Exportación** del diagrama y de la imagen (PNG + JSON con mediciones ópticas)

**Reto central:** simular un microscopio compuesto de tres lentes (preset incluido desde el Sprint 3).

---

## 📚 Trazabilidad con el temario del curso

| Tema | Dónde se aplica en este proyecto |
|---|---|
| 3.1 Álgebra lineal e imágenes | Sensor H×W como tensor de radiancia; acumulación algebraica (`Analysis/SensorTensor.h`) |
| 3.2 Sistemas de coordenadas | Cadena objeto → elemento óptico → banco → cámara → píxeles (`Core/OpticRay.h`, `Analysis/Measurements.h`) |
| 3.3 Vectores | Rayo como par (origen, dirección); normales; Snell y reflexión con producto punto y cruz (`Core/OpticMath.h`) |
| 3.4 Transformaciones lineales | Rotación/escalado de lentes para sistemas desalineados (coma, astigmatismo) (`Optics/OpticalElements.h`) |
| 3.5 Coordenadas homogéneas | Puntos en el infinito (haces paralelos) y cuádricas 4×4 (`Core/OpticRay.h`, `Core/Quadric.h`) |
| 3.6 Transformaciones afines | Posicionamiento de elementos sobre el banco (`Optics/OpticalElements.h`) |
| 3.7 Proyecciones | Ecuación de la lente delgada, proyección perspectiva al sensor (`Optics/OpticalMatrix.h`) |
| 3.8 Orientación 3D | Cuaternios para órbita de cámara y orientación de elementos, sin gimbal lock (`Core/OpticMath.h`) |
| 3.9 Generalización | Superficies cuádricas/deformables y aberraciones (`Analysis/Aberrations.h`) |
| 3.10 Window-viewport | Escalado banco (mm) → mancha focal (µm) y zoom sincronizado (`Core/OpticMath.h`, `UI/RayDiagramWidget.h`) |
| 3.11 Verificaciones geométricas | Intersecciones, punto-en-círculo, ángulo crítico, clipping y culling (`Optics/*`) |

---

## 👥 Equipo y metodología

- **2 integrantes** con roles fijos: *Motor C++* (matemática y trazado) y *Visualización/UI* (viewports, UMG, exportación).
- **Metodología: Kanban** con 4 sprints → ver [`KANBAN.md`](KANBAN.md).
- Tablero en GitHub Projects: columnas `Backlog → Por hacer → En curso → En prueba → Hecho`, con límite WIP de 2 tarjetas por persona.
