extends SceneTree
## Runner de pruebas headless (equivalente a `mvn test`).
## Uso:  godot --headless --path . -s tests/ejecutar_pruebas.gd
## Sale con código 0 si todo pasa, 1 si hay fallos.
##
## NOTA: la suite corre en el PRIMER FRAME, no en _initialize(): durante
## _initialize() el árbol de escena aún no está "dentro" y los _ready() de los
## nodos no se disparan (verificado con tests/sonda.gd).

const ARCHIVOS_PRUEBA := [
	"res://tests/test_nucleo_matematico.gd",
	"res://tests/test_snell_y_reflexion.gd",
	"res://tests/test_intersecciones.gd",
	"res://tests/test_lente_delgada.gd",
	"res://tests/test_matriz_abcd.gd",
	"res://tests/test_motor_trazado.gd",
	"res://tests/test_window_viewport.gd",
	"res://tests/test_banco_optico.gd",
	"res://tests/test_sensor.gd",
	"res://tests/test_aberraciones.gd",
	"res://tests/test_exportador.gd",
	"res://tests/test_escena_ui.gd",
]

var _ya_ejecutado: bool = false

func _process(_delta: float) -> bool:
	if _ya_ejecutado:
		return true
	_ya_ejecutado = true
	_ejecutar_suite()
	return false

func _ejecutar_suite() -> void:
	var total_afirmaciones: int = 0
	var todos_fallos: Array = []
	var pruebas_ok: int = 0
	var pruebas_fallidas: int = 0

	print("════════════════════════════════════════════════════════")
	print("  Laboratorio de Óptica · suite de pruebas headless")
	print("════════════════════════════════════════════════════════")

	for ruta in ARCHIVOS_PRUEBA:
		var script = load(ruta)
		if script == null or not (script is GDScript) or not script.can_instantiate():
			todos_fallos.append("No se pudo cargar %s (error de parse o archivo ausente)" % ruta)
			pruebas_fallidas += 1
			print("  ✘ %-32s no se pudo cargar" % ruta.get_file())
			continue
		var instancia = script.new()
		var resultado: Dictionary = instancia.ejecutar()
		total_afirmaciones += resultado["afirmaciones"]
		if resultado["fallos"].is_empty():
			pruebas_ok += 1
			print("  ✔ %-32s %d comprobaciones" % [ruta.get_file(), resultado["afirmaciones"]])
		else:
			pruebas_fallidas += 1
			todos_fallos.append_array(resultado["fallos"])
			print("  ✘ %-32s %d fallos" % [ruta.get_file(), resultado["fallos"].size()])
			for f in resultado["fallos"]:
				print("      - %s" % f)

	print("────────────────────────────────────────────────────────")
	print("  Pruebas: %d ok, %d fallidas · Comprobaciones: %d" % [pruebas_ok, pruebas_fallidas, total_afirmaciones])
	if todos_fallos.is_empty():
		print("  ✅ TODAS LAS PRUEBAS PASARON")
	else:
		print("  ❌ HAY %d FALLOS" % todos_fallos.size())
	print("────────────────────────────────────────────────────────")

	quit(0 if todos_fallos.is_empty() else 1)
