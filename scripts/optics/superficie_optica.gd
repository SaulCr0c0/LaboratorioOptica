extends RefCounted
## Superficie óptica individual (cara de una lente gruesa, espejo, etc.).

const CuadricaScript = preload("res://scripts/core/cuadrica.gd")

## Cuádrica de intersección (esfera o plano).
var cuadrica
var nombre: String = ""
## Índice de refracción del medio a la izquierda (−X) y a la derecha (+X).
var indice_izquierda: float = 1.0
var indice_derecha: float = 1.0

func _init() -> void:
	pass

## Crea una superficie esférica (centro y radio en mm).
static func crear_esfera(p_nombre: String, centro: Vector3, radio: float, n_izq: float, n_der: float) -> RefCounted:
	var s: RefCounted = load("res://scripts/optics/superficie_optica.gd").new()
	s.nombre = p_nombre
	s.cuadrica = CuadricaScript.crear_esfera(centro, absf(radio))
	s.indice_izquierda = n_izq
	s.indice_derecha = n_der
	return s

## Crea una superficie plana. NOTA: los planos como cuádrica son degenerados
## (el gradiente se anula en la superficie), por eso se guarda la normal explícita.
static func crear_plano(p_nombre: String, punto: Vector3, normal: Vector3, n_izq: float, n_der: float) -> RefCounted:
	var s: RefCounted = load("res://scripts/optics/superficie_optica.gd").new()
	s.nombre = p_nombre
	s.cuadrica = CuadricaScript.crear_plano(punto, normal)
	s.indice_izquierda = n_izq
	s.indice_derecha = n_der
	return s

## Normal geométrica (hacia afuera) en un punto de la superficie.
func normal_en(punto: Vector3) -> Vector3:
	return cuadrica.normal_en(punto)

func intersectar(origen: Vector3, direccion: Vector3, t_min: float = 1e-4, t_max: float = INF) -> Dictionary:
	return cuadrica.intersectar(origen, direccion, t_min, t_max)
