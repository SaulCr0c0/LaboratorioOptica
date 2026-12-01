extends Control
## Diagrama de rayos 2D window-viewport (plano XY del banco: X = eje óptico, Y = altura).
## El dibujo usa WindowViewport para mapear mm → px.

const WindowViewportScript = preload("res://scripts/core/window_viewport.gd")

var segmentos_por_clase: Dictionary = {}
var elementos: Array = []
var _wv = null

## Colores por clase de rayo (coherentes con la vista 3D).
var colores := {
	"PRINCIPAL": Color(1.0, 0.85, 0.2),
	"MARGINAL": Color(0.2, 0.9, 1.0),
	"ORDINARIO": Color(1.0, 0.45, 0.15),
}

func _ready() -> void:
	resized.connect(_reajustar)
	_reajustar()

func _reajustar() -> void:
	_wv = WindowViewportScript.new(
		Vector2(-400.0, -120.0), Vector2(600.0, 120.0),
		Vector2.ZERO, Vector2(maxf(1.0, size.x), maxf(1.0, size.y)))
	_wv.ajustar_aspecto()
	queue_redraw()

func actualizar(p_segmentos: Dictionary, p_elementos: Array) -> void:
	segmentos_por_clase = p_segmentos
	elementos = p_elementos
	_ajustar_ventana_automatica()
	queue_redraw()

func _ajustar_ventana_automatica() -> void:
	var min_x: float = -400.0
	var max_x: float = 600.0
	var min_y: float = -60.0
	var max_y: float = 60.0
	for e in elementos:
		min_x = minf(min_x, e.posicion_x - 40.0)
		max_x = maxf(max_x, e.posicion_x + 40.0)
		max_y = maxf(max_y, e.apertura_radio * 1.6)
	min_y = -max_y
	if _wv != null:
		_wv.reajustar_ventana(Vector2(min_x, min_y), Vector2(max_x, max_y))
		_wv.reajustar_viewport(Vector2.ZERO, Vector2(maxf(1.0, size.x), maxf(1.0, size.y)))
		_wv.ajustar_aspecto()

func _draw() -> void:
	if _wv == null:
		return
	# Fondo
	draw_rect(Rect2(Vector2.ZERO, size), Color(0.09, 0.1, 0.13))
	_dibujar_rejilla()
	_dibujar_eje_optico()
	_dibujar_elementos()
	_dibujar_rayos()
	_dibujar_leyenda()

func _dibujar_rejilla() -> void:
	var paso: float = 50.0
	var x: float = floor(_wv.ventana_min.x / paso) * paso
	while x <= _wv.ventana_max.x:
		var p0: Vector2 = _wv.a_pantalla(Vector2(x, _wv.ventana_min.y))
		var p1: Vector2 = _wv.a_pantalla(Vector2(x, _wv.ventana_max.y))
		draw_line(p0, p1, Color(1, 1, 1, 0.06))
		x += paso
	var y: float = floor(_wv.ventana_min.y / paso) * paso
	while y <= _wv.ventana_max.y:
		var p0: Vector2 = _wv.a_pantalla(Vector2(_wv.ventana_min.x, y))
		var p1: Vector2 = _wv.a_pantalla(Vector2(_wv.ventana_max.x, y))
		draw_line(p0, p1, Color(1, 1, 1, 0.06))
		y += paso

func _dibujar_eje_optico() -> void:
	var y0: Vector2 = _wv.a_pantalla(Vector2(_wv.ventana_min.x, 0.0))
	var y1: Vector2 = _wv.a_pantalla(Vector2(_wv.ventana_max.x, 0.0))
	draw_line(y0, y1, Color(0.4, 0.7, 1.0, 0.6), 1.5)

func _dibujar_elementos() -> void:
	for e in elementos:
		var x: float = e.posicion_x
		var arriba: Vector2 = _wv.a_pantalla(Vector2(x, e.apertura_radio))
		var abajo: Vector2 = _wv.a_pantalla(Vector2(x, -e.apertura_radio))
		var ancho: float = maxf(2.0, absf(_wv.escala().x) * 4.0)
		var color: Color
		match e.tipo:
			"LENTE_DELGADA", "LENTE_GRUESA":
				color = Color(0.55, 0.78, 1.0, 0.85)
			"ESPEJO":
				color = Color(0.85, 0.87, 0.9, 0.9)
			"DIAFRAGMA":
				color = Color(0.9, 0.5, 0.2, 0.9)
			"SENSOR":
				color = Color(0.95, 0.35, 0.3, 0.9)
			_:
				color = Color(1.0, 0.8, 0.35, 0.9)
		draw_line(arriba, abajo, color, ancho)
		# Curvatura simbólica para las lentes.
		if e.es_lente():
			var centro: Vector2 = _wv.a_pantalla(Vector2(x, 0.0))
			var r: float = absf(abajo.y - arriba.y) * 0.5
			draw_arc(centro, r, -PI / 2.0, PI / 2.0, 24, Color(color, 0.5), 1.5)

func _dibujar_rayos() -> void:
	for clase in segmentos_por_clase.keys():
		var color: Color = colores.get(clase, Color(0.9, 0.9, 0.9))
		for seg in segmentos_por_clase[clase]:
			var p0: Vector2 = _wv.a_pantalla(Vector2(seg.origen.x, seg.origen.y))
			var p1: Vector2 = _wv.a_pantalla(Vector2(seg.fin.x, seg.fin.y))
			draw_line(p0, p1, color, 1.6)

func _dibujar_leyenda() -> void:
	var i: int = 0
	for clase in colores.keys():
		var origen: Vector2 = Vector2(12.0, 14.0 + i * 18.0)
		draw_line(origen, origen + Vector2(22.0, 0.0), colores[clase], 3.0)
		draw_string(ThemeDB.fallback_font, origen + Vector2(28.0, 5.0), clase,
			HORIZONTAL_ALIGNMENT_LEFT, -1, 12, Color(0.85, 0.87, 0.9))
		i += 1
