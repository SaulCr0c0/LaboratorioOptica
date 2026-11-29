# 🏗️ ARQUITECTURA DEL PROYECTO

> **Laboratorio Virtual de Óptica Geométrica** — Unreal Engine 5 (Blueprints + C++)
> Este documento explica **cómo está construido** el motor, qué hace cada componente y en qué sprint se implementa cada parte.

---

## 1. Visión general

El sistema es un **motor de trazado de rayos geométrico** (no se usa el ray tracing de render de Unreal: la matemática óptica se implementa a mano con fines educativos) integrado a Unreal Engine para la interacción, la visualización y la UI.

```
                     ┌────────────────────────────────────────────┐
                     │            UI / Blueprints (UMG)           │
                     │  edición de elementos · paneles · botones  │
                     └───────────────┬────────────────────────────┘
                                     │ invoca (no calcula)
┌──────────────┐   haces    ┌───────▼────────┐   segmentos   ┌──────────────────┐
│ FElementoOpt │───────────►│ FTracingEngine │───────────────►│ Visualización    │
│  Fuente      │            │  (C++ puro)    │                │ · Diagrama 2D    │
└──────────────┘            └───────┬────────┘                │ · Vista 3D       │
                                    │ impactos en plano focal │ · Sensor H×W     │
                            ┌───────▼────────┐                └──────────────────┘
                            │ FSensorTensor  │
                            │ FMediciones    │──► Exportación PNG + JSON
                            │ FAberraciones  │
                            └────────────────┘
```

**Principio rector:** toda la matemática pesada vive en C++ (`Source/LaboratorioOptica`), en precisión doble y sin dependencias de UObject en el núcleo (tipos `struct` puros). Los Blueprints/UMG solo orquestan la interacción y dibujan resultados. Esto garantiza rendimiento (miles de rayos por frame) y testabilidad.

---

## 2. Árbol de carpetas y responsabilidades

```
Source/LaboratorioOptica/
├── LaboratorioOptica.Build.cs        Dependencias (Core, UMG, Slate, RenderCore, RHI)
├── Public/
│   ├── LaboratorioOptica.h           Módulo del juego
│   ├── Core/                         NÚCLEO MATEMÁTICO (sin dependencias de juego)
│   │   ├── OpticRay.h                FRayOptico · FHomogPoint
│   │   ├── OpticMath.h               namespace OpticaMath (reflexión, Snell, cuaternios, window-viewport)
│   │   └── Quadric.h                 FQuadrica (matriz simétrica 4×4)
│   ├── Optics/                       MODELADO ÓPTICO
│   │   ├── OpticSurface.h            FSuperficieOptica (esfera | plano | cuádrica)
│   │   ├── OpticalElements.h         FElementoOptico (lente | espejo | diafragma | fuente)
│   │   ├── TracingEngine.h           FTracingEngine (motor de trazado)
│   │   └── OpticalMatrix.h           FMatrizABCD (análisis paraxial)
│   ├── Analysis/                     RESULTADOS
│   │   ├── SensorTensor.h            FSensorTensor (tensor H×W de radiancia)
│   │   ├── Measurements.h            FMedicionesOpticas
│   │   └── Aberrations.h             FMapaAberraciones + dispersión de Cauchy
│   └── UI/
│       └── RayDiagramWidget.h        FDiagramaRayos2D (lógica de dibujo)
└── Private/                          Implementaciones .cpp (una por cabecera)
    └── LaboratorioOptica.cpp
```

Cada cabecera documenta internamente: **HU**, **sprint**, **tareas** del Kanban y los **temas del temario** ([3.x]) que cubre.

---

## 3. Núcleo matemático

### 3.1 Rayos y coordenadas homogéneas — `Core/OpticRay.h`
- **`FHomogPoint`**: punto `(X, Y, Z, W)`. `W = 1` → punto finito; `W = 0` → **punto en el infinito**, la representación de un haz de rayos paralelos (tema 3.5).
- **`FRayOptico`**: par (origen, dirección unitaria) + intensidad + longitud de onda λ (nm) + contador de rebotes + bandera `bVivo`. Recorrido paramétrico: `P(t) = O + t·D`, `t > 0`.

### 3.2 Cuádricas — `Core/Quadric.h`
Toda superficie (esfera, plano, cuádrica general) se representa por su matriz simétrica `Q` 4×4: `PᵀQP = 0`.

**Intersección rayo–cuádrica** (ecuación de 2.º grado, tema 3.11):
```
P(t) = O + t·D  →  a·t² + b·t + c = 0
a = DᵀQD   b = 2·OᵀQD   c = OᵀQO
raíces: t = (−b ± √(b² − 4ac)) / 2a   → se toma la menor raíz positiva
```
- Casos: **esfera** (centro `C`, radio `r`), **plano** (punto + normal), **cuádrica general** (asféricas, deformables — tema 3.9).
- **Normal** en un punto: gradiente `∇(PᵀQP) = 2·QP`.
- **Transformación** por matriz homogénea `M`: `Q' = M⁻ᵀ·Q·M⁻¹` (traslación ∘ rotación → temas 3.4, 3.6).

### 3.3 Reflexión y refracción — `Core/OpticMath.h`
- **Reflexión especular**: `R = I − 2(I·N)N`.
- **Ley de Snell vectorial** con `η = n₁/n₂`:
  `T = η(I − N(I·N)) − N·√(1 − η²(1 − (I·N)²))`
  Si el radicando es negativo → **reflexión interna total (RIT)**.
- **Ángulo crítico**: `θc = asin(n₂/n₁)` (existe solo si `n₁ > n₂`).
- **Estabilidad:** umbral `ε = 1e-6` rad para incidencias casi tangenciales; al superarse el ángulo crítico se hace fallback a RIT (mitigación de riesgo de la propuesta).

### 3.4 Orientación 3D — `Core/OpticMath.h`
- **Cuaternios** (`FQuat4d`) para orientar elementos ópticos y orbitar la cámara: sin **gimbal lock** (tema 3.8).
- `InterpolarOrientaciones` (slerp) para animar la orientación de elementos.

### 3.5 Window-viewport — `Core/OpticMath.h`
- `FWindowViewport` mapea el mundo (banco óptico en mm) a píxeles del viewport:
  `pixel = (mundo − min) / (max − min) × (pmax − pmin) + pmin`
- Permite el escalado del banco completo (mm) a la mancha focal (µm) y el **zoom sincronizado** entre viewports (tema 3.10).

### 3.6 Matrices ABCD — `Optics/OpticalMatrix.h`
Matriz de transferencia de rayos 2×2 para el análisis paraxial (temas 3.1, 3.2, 3.7):
```
[y']   [A B] [y]
[θ'] = [C D] [θ]
```
Bloques: traslación `[1 d; 0 1]` · lente delgada `[1 0; −1/f 1]` · refracción plana `[1 0; 0 n₁/n₂]` · espejo `[1 0; −2/R 1]`.
Mediciones derivadas: `s'` (distancia de imagen), `m = −s'/s` (aumento lateral), `f = −1/C` (focal efectiva), real/virtual según signo de `s'`.

---

## 4. Motor de trazado — `Optics/TracingEngine.h`

Flujo por cada rayo emitido por la fuente:

1. **Intersección**: se evalúa `Intersectar()` contra cada superficie del sistema; se toma el impacto válido más cercano (`t > ε`).
2. **Encuentro óptico**:
   - *Espejo* → reflexión especular.
   - *Superficie refractante* → ley de Snell vectorial con `(n₁, n₂)` de los medios; si `θ > θc` o el radicando es negativo → RIT (se refleja internamente).
3. **Recortes**: diafragmas (`PuntoEnApertura`, punto-en-círculo) y **culling temprano** (`EsContribuyente`): los rayos que ya no pueden llegar al sensor se descartan (`bVivo = false`).
4. **Acumulación**: al intersectar el plano focal, el rayo deposita intensidad en `FSensorTensor` por proyección perspectiva.
5. **Visualización**: cada tramo vivo del rayo se guarda en `Segmentos` para el diagrama 2D y la vista 3D.

**Control de costo** (`FConfigTrazado`): máximo de rebotes, máximo de rayos por haz, epsilones. El trazado se ejecuta por lotes en C++.

---

## 5. Análisis y resultados — `Analysis/`

| Componente | Qué produce | Fórmula clave |
|---|---|---|
| `FSensorTensor` | Imagen formada (tensor H×W de radiancia) | acumulación algebraica por proyección perspectiva |
| `FMedicionesOpticas` | Imagen real/virtual, aumento lateral, focal efectiva | verificación cruzada: matrices ABCD **vs.** rayos trazados |
| `FMapaAberraciones` | Esférica, cromática, coma + spot diagram | dispersión de Cauchy `n(λ) = A + B/λ²` para λ = {450, 550, 650} nm |

La **diferencia** entre las mediciones paraxiales (ideales) y las medidas sobre el trazado real cuantifica la aberración global del sistema.

---

## 6. Visualización — `UI/` y multi-viewport

| Viewport | Contenido | Implementación |
|---|---|---|
| **Diagrama de rayos 2D** | Eje óptico, rayos marginales y principales | Widget C++ (UMG) que pinta líneas (`FSlateDrawElement::MakeLines`) usando `FWindowViewport` |
| **Vista 3D del banco** | Elementos ópticos + haces en el espacio | Viewport principal de Unreal; órbita de cámara con `FQuat4d` (sin gimbal lock) |
| **Plano focal / sensor** | Imagen formada + mapa de aberraciones | `UTexture2D` dinámica alimentada por `FSensorTensor` |

Todos sincronizados: un cambio de parámetro recalcula el trazado y refresca los tres (zoom coordinado vía `FWindowViewport`, tema 3.10).

---

## 7. Plan de implementación por sprint

| Sprint | Se implementa (archivos) | Envoltorios de Unreal (UCLASS) |
|---|---|---|
| **S1** | `Core/OpticRay.h`, `Core/OpticMath.h`, `Core/Quadric.h`, `Optics/OpticSurface.h`, `Optics/TracingEngine.h` (+ .cpp) | Ninguno aún; escena de prueba con `DrawDebugLine`/mallas de líneas |
| **S2** | `Optics/OpticalElements.h`, `UI/RayDiagramWidget.h` | `ALensActor`, `AMirrorActor`, `AApertureActor`, `ALightSourceActor`, `URayDiagramWidget`, `WBP_MainLab` (UMG) |
| **S3** | `Optics/OpticalMatrix.h`, `Analysis/Measurements.h` | `UOrbitCameraComponent` (cuaterniones), GameMode con presets |
| **S4** | `Analysis/SensorTensor.h`, `Analysis/Aberrations.h` | `USensorViewWidget`, exportación (`UKismetRenderingLibrary`, `FJsonObject`) |

---

## 8. Decisiones técnicas

| Decisión | Motivo |
|---|---|
| Núcleo en C++ puro (structs, sin UObject) | Rendimiento (miles de rayos/frame) y matemática testeable independiente del editor |
| Precisión doble (`double`, `FVector3d`, `FQuadrica`) | Evitar pérdida de precisión en distancias focales y plano focal (riesgo de la propuesta) |
| Cuádricas 4×4 como representación unificada | Una sola ecuación de intersección cubre esferas, planos y superficies deformables (tema 3.9) |
| Matrices ABCD + verificación por trazado | Doble vía de cálculo: teórica (paraxial) y numérica (real) — exponen la diferencia como aberración |
| Blueprints solo para interacción | Toda la lógica matemática queda en C++; los Blueprints no iteran rayos |
| Modos conmutables "paraxial ideal"/"real" | Mitiga la brecha entre modelo ideal y óptica real |
| Umbral ε + fallback a RIT | Estabilidad numérica en incidencias casi tangenciales |

## 9. Convenciones

- **Unidades:** milímetros (mm) en el banco óptico; 1 Unreal Unit = 1 mm. Longitud de onda en nm; ángulos en radianes.
- **Ejes:** el eje óptico del banco es **+X**; la luz viaja en el sentido positivo. El plano del diagrama 2D es el plano XZ.
- **Índices de refracción:** adimensionales (aire ≈ 1.0, vidrio crown ≈ 1.5).
- **Nombres:** tipos `F` + sustantivo inglés (`FRayOptico` es la excepción deliberada por legibilidad del equipo); métodos y variables en español; constantes en `PascalCase`/`UPPER`.
- **Commits:** `S#-T#.X: descripción corta en español`.
