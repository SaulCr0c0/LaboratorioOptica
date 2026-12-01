extends RefCounted
## Transformación window-viewport 2D: mapea coordenadas del mundo (mm) al canvas.
## Se usa en el diagrama de rayos 2D y en el plano focal.

var ventana_min: Vector2 = Vector2.ZERO
var ventana_max: Vector2 = Vector2.ONE
var viewport_min: Vector2 = Vector2.ZERO
var viewport_max: Vector2 = Vector2(800.0, 600.0)

func _init(p_ventana_min: Vector2 = Vector2(-300.0, -80.0), p_ventana_max: Vector2 = Vector2(500.0, 80.0),
		p_viewport_min: Vector2 = Vector2.ZERO, p_viewport_max: Vector2 = Vector2(800.0, 600.0)) -> void:
	ventana_min = p_ventana_min
	ventana_max = p_ventana_max
	viewport_min = p_viewport_min
	viewport_max = p_viewport_max

## Mundo → pantalla. El eje Y del mundo apunta arriba y el del canvas hacia abajo, se invierte.
func a_pantalla(punto: Vector2) -> Vector2:
	var esc := escala()
	var x: float = viewport_min.x + (punto.x - ventana_min.x) * esc.x
	var y: float = viewport_max.y - (punto.y - ventana_min.y) * esc.y
	return Vector2(x, y)

## Pantalla → mundo.
func a_mundo(punto: Vector2) -> Vector2:
	var esc := escala()
	var x: float = ventana_min.x + (punto.x - viewport_min.x) / esc.x
	var y: float = ventana_min.y + (viewport_max.y - punto.y) / esc.y
	return Vector2(x, y)

## Factor de escala (mm → px) por eje.
func escala() -> Vector2:
	var dx: float = (viewport_max.x - viewport_min.x) / maxf(1e-9, ventana_max.x - ventana_min.x)
	var dy: float = (viewport_max.y - viewport_min.y) / maxf(1e-9, ventana_max.y - ventana_min.y)
	return Vector2(dx, dy)

func reajustar_ventana(minimo: Vector2, maximo: Vector2) -> void:
	ventana_min = minimo
	ventana_max = maximo

func reajustar_viewport(minimo: Vector2, maximo: Vector2) -> void:
	viewport_min = minimo
	viewport_max = maximo

## Ajusta la ventana para que el aspecto del mundo coincida con el del viewport (sin deformar).
func ajustar_aspecto() -> void:
	var rel_mundo: float = (ventana_max.x - ventana_min.x) / maxf(1e-9, ventana_max.y - ventana_min.y)
	var rel_vp: float = (viewport_max.x - viewport_min.x) / maxf(1e-9, viewport_max.y - viewport_min.y)
	var centro: Vector2 = (ventana_min + ventana_max) * 0.5
	if rel_mundo > rel_vp:
		var alto: float = (ventana_max.x - ventana_min.x) / rel_vp
		ventana_min.y = centro.y - alto * 0.5
		ventana_max.y = centro.y + alto * 0.5
	else:
		var ancho: float = (ventana_max.y - ventana_min.y) * rel_vp
		ventana_min.x = centro.x - ancho * 0.5
		ventana_max.x = centro.x + ancho * 0.5
