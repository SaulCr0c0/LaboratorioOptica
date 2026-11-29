# 🏗️ ARQUITECTURA DEL PROYECTO

> **Laboratorio Virtual de Óptica Geométrica** — Java 21+ · JavaFX · Maven · JUnit 5
> Este documento explica **cómo está construido** el motor, qué hace cada componente y en qué sprint se implementa cada parte.

---

## 1. Visión general

El sistema es un **motor de trazado de rayos geométrico** (la matemática óptica se implementa a mano con fines educativos, sin usar trazadores de rayos de terceros) integrado a **JavaFX** para la interacción, la visualización y la UI.

```
                     ┌────────────────────────────────────────────┐
                     │           UI / JavaFX  (App.java)          │
                     │  edición de elementos · paneles · botones  │
                     └───────────────┬────────────────────────────┘
                                     │ invoca (no calcula)
┌──────────────┐   haces    ┌───────▼────────┐   segmentos   ┌──────────────────┐
│ ElementoOptico│──────────►│ MotorTrazado   │───────────────►│ Visualización    │
│  (Fuente)     │           │ (matemática)   │                │ · Diagrama 2D    │
└──────────────┘            └───────┬────────┘                │ · Vista 3D       │
                                    │ impactos en plano focal │ · Sensor H×W     │
                            ┌───────▼────────┐                └──────────────────┘
                            │ SensorTensor   │
                            │ Mediciones     │──► Exportación PNG + JSON
                            │ Aberraciones   │
                            └────────────────┘
```

**Principio rector:** toda la matemática vive en Java puro (paquetes `core`, `optics`, `analysis`), en precisión `double`, **sin dependencias de JavaFX** (totalmente testeable con JUnit). La UI solo orquesta la interacción y dibuja resultados. El trazado pesado corre en **hilos aparte** (`ExecutorService`) para no congelar la interfaz.

---

## 2. Paquetes y responsabilidades

```
edu.graficacion.optica
├── App.java                     Aplicación JavaFX: layout multi-viewport en español
├── core/                        NÚCLEO MATEMÁTICO (sin dependencias de UI)
│   ├── PuntoHomogeneo.java      Punto (x, y, z, w) · w=0 → punto en el infinito
│   ├── RayoOptico.java          Rayo = (origen, dirección) + λ, intensidad, rebotes
│   ├── Cuadrica.java            Matriz simétrica 4×4 · intersección ec. 2.º grado
│   ├── Cuaternio.java           Orientación 3D · rotaciones · slerp
│   ├── Matriz4x4.java           Transformaciones homogéneas (traslación ∘ rotación)
│   ├── OpticaMatematica.java    Reflexión · Snell vectorial · ángulo crítico · ε
│   └── WindowViewport.java      Escalado mundo(mm) ↔ píxeles · zoom
├── optics/                      MODELADO ÓPTICO
│   ├── SuperficieOptica.java    Esfera | plano | cuádrica + intersección y normal
│   ├── ElementoOptico.java      Lente | espejo | diafragma | fuente
│   ├── MotorTrazado.java        Trazado: Snell, reflexión, RIT, recortes, culling
│   └── MatrizABCD.java          Matrices paraxiales y mediciones derivadas
├── analysis/                    RESULTADOS
│   ├── SensorTensor.java        Tensor H×W de radiancia (double[][])
│   ├── MedicionesOpticas.java   Imagen real/virtual, aumento, focal efectiva
│   └── MapaAberraciones.java    Esférica, cromática (Cauchy), coma
└── ui/                          VISUALIZACIÓN (lógica dibujable, testeable)
    ├── DiagramaRayos2D.java     Segmentos 2D del diagrama (window-viewport)
    ├── VistaBanco3D.java        Órbita de cámara con cuaternios
    └── PanelSensor.java         Imagen del sensor + falso color
```

Cada clase documenta internamente: **HU**, **sprint**, **tareas** del Kanban y los **temas del temario** ([3.x]) que cubre.

---

## 3. Núcleo matemático

### 3.1 Rayos y coordenadas homogéneas — `core/PuntoHomogeneo.java`, `core/RayoOptico.java`
- **`PuntoHomogeneo`**: punto `(x, y, z, w)`. `w = 1` → punto finito; `w = 0` → **punto en el infinito**, la representación de un haz de rayos paralelos (tema 3.5).
- **`RayoOptico`**: par (origen, dirección unitaria) + intensidad + λ (nm) + rebotes + flag `vivo`. Recorrido: `P(t) = O + t·D`, `t > 0`.

### 3.2 Cuádricas — `core/Cuadrica.java`
Toda superficie (esfera, plano, cuádrica general) se representa por su matriz simétrica `Q` 4×4: `PᵀQP = 0`.

**Intersección rayo–cuádrica** (ecuación de 2.º grado, tema 3.11):
```
P(t) = O + t·D  →  a·t² + b·t + c = 0
a = DᵀQD   b = 2·OᵀQD   c = OᵀQO
raíces: t = (−b ± √(b² − 4ac)) / 2a   → se toma la menor raíz positiva
```
- **Normal** en un punto: gradiente `∇(PᵀQP) = 2·QP`.
- **Transformación** por matriz homogénea `M`: `Q' = M⁻ᵀ·Q·M⁻¹` (temas 3.4, 3.6).

### 3.3 Reflexión y refracción — `core/OpticaMatematica.java`
- **Reflexión especular**: `R = I − 2(I·N)N`.
- **Ley de Snell vectorial** con `η = n₁/n₂`:
  `T = η(I − N(I·N)) − N·√(1 − η²(1 − (I·N)²))`
  Si el radicando es negativo → **reflexión interna total (RIT)**.
- **Ángulo crítico**: `θc = asin(n₂/n₁)` (existe solo si `n₁ > n₂`).
- **Estabilidad:** umbral `ε = 1e-6` rad para incidencias casi tangenciales; al superarse el ángulo crítico se hace fallback a RIT (mitigación de riesgo de la propuesta).

### 3.4 Orientación 3D — `core/Cuaternio.java`
- **Cuaternios** para orientar elementos ópticos y orbitar la cámara: sin **gimbal lock** (tema 3.8).
- `slerp` interpola orientaciones para animar la configuración de elementos.

### 3.5 Window-viewport — `core/WindowViewport.java`
- Mapea el mundo (banco óptico en mm) a píxeles: `pixel = (mundo − min)/(max − min) × (pmax − pmin) + pmin`.
- Permite el escalado del banco completo (mm) a la mancha focal (µm) y el **zoom sincronizado** entre viewports (tema 3.10).

### 3.6 Matrices ABCD — `optics/MatrizABCD.java`
Matriz de transferencia de rayos 2×2 para el análisis paraxial (temas 3.1, 3.2, 3.7):
```
[y']   [A B] [y]
[θ'] = [C D] [θ]
```
Bloques: traslación `[1 d; 0 1]` · lente delgada `[1 0; −1/f 1]` · refracción plana `[1 0; 0 n₁/n₂]` · espejo `[1 0; −2/R 1]`.
Mediciones: `s'` (distancia de imagen), `m = −s'/s` (aumento lateral), `f = −1/C` (focal efectiva), real/virtual según signo de `s'`.

---

## 4. Motor de trazado — `optics/MotorTrazado.java`

Flujo por cada rayo emitido por la fuente:

1. **Intersección**: `SuperficieOptica.intersectar()` contra cada superficie; se toma el impacto más cercano (`t > ε`).
2. **Encuentro óptico**: espejo → reflexión especular · superficie refractante → Snell vectorial con `(n₁, n₂)`; si `θ > θc` o el radicando es negativo → RIT.
3. **Recortes**: diafragmas (`puntoEnApertura`, punto-en-círculo) y **culling temprano** (`esContribuyente`): los rayos que ya no pueden llegar al sensor se descartan (`vivo = false`).
4. **Acumulación**: al intersectar el plano focal, el rayo deposita intensidad en `SensorTensor` por proyección perspectiva.
5. **Visualización**: cada tramo vivo se guarda para el diagrama 2D y la vista 3D.

**Control de costo** (`ConfigTrazado`): máximo de rebotes, máximo de rayos por haz, epsilones. El trazado se ejecuta por lotes en un `ExecutorService` (uno por núcleo disponible).

---

## 5. Análisis y resultados — `analysis/`

| Componente | Qué produce | Fórmula clave |
|---|---|---|
| `SensorTensor` | Imagen formada (tensor H×W de radiancia) | acumulación algebraica por proyección perspectiva |
| `MedicionesOpticas` | Imagen real/virtual, aumento lateral, focal efectiva | verificación cruzada: matrices ABCD **vs.** rayos trazados |
| `MapaAberraciones` | Esférica, cromática, coma + spot diagram | dispersión de Cauchy `n(λ) = A + B/λ²` para λ = {450, 550, 650} nm |

La **diferencia** entre las mediciones paraxiales (ideales) y las medidas sobre el trazado real cuantifica la aberración global del sistema.

---

## 6. Visualización — `ui/` y multi-viewport

| Viewport | Contenido | Implementación JavaFX |
|---|---|---|
| **Diagrama de rayos 2D** | Eje óptico, rayos marginales y principales | `Canvas` + `GraphicsContext.strokeLine(...)` con `WindowViewport` |
| **Vista 3D del banco** | Elementos ópticos + haces en el espacio | `SubScene` + `PerspectiveCamera` + mallas (`Box`, `Sphere`); órbita con `Cuaternio` |
| **Plano focal / sensor** | Imagen formada + mapa de aberraciones | `ImageView` + `WritableImage` alimentada por `SensorTensor` |

Todos sincronizados: un cambio de parámetro recalcula el trazado (en hilo aparte) y refresca los tres (zoom coordinado vía `WindowViewport`, tema 3.10).

---

## 7. Plan de implementación por sprint

| Sprint | Se implementa (clases) | Vista asociada |
|---|---|---|
| **S1** | `PuntoHomogeneo`, `RayoOptico`, `Cuadrica`, `OpticaMatematica`, `SuperficieOptica`, `MotorTrazado` (+ pruebas JUnit) | Escena de prueba con haces dibujados |
| **S2** | `ElementoOptico`, `WindowViewport`, `DiagramaRayos2D` | Panel de elementos + Canvas del diagrama 2D |
| **S3** | `MatrizABCD`, `MedicionesOpticas`, `Cuaternio`, `VistaBanco3D` | Multi-viewport completo + preset microscopio |
| **S4** | `SensorTensor`, `MapaAberraciones`, `PanelSensor` | Sensor con aberraciones + exportación PNG+JSON |

---

## 8. Decisiones técnicas

| Decisión | Motivo |
|---|---|
| **Java + JavaFX** | Tecnología no usada por ningún grupo; ligera (a diferencia de Unreal Engine, que provocaba kernel panics) y con UI, 2D y 3D integrados |
| Matemática en Java puro (`core` sin JavaFX) | Rendimiento, pruebas con JUnit y separación clara de capas |
| Precisión `double` en todo el motor | Evitar pérdida de precisión en distancias focales y plano focal (riesgo de la propuesta) |
| Cuádricas 4×4 como representación unificada | Una sola ecuación de intersección cubre esferas, planos y superficies deformables (tema 3.9) |
| Matrices ABCD + verificación por trazado | Doble vía de cálculo: teórica (paraxial) y numérica (real) — la diferencia expone las aberraciones |
| Trazado en `ExecutorService` (hilos) | Miles de rayos sin congelar la UI |
| Modos conmutables "paraxial ideal"/"real" | Mitiga la brecha entre modelo ideal y óptica real |
| Umbral ε + fallback a RIT | Estabilidad numérica en incidencias casi tangenciales |

## 9. Convenciones

- **Unidades:** milímetros (mm) en el banco óptico; longitud de onda en nm; ángulos en radianes.
- **Ejes:** el eje óptico del banco es **+X**; la luz viaja en el sentido positivo. El plano del diagrama 2D es el plano XZ.
- **Índices de refracción:** adimensionales (aire ≈ 1.0, vidrio crown ≈ 1.5).
- **Nombres:** paquetes y clases en inglés técnico (`MotorTrazado`, `SensorTensor`); métodos, variables y textos de UI en español; constantes en `MAYUSCULAS`.
- **Commits:** `S#-T#.X: descripción corta en español`.
- **Pruebas:** cada funcionalidad del núcleo matemático se valida con JUnit (`mvn test`) antes de marcar la tarjeta como terminada.
