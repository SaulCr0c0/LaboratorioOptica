# AGENTS.md

## Stack y restricción crítica
- **Java 21+ (JDK 25) + JavaFX 21 LTS + Maven**, sin más dependencias. UI y textos en **español**.
- **No usar** estas tecnologías (las usan otros grupos del curso): JavaScript/React, Python (Flask/NumPy/OpenCV), C#/Unity, C++/OpenCV/COLMAP/Ceres. El proyecto ya migró de Unreal Engine a Java (provocaba kernel panics); no migrar de nuevo.
- Fuente de verdad del planning: `KANBAN.md`. Mapa del repo: `README.md`. Diseño: `Docs/ARQUITECTURA.md`.

## Comandos
- `mvn test` — única verificación (JUnit, headless). Es la "prueba" del proyecto: no hay lint/typecheck aparte.
- `mvn javafx:run` — abre la app (carga el preset «lente delgada + objeto»).
- `sudo ./scripts/instalar-deps.sh` — instala JDK/Maven en Fedora. `sudo` pide contraseña: usar `pkexec <script>` para que salga el diálogo gráfico.
- La primera ejecución de Maven descarga JavaFX de Maven Central (normal).

## Arquitectura — reglas de dependencias (ya se violó una vez)
- `core/` = matemática pura: **sin JavaFX y sin importar otros paquetes**.
- `optics/` = modelo y motor de trazado: solo depende de `core`, **nunca de `ui`**.
- `ui/` = JavaFX + lógica de dibujo testeable (devuelve datos, no dibuja). `analysis/` = resultados (Sprint 4).
- La escena de prueba se construye en `BancoOptico.escenaPruebaS1()`; `ui/EscenaPruebaS1` es solo una envoltura de compatibilidad para las pruebas del Sprint 1 (no borrar su API).
- Toda la lógica vive en clases testeables; las clases JavaFX (`App`, `PanelControl`) solo orquestan. Las pruebas son headless: **no se puede probar UI**, así que no pongas lógica allí.

## Convenciones de la óptica (se aprendieron a golpes)
- Unidades: **mm** (banco), λ en **nm**, radianes. Eje óptico = **+X**; la luz viaja +X. En el diagrama 2D el Y del mundo apunta arriba (el canvas lo invierte).
- Las normales geométricas apuntan **hacia afuera** (lado `indiceExterno`). «Entra» ⇔ `dot(dir, N_geom) < 0`. `refractar`/`reflejar` esperan N orientada **contra** el rayo (I·N ≤ 0).
- Los planos como cuádrica son **degenerados**: su gradiente se anula en la superficie. Crearlos siempre con `Cuadrica.plano()` (rellena `normalExplicita`, el fallback que usa `normalEn`).
- `LENTE` = 2 superficies esféricas + grosor + índice n. `LENTE_DELGADA` = modelo ideal por pendientes (`m' = m − y/f`): imagen exacta sin aberración — es el "modo paraxial ideal" que verifican las pruebas con `1/f = 1/s + 1/s'`.
- `ConfigTrazado.sensorRadio > 0` activa culling/clipping al frustum (esfera en `sensorPosicion`); con 0, los tramos abiertos duran `distanciaMaxima`.
- `MotorTrazado.trazarHaz` clasifica rayos: `PRINCIPAL` (altura 0), `MARGINAL` (borde de apertura), `ORDINARIO`. El diagrama 2D los colorea por esa clase.
- Nombres: paquetes/clases en inglés técnico; métodos, variables y UI en español. Commits: `S#-T#.X: descripción corta en español`.

## Metodología y tablero (Kanban, 4 sprints)
- 7 HUs, 24 tareas `T1.1…T4.6` (tabla completa en `KANBAN.md`). WIP máx 2 tarjetas/persona. Roles fijos: **Motor (Java)** / **Visualización/UI**.
- Estado actual: issues **#1–#12 cerradas** con evidencia (Sprints 1 y 2); faltan **S3 (#13–#18)** y **S4 (#19–#24)**.
- Cierre de sprint: implementar → `mvn test` verde → commit + push → mover las issues del sprint a la columna «Hecho» del Projects #1 y cerrarlas con comentario de evidencia (archivos tocados + resultado de pruebas + hash del commit; ver comentarios de #1–#12 como plantilla).

## Scripts de GitHub — trampas verificadas
- `scripts/armar-tablero.py` crea etiquetas, issues y tablero; idempotente por prefijo `T#.#` del título. `scripts/sincronizar-stack.py` aplica el mapa de sustitución de términos (Unreal→Java); `armar-tablero.py` lo importa con `importlib` porque el nombre con guion no es importable como módulo.
- GraphQL de Projects exige scopes extra: `gh auth refresh -h github.com -s project,read:project`.
- Quirks de la API (costaron varias corridas): `updateProjectV2Field` **no** acepta `projectId`; los payloads exponen `projectV2Field`/`repository` (no `field`/`projectV2`); `gh api -F` **no** pasa objetos complejos como variables GraphQL → incrustar los literales directamente en el query.
