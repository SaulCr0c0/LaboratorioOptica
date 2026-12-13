# 📋 KANBAN.md — Metodología del proyecto

> **Proyecto:** Laboratorio Virtual de Óptica Geométrica (Propuesta 5 · Graficación)
> **Metodología:** Kanban con cadencia de sprints (estilo Scrumban) · **Duración total: 5 días · 4 sprints**
> **Equipo:** 2 integrantes — roles fijos **Motor (GDScript)** y **Visualización/UI**
> **Tablero:** GitHub Projects → `git@github.com:SaulCr0c0/LaboratorioOptica.git`

---

## 1. Principios Kanban que aplicamos

1. **Visualizar el flujo de trabajo:** todo el trabajo vive en el tablero; nada se hace fuera de una tarjeta.
2. **Limitar el trabajo en curso (WIP):** máximo **2 tarjetas "En curso" por persona** (4 en total). Si una tarjeta está bloqueada, se ayuda a esa antes de abrir otra.
3. **Gestionar el flujo:** cada tarjeta se mueve a "En prueba" solo cuando está lista para validación; el cuello de botella se resuelve entre los dos.
4. **Políticas explícitas:** la Definición de Terminado (sección 4) es la misma para todas las tarjetas.
5. **Mejora continua:** al cierre de cada sprint se registra qué funcionó y qué ajustar (sección 9).

---

## 2. Tablero: columnas y reglas

| Columna | Qué entra | Regla |
|---|---|---|
| **Backlog** | Todas las tareas de los 4 sprints (ya cargadas) | Solo se reordena en la planificación de sprint |
| **Por hacer (sprint actual)** | Tareas comprometidas del sprint en curso | Máximo el alcance del sprint; nada nuevo sin quitar algo |
| **En curso** | Tareas que alguien está ejecutando **ahora** | WIP ≤ 2 por persona · tarjeta asignada con avatar |
| **En prueba** | Tarea terminada, esperando validación del compañero | Quien no la escribió la valida (revisión cruzada) |
| **Hecho** | Tarea validada que cumple la DoD | Solo se mueve con evidencia adjunta (captura o video) |

**Etiquetas de las tarjetas:**
- Por sprint: `S1` `S2` `S3` `S4`
- Por historia de usuario: `HU-1` … `HU-7`
- Por rol: `Motor` `UI` `Ambos`
- Por prioridad: `Must` `Should` `Could`

---

## 3. Cadencia: 4 sprints en 5 días

| Sprint | Duración | Objetivo (goal) | Demo de cierre |
|---|---|---|---|
| **S1** | Día 1 | Los rayos se refractan y reflejan correctamente sobre superficies ópticas | Video: haz paralelo sobre esfera y plano (refracción, reflexión y RIT) |
| **S2** | Días 2–3 | Banco óptico interactivo con diagrama de rayos 2D en tiempo real | Video: colocar lente + diafragma y ver el diagrama recalcularse |
| **S3** | Días 3–4 | Microscopio compuesto de 3 lentes con mediciones y vista 3D | Video: microscopio completo, aumento verificado y órbita de cámara |
| **S4** | Día 5 | Imagen en el sensor con aberraciones + exportación + explicación | Video: sensor con mapa de aberraciones, exportar PNG+JSON |

**Ceremonias mínimas:**
- **Sync diaria (10 min):** ¿qué hice? ¿qué haré? ¿hay bloqueos?
- **Cierre de sprint:** mover tarjetas, grabar la demo (2–3 min), registrar decisiones (sección 9).
- **Planificación relámpago (15 min)** al inicio de cada sprint: confirmar alcance y reparto.

---

## 4. Definición de Terminado (DoD)

Una tarjeta está **Hecha** cuando:

- [ ] Compila sin errores ni advertencias nuevas
- [ ] Está probada en la aplicación (caso de prueba descrito en la tarjeta)
- [ ] Tiene evidencia adjunta: captura de pantalla o video corto
- [ ] El código está en la rama `main` (commit referenciado en la tarjeta)
- [ ] La validación cruzada fue hecha por el otro integrante (columna "En prueba")
- [ ] La documentación afectada (README/ARQUITECTURA) quedó actualizada si aplica

---

## 5. Historias de Usuario, tareas y estimaciones

### HU-1 · Motor de óptica geométrica *(Sprint 1)*
> **Como** estudiante, **quiero** que los rayos se refracten y reflejen sobre superficies ópticas, **para** verificar la ley de Snell, la reflexión especular y la reflexión interna total.

**Criterios de aceptación:**
1. Un haz paralelo incide sobre una esfera y un plano: los rayos refractados y reflejados coinciden con los valores analíticos conocidos.
2. Superado el ángulo crítico (n₁ > n₂), el rayo sufre reflexión interna total.
3. Incidencias casi tangenciales (≈90°) no producen NaN ni inestabilidad (umbral ε + fallback).

| ID | Tarea | Responsable | Horas | Prioridad |
|---|---|---|---|---|
| T1.1 | Repo Git + proyecto Godot 4 (GDScript) + tablero GitHub Projects | Ambos | 1h | Must |
| T1.2 | Tipos base: `RayoOptico`, `PuntoHomogeneo`, `Cuadrica` (matriz 4×4) | Motor | 2h | Must |
| T1.3 | Intersecciones rayo-esfera / rayo-plano / rayo-cuádrica (ec. 2.º grado) + pruebas | Motor | 3h | Must |
| T1.4 | Reflexión especular + ley de Snell vectorial + ángulo crítico/RIT + umbral ε | Motor | 3h | Must |
| T1.5 | Visualización de haces en 3D con escena de prueba | UI | 2h | Must |
| T1.6 | Orientación de superficies con cuaterniones (`Cuaternio`) | Motor | 1.5h | Should |

---

### HU-2 · Banco óptico interactivo *(Sprint 2)*
> **Como** usuario, **quiero** colocar y configurar lentes, espejos, diafragmas y fuentes sobre el banco virtual, **para** diseñar mi propio sistema óptico.

**Criterios de aceptación:**
1. Se pueden colocar, mover y editar los 4 tipos de elemento (lente, espejo, diafragma, fuente) con gizmos.
2. La UI en español permite editar parámetros (radio, distancia focal, apertura, índice n, λ) y el sistema responde en tiempo real.
3. Un rayo que no atraviesa el orificio de un diafragma se recorta (punto-en-círculo).

| ID | Tarea | Responsable | Horas | Prioridad |
|---|---|---|---|---|
| T2.1 | Elementos 3D: `lente`, `espejo`, `diafragma`, `fuente` con monturas y gizmos | Motor | 4h | Must |
| T2.2 | UI en español: selección, posición y edición de parámetros | UI | 4h | Must |
| T2.3 | Recorte por diafragmas (punto-en-círculo) + clipping y culling de rayos | Motor | 2h | Must |
| T2.4 | Componente del diagrama 2D con window-viewport, rayos marginales y principales | UI | 5h | Must |
| T2.5 | Preset "lente delgada + objeto" | UI | 2h | Must |
| T2.6 | Zoom sincronizado entre viewports (tema 3.10) | UI | 1.5h | Could |

---

### HU-3 · Diagrama de rayos 2D en tiempo real *(Sprint 2)*
> **Como** estudiante, **quiero** ver el diagrama de rayos 2D con rayos marginales y principales actualizándose en tiempo real, **para** entender cómo se forma la imagen.

**Criterios de aceptación:**
1. El diagrama se recalcula en cada cambio del sistema (posición, parámetros).
2. Se distinguen los rayos marginales (borde de la apertura) de los principales (definen el aumento).
3. El escalado window-viewport mantiene la proporción real del banco óptico.

| ID | Tarea | Responsable | Horas | Prioridad |
|---|---|---|---|---|
| T2.4 | Componente del diagrama 2D con window-viewport, rayos marginales y principales | UI | 5h | Must |
| T2.5 | Preset «lente delgada + objeto» | UI | 2h | Must |
| T2.6 | Zoom sincronizado entre viewports (tema 3.10) | UI | 1.5h | Could |

---

### HU-4 · Microscopio compuesto y mediciones *(Sprint 3)*
> **Como** estudiante, **quiero** simular un microscopio compuesto de tres lentes con sus mediciones (imagen real/virtual, aumento lateral, distancia focal efectiva), **para** resolver el reto central de la propuesta.

**Criterios de aceptación:**
1. El preset del microscopio (objetivo + lente intermedia + ocular) forma imagen del objeto.
2. El aumento total coincide con M_objetivo × M_ocular (verificación cruzada paraxial vs. trazado).
3. El sistema indica si la imagen es real o virtual y su distancia.

| ID | Tarea | Responsable | Horas | Prioridad |
|---|---|---|---|---|
| T3.1 | Preset microscopio compuesto de 3 lentes | Ambos | 3h | Must |
| T3.2 | Mediciones: imagen real/virtual, aumento lateral, focal efectiva (matrices ABCD + verificación por trazado) | Motor | 4h | Must |
| T3.3 | Modos "paraxial ideal" vs "real" | Motor | 3h | Must |

---

### HU-5 · Vista 3D y multi-viewport *(Sprint 3)*
> **Como** usuario, **quiero** orbitar la cámara alrededor del banco óptico y ver los viewports sincronizados, **para** inspeccionar el sistema óptico desde cualquier ángulo.

**Criterios de aceptación:**
1. La cámara orbita con cuaterniones, sin gimbal lock en ningún eje.
2. Los tres viewports (diagrama 2D, vista 3D, plano focal) se actualizan de forma sincronizada.

| ID | Tarea | Responsable | Horas | Prioridad |
|---|---|---|---|---|
| T3.4 | Órbita de cámara con cuaterniones (sin gimbal lock) | UI | 3h | Must |
| T3.5 | Multi-viewport sincronizado: diagrama 2D · vista 3D · plano focal | UI | 3h | Must |
| T3.6 | Interpolar orientaciones de elementos con slerp | Motor | 1h | Could |

---

### HU-6 · Sensor virtual y mapa de aberraciones *(Sprint 4)*
> **Como** estudiante, **quiero** ver la imagen formada en el sensor con mapa de aberraciones, **para** comparar el modelo paraxial ideal con la óptica real.

**Criterios de aceptación:**
1. El sensor H×W acumula intensidad por proyección perspectiva y muestra la imagen formada.
2. El mapa distingue aberración esférica, cromática (dispersión de Cauchy) y coma (falso color).
3. El modo "real" muestra más mancha (spot) que el modo "paraxial ideal".

| ID | Tarea | Responsable | Horas | Prioridad |
|---|---|---|---|---|
| T4.1 | Sensor virtual H×W (tensor de radiancia) con proyección perspectiva → imagen (WritableImage) | Motor + UI | 4h | Must |
| T4.2 | Mapa de aberraciones: esférica, cromática, coma — falso color | Motor | 4h | Must |
| T4.6 | Slider de apertura para observar la variación de aberraciones | UI | 2h | Could |

---

### HU-7 · Exportación y explicación paso a paso *(Sprint 4)*
> **Como** usuario, **quiero** exportar el diagrama y la imagen (PNG + JSON con mediciones) y ver la explicación paso a paso de la matemática aplicada, **para** entregar el producto y comprender su fundamento geométrico y matricial.

**Criterios de aceptación:**
1. Exporta PNG del diagrama de rayos y de la imagen del sensor.
2. Exporta JSON con las mediciones ópticas (distancia de imagen, aumento, focal efectiva, aberraciones).
3. El panel de explicación muestra cada paso del trazado con su fórmula (Snell, intersección cuadrática, matrices ABCD).

| ID | Tarea | Responsable | Horas | Prioridad |
|---|---|---|---|---|
| T4.3 | Exportación PNG (diagrama + sensor) + JSON con mediciones | UI | 2h | Must |
| T4.4 | Panel de explicación paso a paso (fundamento geométrico y matricial) en español | Ambos | 3h | Must |
| T4.5 | QA final, evidencias y cierre del tablero | Ambos | 2h | Must |

---

## 6. Resumen de tareas (para cargar en GitHub Projects)

| Sprint | Tareas | Horas Motor | Horas UI | Horas Ambos | Total |
|---|---|---|---|---|---|
| S1 | T1.1 – T1.6 (6) | 9.5h | 2h | 1h | 12.5h |
| S2 | T2.1 – T2.6 (6) | 6h | 12.5h | — | 18.5h |
| S3 | T3.1 – T3.6 (6) | 8h | 6h | 3h | 17h |
| S4 | T4.1 – T4.6 (6) | 6h | 6h | 5h | 17h |
| **Total** | **24 tareas** | **29.5h** | **26.5h** | **9h** | **65h** |

> T4.1 (4h) es compartido *Motor + UI*: se reparte 2h/2h en el cuadro.

> Las tareas marcadas **Could** (T2.6, T3.6, T4.6 — 4.5h) son las primeras en recortarse si el tiempo se comprime (**ruta exprés de 4 días**: eliminar los *Could* —y de ser necesario T1.6 *Should*, 1.5h— y reducir T4.2 a spot diagram con 2 aberraciones).

---

## 7. Backlog priorizado (MoSCoW)

| Prioridad | Tareas |
|---|---|
| **Must** (sin esto no hay entrega) | T1.1–T1.5, T2.1–T2.5, T3.1–T3.5, T4.1–T4.5 |
| **Should** (importante, diferible 1 día) | T1.6 |
| **Could** (deseable, se recorta primero) | T2.6, T3.6, T4.6 |

---

## 8. Tablero en GitHub Projects (cómo cargarlo)

> ⚡ **Automatizado:** `python3 scripts/armar-tablero.py` crea las 17 etiquetas, las 24 issues y el tablero **"Laboratorio Óptica — Kanban"** con sus columnas y la vista tipo board (requiere `gh` autenticado con permisos `project` y `read:project`). Los pasos siguientes son la referencia manual.

1. En `github.com/SaulCr0c0/LaboratorioOptica` → pestaña **Projects** → **New project** → plantilla **Basic board** → nombre: *Laboratorio Óptica — Kanban*.
2. Renombra las columnas: `Backlog` · `Por hacer` · `En curso` · `En prueba` · `Hecho`.
3. Crea las **labels** del repo (pestaña Issues → Labels):
   - `S1` `S2` `S3` `S4` (sprints)
   - `HU-1` … `HU-7` (historias)
   - `Motor` `UI` `Ambos` (roles)
   - `Must` `Should` `Could` (prioridad)
4. Crea una **issue por cada tarea** con esta plantilla y añádela al tablero:

   ```markdown
   ## Tarea T#.#
   **HU:** HU-# · **Sprint:** S# · **Responsable:** Motor/UI/Ambos · **Estimación:** #h · **Prioridad:** Must/Should/Could

   ### Descripción
   <qué se debe construir>

   ### Criterio de aceptación
   - [ ] <criterio verificable>

   ### Evidencia
   - [ ] Captura/video adjunto
   - [ ] Commit en main referenciado
   ```

5. Opcional — crea las tarjetas de ceremonia: `Sync diaria`, `Cierre de sprint #` (checklists de DoD).
6. Mueve las tarjetas respetando el **WIP ≤ 2 por persona** y las reglas de la sección 2.

---

## 9. Registro de decisiones y avance

| Fecha | Sprint | Decisión / avance |
|---|---|---|
| (Día 1) | — | Arquitectura definida; documentación (README, KANBAN, ARQUITECTURA) y esqueleto del proyecto UE publicados en el repositorio |
| (Día 1) | — | Tablero Kanban creado en GitHub Projects: 17 etiquetas + 24 issues (T1.1–T4.6) con columnas Backlog · Por hacer · En curso · En prueba · Hecho |
| (Día 1) | — | **Cambio de stack:** Unreal Engine → **Java + JavaFX** (el motor UE provocaba kernel panics y el docente pidió no repetir tecnologías: JS/React · Python/NumPy · C#/Unity · C++/OpenCV). HUs, tareas y sprints intactos; textos del tablero sincronizados |
| (Día 1) | — | Esqueleto Java + JavaFX (Maven) creado y verificado: compila y pasa pruebas JUnit (`mvn test`) |
| (Día 2) | S1 | **Sprint 1 completado (T1.2–T1.6):** núcleo matemático (`PuntoHomogeneo`, `RayoOptico`, `Cuadrica`, `OpticaMatematica`, `Cuaternio`, `Matriz4x4`), intersecciones exactas, motor de trazado con Snell/RIT y escena de prueba con visualización 2D y 3D. **41 pruebas JUnit ✅** (`mvn test` BUILD SUCCESS) |
| (Día 3) | S2 | **Sprint 2 completado (T2.1–T2.6):** banco óptico interactivo (`BancoOptico` + `PanelControl` con interfaz en español), gizmos de edición (clic/arrastre), 4 elementos con fábricas, recorte por diafragmas y culling/clipping del frustum del sensor, diagrama 2D con window-viewport y rayos marginales/principales, preset «lente delgada + objeto» verificado con 1/f = 1/s + 1/s' y zoom sincronizado 2D↔3D. **54 pruebas JUnit ✅** |
| (Día 4) | S3 | **Sprint 3 completado (T3.1–T3.6):** preset «microscopio compuesto de 3 lentes» (objetivo + lente intermedia + ocular → imagen real a 87.5 mm del ocular, aumento −15.625× = M_objetivo × M_ocular), mediciones por doble vía (matrices ABCD vs. trazado de rayos con verificación cruzada y errorRelativo), modos conmutables «paraxial ideal»/«real» (la aberración se cuantifica: error ≈ 0 vs ≈ 30 %), órbita de cámara con cuaternios sin gimbal lock y multi-viewport sincronizado (diagrama 2D · vista 3D · plano focal con la mancha de la imagen), slerp para orientaciones. Correcciones de estabilidad numérica: intersección rayo-plano directa (cuádrica degenerada de rango 1), recorte físico por apertura (punto-en-círculo) y radios de lente por la fórmula del fabricante gruesa. **91 pruebas JUnit ✅** |
| (Día 5) | S4 | **Sprint 4 completado (T4.1–T4.6) — proyecto terminado:** sensor virtual H×W (`SensorTensor`: proyección perspectiva con factor de oblicuidad + splat bilineal) con la imagen formada en pantalla (`PanelSensor`), mapa de aberraciones (`MapaAberraciones`: esférica, cromática con Cauchy, coma y radio de spot) en falso color, slider de apertura (menos abertura ⇒ menos mancha: 10 mm → 1.2 mm), exportación PNG (diagrama + sensor) + JSON con mediciones (`Exportador`) y panel de explicación paso a paso con fórmulas y números reales (`ExplicacionTrazado`). Corrección: la apertura útil se mide en radial al eje óptico (el sagital de las superficies curvas consumía la abertura). **111 pruebas JUnit ✅** |
| (Día 6) | — | **Pivote de stack: Java + JavaFX → Godot 4 (GDScript).** Se reescribe el proyecto para lograr vistas 3D de calidad con un motor de render moderno (materiales de cristal, sombras, haces emisivos, cámara orbital). Toda la lógica de `core/`, `optics/` y `analysis/` se conserva 1:1 en GDScript; la suite de pruebas ahora es headless propia (`tests/ejecutar_pruebas.gd`): **235 comprobaciones ✅** (`godot --headless -s tests/ejecutar_pruebas.gd`) |
| (Día 7) | — | **Corrección de medición por trazado (Godot).** `cruce_eje` devuelve el primer cruce del eje estrictamente posterior al origen del rayo (antes confundía el origen del objeto con un cruce: la escena «Lente gruesa» medía −400 mm) y la imagen teórica se pliega en los espejos planos (`x' = 2·x_espejo − x`; la escena «Espejo» medía 300 mm frente a 200 mm trazados). Pruebas de regresión añadidas en `test_motor_trazado` y `test_banco_optico`: **241 comprobaciones ✅** |
| | S1 | |
| | S2 | |
| | S3 | |
| | S4 | |

## 10. Riesgos y mitigaciones (de la propuesta)

| Riesgo | Mitigación |
|---|---|
| Inestabilidad numérica en refracciones casi tangenciales (incidencia ~90°) | Umbral angular ε + fallback a reflexión interna total al superar el ángulo crítico |
| Alto costo computacional con miles de rayos por frame | Trazado por lotes en GDScript (nunca en la capa de UI), límite de rayos por haz, culling temprano |
| Diferencia entre el modelo ideal (paraxial) y la óptica real | Modos conmutables "paraxial ideal" vs "real" con aberraciones cuantificadas |
| Pérdida de precisión por punto flotante | Precisión doble (`double`, `vectores double[]`, `Cuadrica`) en distancias focales y plano focal |
| Alcance vs. tiempo (5 días, equipo de 2) | Prioridades MoSCoW; los *Could* se recortan primero; integración al cierre de cada sprint |
| Desincronización entre integrantes | Roles fijos + revisión cruzada en "En prueba" + sync diaria de 10 min |
