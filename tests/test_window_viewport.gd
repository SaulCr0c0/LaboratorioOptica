extends "res://tests/prueba_base.gd"
## Pruebas de la transformación window-viewport (mapeo mm → px para el diagrama 2D).

const WindowViewportScript = preload("res://scripts/core/window_viewport.gd")

func probar_mapeo_esquinas() -> void:
	var wv = WindowViewportScript.new(
		Vector2(-100.0, -50.0), Vector2(100.0, 50.0),
		Vector2.ZERO, Vector2(800.0, 400.0))
	var p: Vector2 = wv.a_pantalla(Vector2(-100.0, -50.0))
	afirmar_cerca(p.x, 0.0, 1e-6, "esquina inferior izquierda → x=0")
	afirmar_cerca(p.y, 400.0, 1e-6, "el Y del mundo se invierte (abajo del canvas)")
	var q: Vector2 = wv.a_pantalla(Vector2(100.0, 50.0))
	afirmar_cerca(q.x, 800.0, 1e-6, "esquina superior derecha → x=800")
	afirmar_cerca(q.y, 0.0, 1e-6, "esquina superior derecha → y=0")

func probar_inversion_y() -> void:
	# El eje Y del mundo apunta arriba; el del canvas, hacia abajo.
	var wv = WindowViewportScript.new(
		Vector2(0.0, 0.0), Vector2(100.0, 100.0),
		Vector2.ZERO, Vector2(100.0, 100.0))
	var arriba: Vector2 = wv.a_pantalla(Vector2(50.0, 100.0))
	var abajo: Vector2 = wv.a_pantalla(Vector2(50.0, 0.0))
	afirmar(arriba.y < abajo.y, "el mundo Y+ se dibuja hacia arriba del canvas")

func probar_ida_y_vuelta() -> void:
	var wv = WindowViewportScript.new(
		Vector2(-300.0, -80.0), Vector2(500.0, 80.0),
		Vector2(10.0, 20.0), Vector2(640.0, 480.0))
	var mundo := Vector2(123.4, -56.7)
	var pantalla: Vector2 = wv.a_pantalla(mundo)
	var vuelta: Vector2 = wv.a_mundo(pantalla)
	afirmar_cerca(vuelta.x, mundo.x, 1e-4, "ida y vuelta en X")
	afirmar_cerca(vuelta.y, mundo.y, 1e-4, "ida y vuelta en Y")

func probar_escala() -> void:
	var wv = WindowViewportScript.new(
		Vector2(0.0, 0.0), Vector2(100.0, 50.0),
		Vector2.ZERO, Vector2(200.0, 100.0))
	var esc: Vector2 = wv.escala()
	afirmar_cerca(esc.x, 2.0, 1e-9, "escala X = 2 px/mm")
	afirmar_cerca(esc.y, 2.0, 1e-9, "escala Y = 2 px/mm")

func probar_ajuste_aspecto() -> void:
	# La ventana debe estirarse para no deformar el dibujo.
	var wv = WindowViewportScript.new(
		Vector2(-100.0, -50.0), Vector2(100.0, 50.0),
		Vector2.ZERO, Vector2(800.0, 400.0))
	wv.ajustar_aspecto()
	var esc: Vector2 = wv.escala()
	afirmar_cerca(esc.x, esc.y, 1e-6, "tras ajustar, la escala es isotrópica")

func probar_reajuste() -> void:
	var wv = WindowViewportScript.new()
	wv.reajustar_ventana(Vector2(-10.0, -10.0), Vector2(10.0, 10.0))
	afirmar_cerca(wv.ventana_min.x, -10.0, 1e-9, "reajuste de ventana")
	var p: Vector2 = wv.a_pantalla(Vector2.ZERO)
	afirmar_cerca(p.x, (wv.viewport_max.x - wv.viewport_min.x) / 2.0, 1e-6,
		"el origen del mundo cae en el centro del viewport")
