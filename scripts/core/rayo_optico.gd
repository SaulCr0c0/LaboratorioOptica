extends RefCounted
## Rayo óptico: origen + dirección normalizada.
## Unidades del banco: milímetros (mm). El eje óptico es +X y la luz viaja hacia +X.

var origen: Vector3
var direccion: Vector3
var intensidad: float = 1.0

func _init(p_origen: Vector3 = Vector3.ZERO, p_direccion: Vector3 = Vector3.RIGHT, p_intensidad: float = 1.0) -> void:
	origen = p_origen
	if p_direccion.length_squared() > 0.0:
		direccion = p_direccion.normalized()
	else:
		direccion = Vector3.RIGHT
	intensidad = p_intensidad

## Punto a distancia t (mm) a lo largo del rayo.
func punto_en(t: float) -> Vector3:
	return origen + direccion * t

## Pendiente transversal respecto al eje óptico (m = dy/dx). Paraxial.
func pendiente() -> float:
	if absf(direccion.x) < 1e-12:
		return INF
	return direccion.y / direccion.x

## Altura radial del rayo respecto al eje óptico (distancia en YZ).
func altura_radial() -> float:
	return Vector2(origen.y, origen.z).length()

## Avanza el rayo hasta el punto dado (p. ej. tras una interacción).
func trasladar_a(punto: Vector3) -> void:
	origen = punto

func clonar() -> RefCounted:
	var r = load("res://scripts/core/rayo_optico.gd").new(origen, direccion, intensidad)
	return r

func es_valido() -> bool:
	return direccion.length_squared() > 0.0 and is_finite(direccion.x)
