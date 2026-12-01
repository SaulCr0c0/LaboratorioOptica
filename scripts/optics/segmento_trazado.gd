extends RefCounted
## Segmento de rayo trazado (tramo recto entre dos interacciones).

var origen: Vector3 = Vector3.ZERO
var fin: Vector3 = Vector3.ZERO
var clase: String = "ORDINARIO"

static func crear(p_origen: Vector3, p_fin: Vector3, p_clase: String = "ORDINARIO") -> RefCounted:
	var s: RefCounted = load("res://scripts/optics/segmento_trazado.gd").new()
	s.origen = p_origen
	s.fin = p_fin
	s.clase = p_clase
	return s

func longitud() -> float:
	return origen.distance_to(fin)

func direccion() -> Vector3:
	return (fin - origen).normalized()

func punto_medio() -> Vector3:
	return (origen + fin) * 0.5

func _to_string() -> String:
	return "Segmento(%s → %s, %s)" % [origen, fin, clase]
