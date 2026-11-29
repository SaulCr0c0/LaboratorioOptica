# 🔬 Laboratorio Virtual de Óptica Geométrica — Ray Tracing Educativo

> **Propuesta 5 · Proyecto de Graficación (Último Parcial)**
> Aplicación interactiva construida en **Java + JavaFX** donde el usuario diseña sistemas ópticos (lentes, espejos, diafragmas y fuentes de luz) sobre un **banco óptico virtual** y el sistema traza haces de rayos luminosos en tiempo real, forma la imagen sobre un **sensor virtual** y explica cada paso mediante su fundamento geométrico y matricial.

El documento original del proyecto es [`propuesta5.html`](propuesta5.html).

---

## 📌 Estado actual

| Fase | Estado |
|---|---|
| Definición de arquitectura y documentación | ✅ Completada |
| Esqueleto Java + JavaFX (compila y pasa pruebas) | ✅ Completado |
| Sprint 1 — Núcleo matemático y motor de trazado | ✅ **Completado** (41 pruebas JUnit) |
| Sprint 2 — Banco óptico interactivo + diagrama 2D | ✅ **Completado** (54 pruebas JUnit) |
| Sprint 3 — Microscopio compuesto + mediciones + vista 3D | ✅ **Completado** (91 pruebas JUnit) |
| Sprint 4 — Sensor, aberraciones, exportación y pulido | ✅ **Completado** (111 pruebas JUnit) |

> 📜 **Historial:** el proyecto se inició con Unreal Engine 5, pero se cambió a **Java + JavaFX** porque el motor provocaba inestabilidad en el equipo y el docente pidió no repetir tecnologías usadas por otros grupos (JS/React · Python/NumPy · C#/Unity · C++/OpenCV). El tablero Kanban, las HUs, las tareas y los sprints **no cambiaron**: solo el stack del código.

El avance detallado se gestiona en **[`KANBAN.md`](KANBAN.md)**.

---

## 🗂️ Dónde está todo (mapa del repositorio)

```
LaboratorioOptica/
├── README.md                    ← Estás aquí: mapa general del proyecto
├── KANBAN.md                    ← Metodología: sprints, HUs y tareas (para GitHub Projects)
├── propuesta5.html              ← Propuesta original del proyecto (documento de referencia)
│
├── Docs/
│   └── ARQUITECTURA.md          ← Arquitectura técnica: clases, flujos y decisiones
│
├── pom.xml                      ← Definición del proyecto Maven (JavaFX + JUnit)
│
├── src/
│   ├── main/
│   │   ├── java/edu/graficacion/optica/
│   │   │   ├── App.java         ← Aplicación principal (layout multi-viewport en español)
│   │   │   ├── core/            ← NÚCLEO MATEMÁTICO
│   │   │   │   ├── PuntoHomogeneo.java   ← Coordenadas homogéneas [3.5]
│   │   │   │   ├── RayoOptico.java       ← Rayo = (origen, dirección) [3.3]
│   │   │   │   ├── Cuadrica.java         ← Cuádricas y matrices 4×4 [3.5, 3.11]
│   │   │   │   ├── Cuaternio.java        ← Orientación 3D sin gimbal lock [3.8]
│   │   │   │   ├── Matriz4x4.java        ← Transformaciones afines [3.4, 3.6]
│   │   │   │   ├── OpticaMatematica.java ← Snell vectorial, reflexión, RIT [3.3]
│   │   │   │   └── WindowViewport.java   ← Escalado mundo→píxeles [3.10]
│   │   │   ├── optics/          ← MODELADO ÓPTICO
│   │   │   │   ├── SuperficieOptica.java ← Esfera/plano/cuádrica + intersecciones
│   │   │   │   ├── ElementoOptico.java   ← Lente, espejo, diafragma, fuente
│   │   │   │   ├── MotorTrazado.java     ← Motor de trazado (Snell, RIT, recortes)
│   │   │   │   └── MatrizABCD.java       ← Matrices paraxiales y mediciones [3.1, 3.7]
│   │   │   ├── analysis/        ← RESULTADOS
│   │   │   │   ├── SensorTensor.java     ← Sensor H×W (tensor de radiancia) [3.1]
│   │   │   │   ├── MedicionesOpticas.java← Imagen real/virtual, aumento, focal
│   │   │   │   └── MapaAberraciones.java ← Esférica, cromática, coma [3.9]
│   │   │   └── ui/              ← VISUALIZACIÓN
│   │   │       ├── DiagramaRayos2D.java  ← Diagrama 2D con window-viewport [3.10]
│   │   │       ├── VistaBanco3D.java     ← Órbita de cámara con cuaternios [3.8]
│   │   │       └── PanelSensor.java      ← Vista del sensor y falso color
│   │   └── resources/edu/graficacion/optica/
│   │       └── estilos.css      ← Estilos de la interfaz
│   └── test/java/edu/graficacion/optica/
│       └── NucleoMatematicoTest.java  ← Pruebas (JUnit 5)
│
├── scripts/
│   ├── instalar-deps.sh         ← Instala JDK y Maven (Fedora)
│   └── armar-tablero.py         ← Arma el tablero Kanban en GitHub (etiquetas + issues)
│
└── exportaciones/               ← PNG + JSON generados por la app (no se versionan)
```

**Los números entre corchetes `[3.x]`** referencian los temas del temario del curso (ver trazabilidad más abajo). Cada clase documenta internamente su **HU**, **sprint** y **tareas** del Kanban.

---

## 🧭 Cómo navegar el proyecto

| Si quieres saber… | Mira… |
|---|---|
| Qué se va a hacer y en qué orden | [`KANBAN.md`](KANBAN.md) → planning de sprints |
| Qué es cada HU y sus criterios de aceptación | [`KANBAN.md`](KANBAN.md) → historias de usuario |
| Cómo se organiza el código y por qué | [`Docs/ARQUITECTURA.md`](Docs/ARQUITECTURA.md) |
| Qué hace una clase específica | Su archivo en `src/main/java/edu/graficacion/optica/` |
| El enunciado original del proyecto | [`propuesta5.html`](propuesta5.html) |
| Cómo se arma el tablero en GitHub | [`KANBAN.md`](KANBAN.md) → sección "Tablero en GitHub Projects" |

---

## 🛠️ Requisitos

- **JDK 21 o superior** (este equipo usa OpenJDK 25)
- **Maven 3.8+** (JavaFX y JUnit se descargan automáticamente vía `pom.xml`)
- Cualquier sistema con escritorio (Linux, Windows, macOS)

> 💡 En Fedora: `sudo ./scripts/instalar-deps.sh` instala JDK y Maven.

## ▶️ Cómo ejecutar

```bash
git clone git@github.com:SaulCr0c0/LaboratorioOptica.git
cd LaboratorioOptica

mvn compile       # compilar
mvn test          # probar el núcleo matemático
mvn javafx:run    # ¡ejecutar el laboratorio!
```

---

## 📐 Resumen de la arquitectura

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
Visualización multi-viewport (JavaFX)                   [3.8, 3.10]
      ├─ Diagrama de rayos 2D (Canvas + window-viewport)
      ├─ Vista 3D del banco (órbita de cámara con cuaternios)
      └─ Plano focal / sensor (imagen + mapa de aberraciones)
      ▼
Exportación PNG + JSON (mediciones ópticas)
```

El detalle completo —clases, fórmulas, decisiones técnicas y plan por sprint— está en [`Docs/ARQUITECTURA.md`](Docs/ARQUITECTURA.md).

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
| 3.1 Álgebra lineal e imágenes | Sensor H×W como tensor de radiancia; acumulación algebraica (`analysis/SensorTensor.java`) |
| 3.2 Sistemas de coordenadas | Cadena objeto → elemento óptico → banco → cámara → píxeles (`core/RayoOptico.java`, `analysis/MedicionesOpticas.java`) |
| 3.3 Vectores | Rayo como par (origen, dirección); normales; Snell y reflexión con producto punto y cruz (`core/OpticaMatematica.java`) |
| 3.4 Transformaciones lineales | Rotación/escalado de lentes para sistemas desalineados (`core/Matriz4x4.java`) |
| 3.5 Coordenadas homogéneas | Puntos en el infinito (haces paralelos) y cuádricas 4×4 (`core/PuntoHomogeneo.java`, `core/Cuadrica.java`) |
| 3.6 Transformaciones afines | Posicionamiento de elementos sobre el banco (`core/Matriz4x4.java`, `optics/ElementoOptico.java`) |
| 3.7 Proyecciones | Ecuación de la lente delgada, proyección perspectiva al sensor (`optics/MatrizABCD.java`) |
| 3.8 Orientación 3D | Cuaternios para órbita de cámara y orientación de elementos (`core/Cuaternio.java`, `ui/VistaBanco3D.java`) |
| 3.9 Generalización | Superficies cuádricas/deformables y aberraciones (`analysis/MapaAberraciones.java`) |
| 3.10 Window-viewport | Escalado banco (mm) → mancha focal (µm) y zoom sincronizado (`core/WindowViewport.java`, `ui/DiagramaRayos2D.java`) |
| 3.11 Verificaciones geométricas | Intersecciones, punto-en-círculo, ángulo crítico, clipping y culling (`optics/*`) |

---

## 👥 Equipo y metodología

- **2 integrantes** con roles fijos: *Motor (Java)* (matemática y trazado) y *Visualización/UI* (viewports, JavaFX, exportación).
- **Metodología: Kanban** con 4 sprints → ver [`KANBAN.md`](KANBAN.md).
- Tablero en GitHub Projects: columnas `Backlog → Por hacer → En curso → En prueba → Hecho`, WIP ≤ 2 tarjetas por persona.
