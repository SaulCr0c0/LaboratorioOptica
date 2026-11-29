#!/usr/bin/env python3
"""
scripts/armar-tablero.py — Arma el tablero Kanban en GitHub a partir de KANBAN.md

Crea:
  1. Las 17 etiquetas del repositorio (sprints, HUs, roles y prioridades)
  2. Las 24 issues (tareas T1.1 … T4.6) con la plantilla de KANBAN.md
  3. El proyecto de GitHub Projects "Laboratorio Óptica — Kanban"
     con las columnas: Backlog · Por hacer · En curso · En prueba · Hecho
     (vista tipo tablero) y cada issue colocada en su columna inicial.

Uso:
  python3 scripts/armar-tablero.py

Requisitos: GitHub CLI (gh) autenticado.  Es re-ejecutable: las issues que ya
existen se omiten (se identifican por título).
"""

import json
import subprocess
import sys
import importlib.util
from pathlib import Path

# Carga el mapa de sustituciones del stack (scripts/sincronizar-stack.py)
_spec = importlib.util.spec_from_file_location(
    "sincronizar_stack", Path(__file__).with_name("sincronizar-stack.py"))
_sync = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(_sync)
aplicar = _sync.aplicar  # normaliza textos al stack Java + JavaFX

REPO = "SaulCr0c0/LaboratorioOptica"
OWNER = "SaulCr0c0"
PROJECT_TITLE = "Laboratorio Óptica — Kanban"

# ---------------------------------------------------------------------------
# Utilidades
# ---------------------------------------------------------------------------

def gh(*args, stdin=None):
    """Ejecuta gh CLI y devuelve stdout."""
    r = subprocess.run(["gh", *args], capture_output=True, text=True, input=stdin)
    if r.returncode != 0:
        print(f"  ⚠ gh {' '.join(args[:3])}… falló:\n{r.stderr.strip()}", file=sys.stderr)
    return r.stdout.strip()


def gql(query, **variables):
    """Ejecuta una consulta GraphQL de GitHub."""
    args = ["api", "graphql", "-f", f"query={query}"]
    for k, v in variables.items():
        if isinstance(v, (dict, list)):
            args += ["-F", f"{k}={json.dumps(v)}"]
        elif isinstance(v, int):
            args += ["-F", f"{k}={v}"]
        else:
            args += ["-f", f"{k}={v}"]
    out = gh(*args)
    data = json.loads(out)
    if "errors" in data:
        print(f"  ⚠ Error GraphQL: {data['errors']}", file=sys.stderr)
    return data.get("data") or {}


# ---------------------------------------------------------------------------
# 1. Etiquetas
# ---------------------------------------------------------------------------

LABELS = {
    # Sprints
    "S1": ("1d76db", "Sprint 1 — Núcleo matemático y motor de trazado"),
    "S2": ("276fbf", "Sprint 2 — Banco óptico interactivo + diagrama 2D"),
    "S3": ("5319e7", "Sprint 3 — Microscopio + mediciones + vista 3D"),
    "S4": ("6f42c1", "Sprint 4 — Sensor, aberraciones, exportación y pulido"),
    # Historias de usuario
    "HU-1": ("0e8a16", "Motor de óptica geométrica"),
    "HU-2": ("2da44e", "Banco óptico interactivo"),
    "HU-3": ("57ab5a", "Diagrama de rayos 2D en tiempo real"),
    "HU-4": ("7ee787", "Microscopio compuesto y mediciones"),
    "HU-5": ("a2e594", "Vista 3D y multi-viewport"),
    "HU-6": ("85e89d", "Sensor virtual y mapa de aberraciones"),
    "HU-7": ("c9e5c0", "Exportación y explicación paso a paso"),
    # Roles
    "Motor": ("8250df", "Responsable: rol Motor (C++)"),
    "UI": ("0a7ea4", "Responsable: rol Visualización/UI"),
    "Ambos": ("6a737d", "Responsable: ambos integrantes"),
    # Prioridad
    "Must": ("b60205", "Prioridad Must — imprescindible"),
    "Should": ("d93f0b", "Prioridad Should — importante, diferible"),
    "Could": ("fbca04", "Prioridad Could — deseable, primero en recortarse"),
}


def crear_etiquetas():
    print("== [1/3] Creando 17 etiquetas ==")
    for name, (color, desc) in LABELS.items():
        gh("label", "create", name, "--color", color, "--description", desc,
           "--repo", REPO, "--force")
        print(f"  ✓ {name}")


# ---------------------------------------------------------------------------
# 2. Issues (tareas) — datos tomados de KANBAN.md
# ---------------------------------------------------------------------------

def tarea(tid, titulo, hu, sprint, resp, horas, prio, desc, criterios):
    return dict(tid=tid, titulo=titulo, hu=hu, sprint=sprint, resp=resp,
                horas=horas, prio=prio, desc=desc, criterios=criterios)


TASKS = [
    tarea("T1.1", "Repo Git + proyecto UE5 (C++) + tablero GitHub Projects", "HU-1", "S1", "Ambos", "1h", "Must",
          "Crear el repositorio remoto, el proyecto de Unreal Engine con módulo C++, la documentación "
          "(README, KANBAN, ARQUITECTURA) y el tablero de GitHub Projects con las tarjetas del planning.",
          ["Repositorio publicado en GitHub (rama main)",
           "Proyecto UE5 con módulo C++ y esqueleto de la arquitectura",
           "README.md, KANBAN.md y Docs/ARQUITECTURA.md publicados",
           "Tablero GitHub Projects con HUs y tareas cargadas"]),
    tarea("T1.2", "Tipos base: FRayOptico, FHomogPoint y FQuadrica (matriz 4×4)", "HU-1", "S1", "Motor", "2h", "Must",
          "Implementar en Source/LaboratorioOptica/Core/ los tipos base del motor: rayo como par (origen, dirección) "
          "con parámetros físicos, puntos en coordenadas homogéneas (w=0 → punto en el infinito para haces paralelos) "
          "y cuádrica general como matriz simétrica 4×4 en precisión doble.",
          ["FHomogPoint convierte entre cartesiano y homogéneo e identifica puntos en el infinito",
           "FRayOptico evalúa P(t) = O + t·D",
           "FQuadrica evalúa PᵀQP, calcula coeficientes de intersección y normal",
           "Compila sin advertencias"]),
    tarea("T1.3", "Intersecciones rayo-esfera / rayo-plano / rayo-cuádrica (ec. de 2.º grado) + pruebas", "HU-1", "S1", "Motor", "3h", "Must",
          "Resolver la intersección rayo-superficie mediante la ecuación de 2.º grado a t² + b t + c = 0 "
          "(a = DᵀQD, b = 2 OᵀQD, c = OᵀQO), tomando la menor raíz positiva (t > ε) para esfera, plano y "
          "cuádrica general, verificada contra casos analíticos conocidos.",
          ["Rayo-esfera coincide con la solución analítica (0, 1 y 2 intersecciones)",
           "Rayo-plano correcto (incluye caso paralelo sin impacto)",
           "Rayo-cuádrica general resuelve y descarta raíces negativas",
           "Pruebas con valores conocidos documentadas"]),
    tarea("T1.4", "Reflexión especular + ley de Snell vectorial + ángulo crítico/RIT + umbral ε", "HU-1", "S1", "Motor", "3h", "Must",
          "Implementar reflexión especular R = I − 2(I·N)N, la ley de Snell vectorial "
          "T = η(I − N(I·N)) − N√(1 − η²(1 − (I·N)²)) con η = n₁/n₂, y la detección de reflexión interna "
          "total al superar el ángulo crítico θc = asin(n₂/n₁), con umbral ε para incidencias tangenciales.",
          ["R = I − 2(I·N)N verifica con casos conocidos",
           "El ángulo de refracción cumple n₁ sin θ₁ = n₂ sin θ₂",
           "Superado θc ocurre reflexión interna total",
           "Incidencias casi tangenciales no producen NaN (ε + fallback)"]),
    tarea("T1.5", "Visualización de haces en 3D con escena de prueba", "HU-1", "S1", "UI", "2h", "Must",
          "Dibujar los segmentos de rayos trazados en el viewport 3D (líneas de depuración o mallas procedurales) "
          "y armar una escena de prueba con una esfera y un plano de vidrio (n = 1.5) iluminados por un haz paralelo.",
          ["Se ven haces incidentes, refractados y reflejados",
           "Escena de prueba guardada como nivel del proyecto",
           "Colores distintos por tipo de rayo"]),
    tarea("T1.6", "Orientación de superficies con cuaterniones (FQuat4d)", "HU-1", "S1", "Motor", "1.5h", "Should",
          "Orientar las superficies ópticas mediante cuaternios (tema 3.8) para evitar gimbal lock, "
          "incluyendo composición de rotaciones e interpolación slerp para animar orientaciones.",
          ["Superficies orientables por cuaternio sin gimbal lock",
           "Composición de rotaciones con slerp documentada"]),

    tarea("T2.1", "Actores C++: ALensActor, AMirrorActor, AApertureActor, ALightSourceActor con gizmos", "HU-2", "S2", "Motor", "4h", "Must",
          "Envolver FElementoOptico en actores de Unreal con gizmos de edición (posición y rotación) y "
          "parámetros editables desde el panel de detalles (radio, distancia focal, apertura, índice n, λ). "
          "La lente se modela como par de superficies esféricas + grosor + índice de refracción.",
          ["Los 4 actores se colocan y mueven con gizmos en el editor",
           "Parámetros editables desde el panel de detalles",
           "La lente = par de superficies esféricas + grosor + n"]),
    tarea("T2.2", "UI UMG en español: selección, posición y edición de parámetros", "HU-2", "S2", "UI", "4h", "Must",
          "Crear el widget principal (WBP_MainLab) con interfaz en español para seleccionar elementos, "
          "editar sus parámetros y agregar/quitar elementos del banco óptico, con recálculo en tiempo real.",
          ["Panel principal con todos los textos en español",
           "Selección, alta/baja y edición de parámetros de elementos",
           "El sistema se recalcula en tiempo real ante cambios"]),
    tarea("T2.3", "Recorte por diafragmas (punto-en-círculo) + clipping y culling de rayos", "HU-2", "S2", "Motor", "2h", "Must",
          "Implementar la verificación punto-en-círculo para los orificios de los diafragmas, el clipping "
          "de rayos fuera de la apertura o del frustum del sensor y el culling temprano de rayos no contribuyentes.",
          ["Un rayo que no atraviesa el orificio se recorta (punto-en-círculo)",
           "Clipping de rayos fuera del frustum del sensor",
           "Culling temprano de rayos no contribuyentes"]),

    tarea("T2.4", "Widget C++ del diagrama 2D con window-viewport, rayos marginales y principales", "HU-3", "S2", "UI", "5h", "Must",
          "Implementar URayDiagramWidget (UMG/Slate) que dibuja el eje óptico y los rayos con la "
          "transformación window-viewport (mundo mm → píxeles), diferenciando rayos marginales (borde de "
          "la apertura) y principales, con actualización en cada cambio del sistema.",
          ["Transformación window-viewport mundo(mm)→píxeles aplicada",
           "Rayos marginales y principales diferenciados",
           "Eje óptico y posiciones de elementos dibujados",
           "Recálculo en tiempo real"]),
    tarea("T2.5", "Preset «lente delgada + objeto»", "HU-3", "S2", "UI", "2h", "Must",
          "Crear el preset de una lente delgada con objeto iluminado, cargable con un clic desde la UI, "
          "que sirva como referencia de verificación de la ecuación de la lente delgada 1/f = 1/s + 1/s'.",
          ["Preset cargable con un clic",
           "La imagen coincide con 1/f = 1/s + 1/s'"]),
    tarea("T2.6", "Zoom sincronizado entre viewports (tema 3.10)", "HU-3", "S2", "UI", "1.5h", "Could",
          "Sincronizar el zoom de la transformación window-viewport entre el diagrama 2D, la vista 3D "
          "y el plano focal, de modo que escalar una vista actualice las demás.",
          ["El zoom del diagrama 2D se refleja en la vista 3D y viceversa"]),

    tarea("T3.1", "Preset microscopio compuesto de 3 lentes (reto central)", "HU-4", "S3", "Ambos", "3h", "Must",
          "Crear el preset del microscopio compuesto: objetivo (focal corta), lente intermedia de tubo y "
          "ocular, con parámetros realistas y objeto iluminado. Es el reto técnico central de la propuesta.",
          ["El preset forma imagen del objeto iluminado",
           "Parámetros realistas (f_objetivo corto, f_ocular, longitud de tubo)",
           "Rayos marginales y principales trazados a través del sistema"]),
    tarea("T3.2", "Mediciones: imagen real/virtual, aumento lateral y distancia focal efectiva (ABCD + verificación por trazado)", "HU-4", "S3", "Motor", "4h", "Must",
          "Implementar las matrices de transferencia de rayos ABCD (traslación, lente delgada, refracción "
          "plana, espejo esférico) y derivar distancia de imagen, aumento lateral y focal efectiva, "
          "verificando contra los valores medidos sobre los rayos realmente trazados.",
          ["Bloques ABCD implementados y componibles",
           "Distancia de imagen, aumento lateral y focal efectiva calculados",
           "Verificación cruzada: valor paraxial vs. medido por trazado"]),
    tarea("T3.3", "Modos «paraxial ideal» vs «real»", "HU-4", "S3", "Motor", "3h", "Must",
          "Implementar los dos modos de simulación: paraxial ideal (imagen puntual, sin aberraciones) y "
          "real (con aberraciones medibles), conmutables en caliente desde la UI.",
          ["Modo paraxial ideal produce imagen puntual",
           "Modo real muestra aberraciones medibles",
           "Conmutación entre modos en caliente"]),
    tarea("T3.4", "Órbita de cámara con cuaterniones (sin gimbal lock)", "HU-5", "S3", "UI", "3h", "Must",
          "Implementar la órbita de la cámara alrededor del banco óptico mediante cuaternios (FQuat4d), "
          "con controles fluidos de órbita, zoom y paneo, sin gimbal lock en ningún eje.",
          ["Órbita con cuaternios: sin gimbal lock en ningún eje",
           "Controles fluidos de órbita, zoom y paneo"]),
    tarea("T3.5", "Multi-viewport sincronizado: diagrama 2D · vista 3D · plano focal", "HU-5", "S3", "UI", "3h", "Must",
          "Componer la UI con los tres viewports visibles simultáneamente y sincronizados: cualquier "
          "cambio en el sistema recalcula el trazado y refresca los tres viewports a la vez.",
          ["Los tres viewports se actualizan ante cualquier cambio",
           "Distribución de UI con los tres viewports visibles"]),
    tarea("T3.6", "Interpolar orientaciones de elementos con slerp", "HU-5", "S3", "Motor", "1h", "Could",
          "Animar la orientación de los elementos ópticos mediante interpolación esférica (slerp) de "
          "cuaternios, para transiciones suaves entre configuraciones del sistema.",
          ["Animación de orientación de elementos con slerp"]),

    tarea("T4.1", "Sensor virtual H×W (tensor de radiancia) con proyección perspectiva → textura", "HU-6", "S4", "Motor + UI", "4h", "Must",
          "Implementar el sensor como tensor H×W de radiancia en precisión doble con acumulación "
          "algebraica por rayo (intersección rayo-plano focal + proyección perspectiva), y visualizarlo "
          "como textura dinámica en el viewport del sensor.",
          ["Tensor H×W en precisión doble con acumulación por rayo",
           "Intersección rayo-plano focal + proyección perspectiva",
           "Visualización del tensor como textura dinámica"]),
    tarea("T4.2", "Mapa de aberraciones: esférica, cromática y coma — falso color", "HU-6", "S4", "Motor", "4h", "Must",
          "Cuantificar aberración esférica (haces por zonas de apertura), cromática (dispersión de Cauchy "
          "n(λ) = A + B/λ² para λ = {450, 550, 650} nm) y coma (puntos fuera del eje), y generar el mapa "
          "de falso color sobre el plano focal.",
          ["Aberación esférica medida por zonas de apertura",
           "Aberación cromática con dispersión de Cauchy (3 longitudes de onda)",
           "Coma medida fuera del eje",
           "Mapa de falso color generado sobre el plano focal"]),
    tarea("T4.3", "Exportación PNG (diagrama + sensor) + JSON con mediciones ópticas", "HU-7", "S4", "UI", "2h", "Must",
          "Exportar el diagrama de rayos y la imagen del sensor como archivos PNG, y las mediciones "
          "ópticas (distancias, aumentos, focal efectiva, aberraciones) como JSON.",
          ["PNG del diagrama de rayos y de la imagen del sensor",
           "JSON con mediciones ópticas completas",
           "Archivos guardados en la carpeta de exportación del proyecto"]),
    tarea("T4.4", "Panel de explicación paso a paso (fundamento geométrico y matricial) en español", "HU-7", "S4", "Ambos", "3h", "Must",
          "Crear el panel que explica cada paso del trazado con su fundamento matemático: intersección "
          "cuadrática, ley de Snell vectorial, reflexión, matrices ABCD y proyección al sensor, "
          "con textos en español y notación matemática legible.",
          ["Cada paso del trazado muestra su fórmula",
           "Textos en español con notación matemática legible",
           "El panel se actualiza con el sistema seleccionado"]),
    tarea("T4.5", "QA final, evidencias y cierre del tablero", "HU-7", "S4", "Ambos", "2h", "Must",
          "Recorrido completo de la demo verificando los 5 entregables de la propuesta, captura de "
          "evidencias (video + capturas) y cierre de todas las tarjetas del tablero Kanban.",
          ["Recorrido completo de la demo (5 entregables verificados)",
           "Evidencias capturadas y adjuntas",
           "Tablero cerrado y documentación actualizada"]),
    tarea("T4.6", "Slider de apertura para observar la variación de aberraciones", "HU-6", "S4", "UI", "2h", "Could",
          "Añadir un slider que varíe la apertura del sistema óptico y actualice el mapa de aberraciones "
          "en vivo, para estudiar cómo cambian las aberraciones con la apertura.",
          ["El slider varía la apertura y actualiza el mapa en vivo"]),
]

HU_TITULOS = {
    "HU-1": "Motor de óptica geométrica",
    "HU-2": "Banco óptico interactivo",
    "HU-3": "Diagrama de rayos 2D en tiempo real",
    "HU-4": "Microscopio compuesto y mediciones",
    "HU-5": "Vista 3D y multi-viewport",
    "HU-6": "Sensor virtual y mapa de aberraciones",
    "HU-7": "Exportación y explicación paso a paso",
}


def cuerpo_issue(t):
    criterios = "\n".join(f"- [ ] {c}" for c in t["criterios"])
    return f"""## Tarea {t["tid"]}
**HU:** {t["hu"]} — {HU_TITULOS[t["hu"]]} · **Sprint:** {t["sprint"]} · **Responsable:** {t["resp"]} · **Estimación:** {t["horas"]} · **Prioridad:** {t["prio"]}

### Descripción
{t["desc"]}

### Criterios de aceptación
{criterios}

### Evidencia (DoD)
- [ ] Compila sin errores ni advertencias nuevas
- [ ] Probado en el editor de Unreal
- [ ] Captura de pantalla o video adjunto
- [ ] Commit en `main` referenciado
- [ ] Validación cruzada del compañero (columna «En prueba»)
"""


def crear_issues():
    print("== [2/3] Creando 24 issues (tareas) ==")
    # Idempotencia: se omiten las issues que ya existen (búsqueda por título)
    existentes = {}
    try:
        for i in json.loads(gh("issue", "list", "--repo", REPO, "--state", "all",
                               "--limit", "200", "--json", "number,title,url") or "[]"):
            # Clave = prefijo de tarea "T#.#" del título (tolerante a reescrituras de título)
            clave = i["title"].split(":")[0].strip()
            existentes[clave] = (i["number"], i["url"])
    except (ValueError, KeyError):
        pass
    creadas = {}
    for t in TASKS:
        titulo = aplicar(f'{t["tid"]}: {t["titulo"]}')
        # Idempotencia por clave de tarea (prefijo "T#.#"), tolerante a cambios de título
        if t["tid"] in existentes:
            num, url = existentes[t["tid"]]
            creadas[t["tid"]] = (num, url)
            print(f'  ↷ #{num} {t["tid"]} (ya existía)')
            continue
        args = ["issue", "create", "--repo", REPO,
                "--title", titulo,
                "--label", t["sprint"], "--label", t["hu"],
                "--label", t["prio"]]
        for r in (["Motor", "UI"] if t["resp"] == "Motor + UI" else [t["resp"]]):
            args += ["--label", r]
        args += ["--body-file", "-"]
        url = gh(*args, stdin=aplicar(cuerpo_issue(t)))
        num = int(url.rstrip("/").rsplit("/", 1)[-1])
        creadas[t["tid"]] = (num, url)
        print(f'  ✓ #{num} {t["tid"]}')
    return creadas


# ---------------------------------------------------------------------------
# 3. Tablero de GitHub Projects
# ---------------------------------------------------------------------------

COLUMNAS = [
    ("Backlog",   "GRAY",   "Tareas de sprints futuros aún no comprometidas"),
    ("Por hacer", "BLUE",   "Tareas comprometidas del sprint actual"),
    ("En curso",  "YELLOW", "En ejecución — WIP máximo 2 por persona"),
    ("En prueba", "ORANGE", "Terminada, esperando validación del compañero"),
    ("Hecho",     "GREEN",  "Validada con evidencia y commit en main"),
]


def armar_tablero(issues):
    print("== [3/3] Armando el tablero de GitHub Projects ==")

    # Buscar o crear el proyecto
    data = gql(
        'query($o: String!, $t: String!) { user(login: $o) { projectsV2(first: 20, query: $t) { nodes { id number title } } } }',
        o=OWNER, t=PROJECT_TITLE)
    nodos = data.get("user", {}).get("projectsV2", {}).get("nodes", []) or []
    proyecto = next((p for p in nodos if p["title"] == PROJECT_TITLE), None)
    if proyecto is None:
        out = gh("project", "create", "--owner", OWNER, "--title", PROJECT_TITLE, "--format", "json")
        if not out:
            print("  ⚠ No se pudo crear el proyecto. Si el error es de permisos, ejecuta:\n"
                  "       gh auth refresh -s project,read:project\n"
                  "     y vuelve a correr este script.", file=sys.stderr)
            return
        num = json.loads(out)["number"] if out.startswith("{") else int(out.rstrip("/").rsplit("/", 1)[-1])
        data = gql('query($o: String!, $n: Int!) { user(login: $o) { projectV2(number: $n) { id number title } } }',
                   o=OWNER, n=num)
        proyecto = data["user"]["projectV2"]
    pid = proyecto["id"]
    print(f'  ✓ Proyecto «{proyecto["title"]}» (#{proyecto["number"]})')

    # Vincular el proyecto al repositorio
    repo_id = gh("api", f"repos/{REPO}", "--jq", ".node_id")
    gql('mutation($p: ID!, $r: ID!) { linkProjectV2ToRepository(input: {projectId: $p, repositoryId: $r}) { repository { id } } }',
        p=pid, r=repo_id)
    print("  ✓ Proyecto vinculado al repositorio")

    # Campo Estado: reconfigurar sus opciones con las columnas Kanban
    data = gql(
        'query($o: String!, $n: Int!) { user(login: $o) { projectV2(number: $n) { '
        'fields(first: 30) { nodes { ... on ProjectV2Field { id name } '
        '... on ProjectV2SingleSelectField { id name options { id name } } } } } } }',
        o=OWNER, n=proyecto["number"])
    campo = next((f for f in data["user"]["projectV2"]["fields"]["nodes"]
                  if f.get("name") in ("Status", "Estado") and "options" in f), None)
    if campo is None:
        print("  ⚠ No se encontró el campo Estado; crea las columnas manualmente.", file=sys.stderr)
        return

    opciones = ", ".join(
        '{name: "%s", color: %s, description: "%s"}' % (n, c, d)
        for n, c, d in COLUMNAS)
    data = gql(
        'mutation { updateProjectV2Field(input: {fieldId: "%s", name: "Estado", '
        'singleSelectOptions: [%s]}) { '
        'projectV2Field { ... on ProjectV2SingleSelectField { options { id name } } } } }'
        % (campo["id"], opciones))
    opts = {o["name"]: o["id"]
            for o in data.get("updateProjectV2Field", {}).get("projectV2Field", {}).get("options", [])}
    if not opts:
        print("  ⚠ No se pudieron configurar las columnas.", file=sys.stderr)
        return
    print(f'  ✓ Columnas: {", ".join(opts)}')

    # Vista tipo tablero
    gql('mutation($p: ID!) { createProjectV2View(input: {projectId: $p, name: "Tablero Kanban", layout: BOARD_LAYOUT}) { projectV2View { id } } }',
        p=pid)
    print("  ✓ Vista «Tablero Kanban» (board) creada")

    # Añadir cada issue al tablero en su columna inicial
    estado_inicial = {"T1.1": "Hecho"}
    for t in TASKS:
        num, url = issues[t["tid"]]
        issue_node = gh("api", f"repos/{REPO}/issues/{num}", "--jq", ".node_id")
        data = gql('mutation($p: ID!, $c: ID!) { addProjectV2ItemById(input: {projectId: $p, contentId: $c}) { item { id } } }',
                   p=pid, c=issue_node)
        item = data["addProjectV2ItemById"]["item"]["id"]
        col = estado_inicial.get(t["tid"], "Por hacer" if t["sprint"] == "S1" else "Backlog")
        gql('mutation { updateProjectV2ItemFieldValue(input: {projectId: "%s", itemId: "%s", '
            'fieldId: "%s", value: {singleSelectOptionId: "%s"}}) { projectV2Item { id } } }'
            % (pid, item, campo["id"], opts[col]))
        print(f'  ✓ {t["tid"]} → {col}')

    print(f"\n✅ Tablero listo: https://github.com/users/{OWNER}/projects/{proyecto['number']}")


def main():
    print("Armando el tablero Kanban de", REPO, "\n")
    crear_etiquetas()
    issues = crear_issues()
    armar_tablero(issues)
    print("\n🎉 Proceso completado.")


if __name__ == "__main__":
    main()
