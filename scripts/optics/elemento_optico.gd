extends RefCounted
## Elemento óptico del banco: lente delgada (modelo paraxial ideal),
## lente gruesa (2 superficies esféricas + grosor + índice), espejo, diafragma u objeto/sensor.
##
## Geometría: todo vive sobre el eje óptico +X; `posicion_x` es la posición en el banco (mm).
## Convención de normales: ver scripts/core/cuadrica.gd.

const RayoOpticoScript = preload("res://scripts/core/rayo_optico.gd")
const OpticaMatematica = preload("res://scripts/core/optica_matematica.gd")
const CuadricaScript = preload("res://scripts/core/cuadrica.gd")
const SuperficieOpticaScript = preload("res://scripts/optics/superficie_optica.gd")

const LENTE_DELGADA := "LENTE_DELGADA"
const LENTE_GRUESA := "LENTE_GRUESA"
const ESPEJO := "ESPEJO"
const DIAFRAGMA := "DIAFRAGMA"
const SENSOR := "SENSOR"
const OBJETO := "OBJETO"

var nombre: String = ""
var tipo: String = LENTE_DELGADA
var posicion_x: float = 0.0
## Radio de apertura (mm): todo rayo fuera de este radio se corta.
var apertura_radio: float = 25.0
## Foco (mm) para lente delgada.
var focal: float = 100.0
## Grosor (mm) e índice para lente gruesa.
var grosor: float = 6.0
var indice: float = 1.5
## Radios de curvatura (mm) de las caras izquierda/derecha de la lente gruesa.
var radio_izquierda: float = 60.0
var radio_derecha: float = -60.0
## Superficies (lente gruesa): [izquierda, derecha].
var superficies: Array = []
## Color sugerido para la visualización 3D (solo datos, la UI decide).
var color: Color = Color(0.55, 0.75, 1.0)

# ---------------------------------------------------------------------------
# Fábricas
# ---------------------------------------------------------------------------

static func lente_delgada(nombre: String, posicion_x: float, focal: float, apertura_radio: float = 25.0) -> RefCounted:
	var e: RefCounted = load("res://scripts/optics/elemento_optico.gd").new()
	e.nombre = nombre
	e.tipo = LENTE_DELGADA
	e.posicion_x = posicion_x
	e.focal = focal
	e.apertura_radio = apertura_radio
	e.color = Color(0.55, 0.78, 1.0)
	return e

## Lente gruesa biconvexa/plana simétrica por caras esféricas. `radio_izq` positivo = cara convexa hacia −X.
static func lente_gruesa(nombre: String, posicion_x: float, grosor: float, indice: float,
		radio_izq: float, radio_der: float, apertura_radio: float = 25.0) -> RefCounted:
	var e: RefCounted = load("res://scripts/optics/elemento_optico.gd").new()
	e.nombre = nombre
	e.tipo = LENTE_GRUESA
	e.posicion_x = posicion_x
	e.grosor = grosor
	e.indice = indice
	e.radio_izquierda = radio_izq
	e.radio_derecha = radio_der
	e.apertura_radio = apertura_radio
	e.color = Color(0.62, 0.85, 1.0)
	e._construir_superficies()
	return e

static func espejo(nombre: String, posicion_x: float, apertura_radio: float = 30.0) -> RefCounted:
	var e: RefCounted = load("res://scripts/optics/elemento_optico.gd").new()
	e.nombre = nombre
	e.tipo = ESPEJO
	e.posicion_x = posicion_x
	e.apertura_radio = apertura_radio
	e.color = Color(0.85, 0.87, 0.9)
	return e

static func diafragma(nombre: String, posicion_x: float, apertura_radio: float = 10.0) -> RefCounted:
	var e: RefCounted = load("res://scripts/optics/elemento_optico.gd").new()
	e.nombre = nombre
	e.tipo = DIAFRAGMA
	e.posicion_x = posicion_x
	e.apertura_radio = apertura_radio
	e.color = Color(0.25, 0.25, 0.28)
	return e

static func sensor(nombre: String, posicion_x: float, apertura_radio: float = 25.0) -> RefCounted:
	var e: RefCounted = load("res://scripts/optics/elemento_optico.gd").new()
	e.nombre = nombre
	e.tipo = SENSOR
	e.posicion_x = posicion_x
	e.apertura_radio = apertura_radio
	e.color = Color(0.9, 0.35, 0.3)
	return e

static func objeto(nombre: String, posicion_x: float, apertura_radio: float = 20.0) -> RefCounted:
	var e: RefCounted = load("res://scripts/optics/elemento_optico.gd").new()
	e.nombre = nombre
	e.tipo = OBJETO
	e.posicion_x = posicion_x
	e.apertura_radio = apertura_radio
	e.color = Color(0.95, 0.8, 0.35)
	return e

# ---------------------------------------------------------------------------

func _construir_superficies() -> void:
	# Caras esféricas cuyo vértice está en posicion_x ∓ grosor/2.
	# Centro de la esfera sobre el eje óptico: vértice + R (convención de signo óptica).
	var x_izq: float = posicion_x - grosor * 0.5
	var x_der: float = posicion_x + grosor * 0.5
	var s_izq = SuperficieOpticaScript.crear_esfera(
		nombre + "-cara1",
		Vector3(x_izq + radio_izquierda, 0.0, 0.0),
		absf(radio_izquierda),
		1.0, indice)
	var s_der = SuperficieOpticaScript.crear_esfera(
		nombre + "-cara2",
		Vector3(x_der + radio_derecha, 0.0, 0.0),
		absf(radio_derecha),
		indice, 1.0)
	superficies = [s_izq, s_der]

func es_transmisor() -> bool:
	return tipo != SENSOR and tipo != OBJETO and tipo != ESPEJO

## ¿El punto del plano del elemento está dentro de la apertura?
func dentro_de_apertura(punto: Vector3) -> bool:
	return Vector2(punto.y, punto.z).length() <= apertura_radio + 1e-9

## Aplica el elemento al rayo que llega hasta su plano en posicion_x y al punto de impacto.
## Devuelve el nuevo RayoOptico, o null si el rayo queda bloqueado (diafragma/borde).
func aplicar(rayo, punto: Vector3):
	match tipo:
		LENTE_DELGADA:
			return _aplicar_lente_delgada(rayo, punto)
		LENTE_GRUESA:
			return _aplicar_lente_gruesa(rayo, punto)
		ESPEJO:
			return _aplicar_espejo(rayo, punto)
		DIAFRAGMA:
			if not dentro_de_apertura(punto):
				return null
			# Atraviesa el diafragma: el rayo continúa desde el punto de impacto.
			return RayoOpticoScript.new(punto, rayo.direccion, rayo.intensidad)
		_:
			return null

func _aplicar_lente_delgada(rayo, punto: Vector3):
	# Modelo por pendientes: m' = m − y/f  (en 3D: desvío radial proporcional a la altura radial).
	var h: Vector3 = Vector3(0.0, punto.y, punto.z)
	var nueva_dir: Vector3 = Vector3(
		rayo.direccion.x,
		rayo.direccion.y - rayo.direccion.x * h.y / focal,
		rayo.direccion.z - rayo.direccion.x * h.z / focal)
	if nueva_dir.length_squared() < 1e-18:
		return null
	return RayoOpticoScript.new(punto, nueva_dir, rayo.intensidad)

func _aplicar_lente_gruesa(rayo, punto: Vector3):
	if not dentro_de_apertura(punto):
		return null
	var actual = RayoOpticoScript.new(rayo.origen, rayo.direccion, rayo.intensidad)
	for s in superficies:
		var impacto: Dictionary = s.intersectar(actual.origen, actual.direccion, 1e-4, INF)
		if impacto.is_empty():
			return null
		var p: Vector3 = impacto["punto"]
		if not dentro_de_apertura(p):
			return null
		var n_geom: Vector3 = impacto["normal"]
		var n_contra: Vector3 = CuadricaScript.normal_contra_rayo(actual.direccion, n_geom)
		# Los medios vienen dados por el lado (izquierda/derecha) que el rayo recorre:
		# si viaja hacia +X entra por el lado izquierdo (n1 = indice_izquierda);
		# si viaja hacia −X, recorre la superficie al revés.
		var n1: float = s.indice_izquierda if actual.direccion.x >= 0.0 else s.indice_derecha
		var n2: float = s.indice_derecha if actual.direccion.x >= 0.0 else s.indice_izquierda
		if OpticaMatematica.hay_tir(actual.direccion, n_contra, n1, n2):
			return null
		var nueva_dir: Vector3 = OpticaMatematica.refractar(actual.direccion, n_contra, n1, n2)
		if nueva_dir == Vector3.ZERO:
			return null
		actual = RayoOpticoScript.new(p, nueva_dir, actual.intensidad)
	return actual

func _aplicar_espejo(rayo, punto: Vector3):
	if not dentro_de_apertura(punto):
		return null
	var normal: Vector3 = Vector3(-1.0, 0.0, 0.0) if rayo.direccion.x > 0.0 else Vector3(1.0, 0.0, 0.0)
	var n_contra: Vector3 = CuadricaScript.normal_contra_rayo(rayo.direccion, normal)
	var nueva_dir: Vector3 = OpticaMatematica.reflexionar(rayo.direccion, n_contra)
	return RayoOpticoScript.new(punto, nueva_dir, rayo.intensidad)

## Foco efectivo (mm) del elemento. Para lente gruesa se usa la fórmula del fabricante de lentes.
func focal_efectiva() -> float:
	if tipo == LENTE_DELGADA:
		return focal
	if tipo == LENTE_GRUESA:
		var r1: float = radio_izquierda
		var r2: float = radio_derecha
		if absf(r1) < 1e-9 or absf(r2) < 1e-9:
			return INF
		var inv: float = (indice - 1.0) * (1.0 / r1 - 1.0 / r2 + ((indice - 1.0) * grosor) / (indice * r1 * r2))
		return INF if absf(inv) < 1e-12 else 1.0 / inv
	return INF

func es_lente() -> bool:
	return tipo == LENTE_DELGADA or tipo == LENTE_GRUESA

func _to_string() -> String:
	return "%s [%s] x=%.1f mm, f=%.1f mm" % [nombre, tipo, posicion_x, focal_efectiva()]
