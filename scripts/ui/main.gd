extends Control
## Orquestador de la aplicación (equivalente a App.java).
## Construye la UI: vista 3D (principal), diagrama 2D, plano focal y panel de control.
## Toda la lógica vive en las clases testeables de scripts/optics y scripts/analysis;
## aquí solo se orquesta y se dibuja.

const BancoOpticoScript = preload("res://scripts/optics/banco_optico.gd")
const MotorTrazadoScript = preload("res://scripts/optics/motor_trazado.gd")
const MedicionesOpticasScript = preload("res://scripts/analysis/mediciones_opticas.gd")
const MapaAberracionesScript = preload("res://scripts/analysis/mapa_aberraciones.gd")
const ExportadorScript = preload("res://scripts/analysis/exportador.gd")
const SensorTensorScript = preload("res://scripts/analysis/sensor_tensor.gd")

var _banco
var _motor
var _mediciones
var _mapa
var _exportador

var _vista_3d: SubViewport
var _contenedor_3d: SubViewportContainer
var _visualizador: Node3D
var _camara: Camera3D
var _diagrama: Control
var _plano_focal: Control
var _panel: Control

func _ready() -> void:
	_motor = MotorTrazadoScript.new()
	_mediciones = MedicionesOpticasScript.new()
	_mapa = MapaAberracionesScript.new()
	_exportador = ExportadorScript.new()
	_construir_ui()
	_cargar_escena(0)

# ---------------------------------------------------------------------------
# UI
# ---------------------------------------------------------------------------

func _construir_ui() -> void:
	var raiz := HBoxContainer.new()
	raiz.set_anchors_preset(Control.PRESET_FULL_RECT)
	raiz.add_theme_constant_override("separation", 6)
	add_child(raiz)

	# --- Columna izquierda: 3D arriba, 2D abajo ---
	var izquierda := VSplitContainer.new()
	izquierda.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	izquierda.size_flags_stretch_ratio = 3.0
	raiz.add_child(izquierda)

	_contenedor_3d = SubViewportContainer.new()
	_contenedor_3d.size_flags_vertical = Control.SIZE_EXPAND_FILL
	_contenedor_3d.stretch = true
	izquierda.add_child(_contenedor_3d)

	_vista_3d = SubViewport.new()
	_vista_3d.own_world_3d = true
	_vista_3d.msaa_3d = Viewport.MSAA_4X
	_contenedor_3d.add_child(_vista_3d)
	_construir_escena_3d()

	var abajo := HBoxContainer.new()
	abajo.size_flags_vertical = Control.SIZE_EXPAND_FILL
	abajo.add_theme_constant_override("separation", 6)
	izquierda.add_child(abajo)

	_diagrama = preload("res://scripts/ui/diagrama_rayos_2d.gd").new()
	_diagrama.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	_diagrama.size_flags_stretch_ratio = 2.0
	abajo.add_child(_diagrama)

	_plano_focal = preload("res://scripts/ui/plano_focal_2d.gd").new()
	_plano_focal.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	abajo.add_child(_plano_focal)

	# --- Columna derecha: panel de control ---
	_panel = preload("res://scripts/ui/panel_control.gd").new()
	_panel.custom_minimum_size = Vector2(320.0, 0.0)
	raiz.add_child(_panel)
	_panel.escena_cambiada.connect(_cargar_escena)
	_panel.parametro_cambiado.connect(_parametro_cambiado)
	_panel.exportar_json_solicitado.connect(_exportar_json)
	_panel.exportar_png_solicitado.connect(_exportar_png)

func _construir_escena_3d() -> void:
	var mundo := Node3D.new()
	mundo.name = "Mundo"
	_vista_3d.add_child(mundo)

	_visualizador = preload("res://scripts/ui/visualizador_3d.gd").new()
	mundo.add_child(_visualizador)

	_camara = preload("res://scripts/ui/camara_orbital.gd").new()
	_camara.current = true
	_camara.fov = 55.0
	_camara.near = 1.0
	_camara.far = 30000.0
	mundo.add_child(_camara)

	var luz := DirectionalLight3D.new()
	luz.rotation_degrees = Vector3(-45.0, -35.0, 0.0)
	luz.light_energy = 1.1
	luz.shadow_enabled = true
	mundo.add_child(luz)

	var entorno := WorldEnvironment.new()
	var env := Environment.new()
	env.background_mode = Environment.BG_COLOR
	env.background_color = Color(0.07, 0.09, 0.13)
	env.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
	env.ambient_light_color = Color(0.35, 0.4, 0.5)
	env.ambient_light_energy = 0.6
	env.tonemap_mode = Environment.TONE_MAPPER_FILMIC
	entorno.environment = env
	mundo.add_child(entorno)

# ---------------------------------------------------------------------------
# Lógica de escena
# ---------------------------------------------------------------------------

func _cargar_escena(indice: int) -> void:
	match indice:
		0:
			_banco = BancoOpticoScript.escena_lente_delgada()
			_panel.fijar_valor("distancia_objeto", 300.0)
			_panel.fijar_valor("focal", 120.0)
			_panel.fijar_valor("altura_objeto", 15.0)
			_panel.fijar_valor("apertura", 30.0)
		1:
			_banco = BancoOpticoScript.escena_microscopio()
			_panel.fijar_valor("distancia_objeto", 18.0)
			_panel.fijar_valor("focal", 12.0)
			_panel.fijar_valor("altura_objeto", 2.0)
			_panel.fijar_valor("apertura", 12.0)
		2:
			_banco = BancoOpticoScript.escena_lente_gruesa()
			_panel.fijar_valor("distancia_objeto", 400.0)
			_panel.fijar_valor("focal", 120.0)
			_panel.fijar_valor("altura_objeto", 20.0)
			_panel.fijar_valor("apertura", 30.0)
		3:
			_banco = BancoOpticoScript.escena_espejo()
			_panel.fijar_valor("distancia_objeto", 300.0)
			_panel.fijar_valor("focal", 150.0)
			_panel.fijar_valor("altura_objeto", 15.0)
			_panel.fijar_valor("apertura", 30.0)
	_actualizar()

func _parametro_cambiado(nombre: String, valor: float) -> void:
	if _banco == null:
		return
	match nombre:
		"distancia_objeto":
			_banco.distancia_objeto = valor
			var l = _banco.primera_lente()
			if l != null:
				var o = _banco.objeto()
				if o != null:
					o.posicion_x = l.posicion_x - valor
		"altura_objeto":
			_banco.altura_objeto = valor
		"focal":
			for e in _banco.elementos:
				if e.es_lente() and e.tipo == "LENTE_DELGADA":
					e.focal = valor
					break
		"apertura":
			for e in _banco.elementos:
				if e.es_lente():
					e.apertura_radio = valor
	_actualizar()

func _actualizar() -> void:
	if _banco == null:
		return
	# Trazado de los tres haces clásicos.
	var haz: Dictionary = _mediciones.trazar_desde_objeto(_banco)
	var segmentos := {}
	for clase in haz.keys():
		segmentos[clase] = haz[clase]
	_visualizador.actualizar(_banco, segmentos)
	_diagrama.actualizar(segmentos, _banco.elementos)

	# Sensor y manchas.
	var sensor = _banco.sensor()
	var lente = _banco.primera_lente()
	if sensor != null and lente != null:
		var tensor = SensorTensorScript.new(sensor.apertura_radio)
		var motor = MotorTrazadoScript.new()
		var origen := Vector3(_banco.posicion_objeto(), _banco.altura_objeto, 0.0)
		var dist: float = lente.posicion_x - origen.x
		if absf(dist) > 1e-9:
			for i in range(15):
				var frac: float = -1.0 + 2.0 * float(i) / 14.0
				var altura_lente: float = frac * lente.apertura_radio
				var m: float = (altura_lente - origen.y) / dist
				var r = preload("res://scripts/core/rayo_optico.gd").new(origen, Vector3(1.0, m, 0.0))
				var segs: Array = motor.trazar_rayo(r, _banco.elementos, "ORDINARIO")
				_impactar(segs, sensor.posicion_x, tensor)
			_plano_focal.actualizar(tensor.impactos, tensor.radio_rms(),
				tensor.radio_contencion(0.9), sensor.apertura_radio)

	# Mediciones y explicación.
	var comp: Dictionary = _mediciones.comparar_imagen(_banco)
	var lineas: Array = []
	lineas.append("[b]Escena:[/b] %s" % _banco.nombre_escena)
	lineas.append("s = %.1f mm · f = %.1f mm" % [comp["distancia_objeto"], _banco.primera_lente().focal_efectiva() if _banco.primera_lente() != null else NAN])
	lineas.append("Imagen teórica (ABCD): %.2f mm" % comp["imagen_teorica"])
	lineas.append("Imagen por trazado: %.2f mm" % comp["imagen_trazada"])
	if is_finite(comp["error_relativo"]):
		lineas.append("Error relativo: %.3f %%" % (comp["error_relativo"] * 100.0))
	_panel.mostrar_mediciones("\n".join(PackedStringArray(lineas)))
	_panel.mostrar_explicacion(_mediciones.explicacion(_banco))

func _impactar(segmentos: Array, x_sensor: float, tensor) -> void:
	for seg in segmentos:
		var x0: float = seg.origen.x
		var x1: float = seg.fin.x
		# Tolerancia frente al redondeo: los tramos terminan en el plano del sensor.
		if (x0 <= x_sensor + 1e-6 and x1 >= x_sensor - 1e-6) or (x1 <= x_sensor + 1e-6 and x0 >= x_sensor - 1e-6):
			if absf(x1 - x0) < 1e-12:
				continue
			var t: float = (x_sensor - x0) / (x1 - x0)
			tensor.registrar(seg.origen.lerp(seg.fin, clampf(t, 0.0, 1.0)))
			return

# ---------------------------------------------------------------------------
# Exportación
# ---------------------------------------------------------------------------

func _exportar_json() -> void:
	if _banco == null:
		return
	var comp: Dictionary = _mediciones.comparar_imagen(_banco)
	var ruta: String = "user://escena_optica.json"
	var absoluta: String = ProjectSettings.globalize_path(ruta)
	if _exportador.exportar_json(absoluta, _banco, comp):
		_panel.mostrar_mediciones("[color=green]JSON exportado en %s[/color]" % absoluta)

func _exportar_png() -> void:
	var ruta: String = ProjectSettings.globalize_path("user://vista_optica.png")
	if _exportador.exportar_captura(ruta, _vista_3d):
		_panel.mostrar_mediciones("[color=green]PNG exportado en %s[/color]" % ruta)
