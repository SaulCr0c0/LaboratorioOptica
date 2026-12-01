# 🏗️ ARQUITECTURA DEL PROYECTO

> **Laboratorio Virtual de Óptica Geométrica** — Godot 4.3 · GDScript · pruebas headless propias
> Este documento explica **cómo está construido** el motor, qué hace cada componente y en qué sprint se implementa cada parte.

---

## 1. Visión general

El sistema es un **motor de trazado de rayos geométrico** (la matemática óptica se implementa a mano con fines educativos, sin usar trazadores de rayos de terceros) integrado a **Godot 4** para la interacción, la visualización **3D** y la UI.

```
                     ┌────────────────────────────────────────────┐
                     │           UI / Godot  (main.gd)            │
                     │  edición de elementos · paneles · botones  │
                     └───────────────┬────────────────────────────┘
                                     │ invoca (no calcula)
┌──────────────┐   haces    ┌───────▼────────┐   segmentos   ┌──────────────────┐
│ ElementoOptico│──────────►│ MotorTrazado   │───────────────►│ Visualización    │
│  (Fuente)     │           │ (matemática)   │                │ · Diagrama 2D    │
└──────────────┘            └───────┬────────┘                │ · Vista 3D       │
                                    │ impactos en plano focal │ · Sensor          │
                            ┌───────▼────────┐                └──────────────────┘
                            │ SensorTensor   │
                            │ Mediciones     │──► Exportación PNG + JSON
                            │ Aberraciones   │
                            └────────────────┘
```

**Principio rector:** toda la matemática vive en GDScript puro (carpetas `scripts/core`, `scripts/optics`, `scripts/analysis`), en precisión `float` (64 bits), **sin dependencias de UI** (totalmente testeable headless). La UI solo orquesta la interacción y dibuja resultados.

---

## 2. Paquetes y responsabilidades

### 2.1 `scripts/core/` — núcleo matemático (sin dependencias)
| Archivo | Responsabilidad |
|---|---|
| `rayo_optico.gd` | Rayo: origen + dirección normalizada, pendiente `m = dy/dx`, altura radial. |
| `cuadrica.gd` | Intersección rayo-esfera y rayo-plano, normales geométricas hacia afuera, orientación de normales contra el rayo. |
| `optica_matematica.gd` | Ley de Snell vectorial, reflexión especular, reflexión total interna (TIR), ángulo crítico, lente delgada (`m' = m − y/f`), `1/f = 1/s + 1/s'`. |
| `window_viewport.gd` | Transformación window-viewport 2D (mm → px) con inversión del eje Y y ajuste de aspecto. |

### 2.2 `scripts/optics/` — modelo óptico y trazado
| Archivo | Responsabilidad |
|---|---|
| `elemento_optico.gd` | Lente delgada (paraxial), lente gruesa (2 superficies esféricas + grosor + índice), espejo, diafragma, sensor y objeto. Fábricas `lente_delgada()`, `lente_gruesa()`, etc. |
| `superficie_optica.gd` | Cara individual de una lente gruesa (cuádrica + índices de ambos lados). |
| `motor_trazado.gd` | Propaga rayos por la cadena de elementos, genera `SegmentoTrazado`, clasifica rayos (`PRINCIPAL`/`MARGINAL`/`ORDINARIO`), localiza el cruce del eje óptico. |
| `segmento_trazado.gd` | Tramo recto entre dos interacciones. |
| `matriz_abcd.gd` | Matriz óptica paraxial ABCD: traslación, lente, interfaz, superficie esférica, producto y distancia imagen. |
| `banco_optico.gd` | Colección ordenada de elementos + escenas predefinidas (lente delgada, microscopio, lente gruesa, espejo) + matriz del sistema. |

### 2.3 `scripts/analysis/` — resultados
| Archivo | Responsabilidad |
|---|---|
| `sensor_tensor.gd` | Sensor virtual con rejilla de irradiancia, diagrama de manchas, centroide, radio RMS, r90. |
| `mapa_aberraciones.gd` | Mapea varias alturas de campo y clasifica aberraciones (esférica, coma, astigmatismo, curvatura de campo). |
| `mediciones_opticas.gd` | Compara el modelo ABCD con el trazado real, aumento lateral y explicación paso a paso. |
| `exportador.gd` | Exportación JSON (escena + mediciones, saneando NAN/INF) y PNG (captura de viewport). |

### 2.4 `scripts/ui/` — visualización (la estrella del proyecto)
| Archivo | Responsabilidad |
|---|---|
| `main.gd` | Orquestador: construye la UI, carga escenas y actualiza todas las vistas. |
| `visualizador_3d.gd` | **Vista 3D**: mesa óptica, monturas, lentes de cristal transparente, espejos metálicos, diafragmas, sensor y haces de rayos emisivos por clase. |
| `camara_orbital.gd` | Cámara 3D orbital: arrastrar = orbitar, rueda = zoom, clic derecho = desplazar. Vistas frontal/lateral/3-4. |
| `diagrama_rayos_2d.gd` | Diagrama de rayos 2D con window-viewport, ejes, leyenda y colores por clase. |
| `plano_focal_2d.gd` | Spot diagram con círculos RMS y r90 sobre rejilla polar. |
| `panel_control.gd` | Selector de escena, deslizadores, mediciones y explicación paso a paso. |

---

## 3. Decisiones de diseño

1. **Sin `class_name` globales.** Cada archivo usa `preload("res://...")` explícito: las dependencias quedan visibles y el proyecto corre headless sin cachés del editor.
2. **Convención de normales.** La normal geométrica apunta **hacia afuera** (lado del índice externo). «Entra» ⇔ `dot(dir, N_geom) < 0`. `refractar`/`reflexionar` exigen la normal **contra** el rayo (`I·N ≤ 0`).
3. **Planos degenerados.** Un plano como cuádrica tiene gradiente nulo en la superficie; siempre se crea con `Cuadrica.crear_plano()` que guarda `normal_explicita`.
4. **Índices por lado de viaje.** En una lente gruesa, los medios de una superficie se eligen por el sentido del rayo (`direccion.x`): viajar hacia +X entra por `indice_izquierda`.
5. **Lente delgada = modo paraxial ideal.** No tiene aberración; sirve de referencia para cuantificar la de la lente real.
6. **Escalas.** 1 unidad Godot = 1 mm del banco; el eje óptico es +X y la luz viaja hacia +X.
7. **Tolerancias de punto flotante.** Los tramos terminan exactamente en el plano del sensor; las comparaciones de cruce usan `±1e-6` para evitar falsos negativos por redondeo.

---

## 4. Flujo de datos

1. El usuario elige una escena o ajusta parámetros (panel de control).
2. `main.gd` reconstruye el `BancoOptico` y pide a `MotorTrazado` los haces clásicos.
3. Los `SegmentoTrazado` se pasan a `visualizador_3d.gd` (mallas emisivas) y a `diagrama_rayos_2d.gd`.
4. `SensorTensor` acumula los impactos en el sensor; `plano_focal_2d.gd` dibuja la mancha.
5. `MedicionesOpticas` compara ABCD vs trazado y genera la explicación.
6. `Exportador` serializa todo a JSON y captura la vista 3D como PNG.

---

## 5. Verificación

- Suite headless propia en `tests/` (sin dependencias externas):
  `godot --headless --path . -s tests/ejecutar_pruebas.gd`
- **12 suites · 235 comprobaciones** que cubren: núcleo matemático, Snell/reflexión/TIR,
  intersecciones, lente delgada y gruesa, matriz ABCD, motor de trazado, window-viewport,
  banco óptico, sensor, aberraciones, exportación y la escena de UI.
- El runner corre la suite en el **primer frame** (no en `_initialize()`), porque durante
  `_initialize()` el árbol de escena aún no está activo y los `_ready()` no se disparan.
