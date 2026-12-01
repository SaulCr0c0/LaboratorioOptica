extends RefCounted
## Superficie cuádrica de intersección: esfera o plano.
##
## Convención de normales (importante): la normal GEOMÉTRICA apunta hacia afuera
## (lado del índice externo). "El rayo entra" ⇔ dot(direccion, normal_geom) < 0.
## Las funciones de refracción esperan la normal orientada CONTRA el rayo (I·N ≤ 0).

const TIPO_ESFERA := "ESFERA"
const TIPO_PLANO := "PLANO"

var tipo: String
## Esfera: centro. Plano: un punto del plano.
var centro: Vector3 = Vector3.ZERO
var radio: float = 0.0
## Solo para planos: normal geométrica explícica (los planos como cuádrica son degenerados).
var normal_explicita: Vector3 = Vector3.ZERO

func _init(p_tipo: String = TIPO_ESFERA, p_a: Vector3 = Vector3.ZERO, p_b: float = 0.0) -> void:
	tipo = p_tipo
	if tipo == TIPO_ESFERA:
		centro = p_a
		radio = p_b
	elif tipo == TIPO_PLANO:
		centro = p_a
		normal_explicita = Vector3(p_b, 0.0, 0.0) if p_b != 0.0 else Vector3.RIGHT
	else:
		push_error("Tipo de cuádrica desconocido: %s" % tipo)

## Crea un plano con normal explícita (el gradiente del plano degenerado se anula en la superficie).
static func crear_plano(punto: Vector3, normal: Vector3) -> RefCounted:
	var c = load("res://scripts/core/cuadrica.gd").new(TIPO_PLANO, punto, 0.0)
	c.normal_explicita = normal.normalized()
	return c

static func crear_esfera(centro: Vector3, radio: float) -> RefCounted:
	return load("res://scripts/core/cuadrica.gd").new(TIPO_ESFERA, centro, radio)

## Intersección rayo-superficie. Devuelve {} si no hay impacto en (t_min, t_max),
## o { "t": float, "punto": Vector3, "normal": Vector3 } con normal geométrica hacia afuera.
func intersectar(origen: Vector3, direccion: Vector3, t_min: float = 1e-4, t_max: float = INF) -> Dictionary:
	if tipo == TIPO_ESFERA:
		return _intersectar_esfera(origen, direccion, t_min, t_max)
	return _intersectar_plano(origen, direccion, t_min, t_max)

func _intersectar_esfera(origen: Vector3, direccion: Vector3, t_min: float, t_max: float) -> Dictionary:
	var oc: Vector3 = origen - centro
	var b: float = oc.dot(direccion)
	var c: float = oc.dot(oc) - radio * radio
	var disc: float = b * b - c
	if disc < 0.0:
		return {}
	var raiz: float = sqrt(disc)
	var t: float = -b - raiz
	if t < t_min:
		t = -b + raiz
	if t < t_min or t > t_max:
		return {}
	var punto: Vector3 = origen + direccion * t
	return { "t": t, "punto": punto, "normal": (punto - centro).normalized() }

func _intersectar_plano(origen: Vector3, direccion: Vector3, t_min: float, t_max: float) -> Dictionary:
	var denom: float = direccion.dot(normal_explicita)
	if absf(denom) < 1e-12:
		return {}
	var t: float = (centro - origen).dot(normal_explicita) / denom
	if t < t_min or t > t_max:
		return {}
	var punto: Vector3 = origen + direccion * t
	return { "t": t, "punto": punto, "normal": normal_explicita.normalized() }

## Normal geométrica (hacia afuera) en un punto de la superficie.
func normal_en(punto: Vector3) -> Vector3:
	if tipo == TIPO_ESFERA:
		return (punto - centro).normalized()
	return normal_explicita.normalized()

## ¿El rayo entra al medio contenido por la superficie? (dot(dir, N_geom) < 0)
static func es_entrada(direccion: Vector3, normal_geom: Vector3) -> bool:
	return direccion.dot(normal_geom) < 0.0

## Orienta la normal contra el rayo (requisito de refractar/reflejar: I·N ≤ 0).
static func normal_contra_rayo(direccion: Vector3, normal_geom: Vector3) -> Vector3:
	if direccion.dot(normal_geom) <= 0.0:
		return normal_geom
	return -normal_geom
