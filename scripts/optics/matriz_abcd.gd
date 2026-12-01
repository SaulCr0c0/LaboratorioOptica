extends RefCounted
## Matriz óptica ABCD (matricial de la óptica paraxial).
## Rayo = (y, α) con α = pendiente. Propagación: v' = M · v.

var a: float = 1.0
var b: float = 0.0
var c: float = 0.0
var d: float = 1.0

func _init(p_a: float = 1.0, p_b: float = 0.0, p_c: float = 0.0, p_d: float = 1.0) -> void:
	a = p_a; b = p_b; c = p_c; d = p_d

static func identidad() -> RefCounted:
	return load("res://scripts/optics/matriz_abcd.gd").new(1.0, 0.0, 0.0, 1.0)

## Traslación en aire a distancia t (mm).
static func traslacion(t: float) -> RefCounted:
	return load("res://scripts/optics/matriz_abcd.gd").new(1.0, t, 0.0, 1.0)

## Lente delgada de foco f (mm).
static func lente(f: float) -> RefCounted:
	return load("res://scripts/optics/matriz_abcd.gd").new(1.0, 0.0, -1.0 / f, 1.0)

## Interfaz refractante plana n1 → n2.
static func interfaz(n1: float, n2: float) -> RefCounted:
	return load("res://scripts/optics/matriz_abcd.gd").new(1.0, 0.0, 0.0, n1 / n2)

## Superficie esférica convexa de radio R (mm) n1 → n2.
static func superficie_esferica(R: float, n1: float, n2: float) -> RefCounted:
	return load("res://scripts/optics/matriz_abcd.gd").new(1.0, 0.0, (n1 - n2) / (R * n2), n1 / n2)

## Producto matricial this · otra (aplicar `otra` primero y `this` después).
func multiplicar(otra) -> RefCounted:
	var m = load("res://scripts/optics/matriz_abcd.gd").new(
		a * otra.a + b * otra.c,
		a * otra.b + b * otra.d,
		c * otra.a + d * otra.c,
		c * otra.b + d * otra.d)
	return m

## Aplica la matriz al rayo paraxial (y, pendiente).
func aplicar(y: float, pendiente: float) -> Vector2:
	return Vector2(a * y + b * pendiente, c * y + d * pendiente)

func determinante() -> float:
	return a * d - b * c

## Construye la matriz sistema de una cadena de elementos ópticos (lentes delgadas + traslaciones),
## tomando `posicion_x` como referencia y suponiendo aire entre elementos.
static func sistema_de_elementos(elementos: Array, x_referencia: float = 0.0) -> RefCounted:
	var m = load("res://scripts/optics/matriz_abcd.gd").identidad()
	var ordenados: Array = elementos.duplicate()
	ordenados.sort_custom(func(e1, e2): return e1.posicion_x < e2.posicion_x)
	var x_actual: float = x_referencia
	for e in ordenados:
		if not e.es_lente():
			continue
		var distancia: float = e.posicion_x - x_actual
		if absf(distancia) > 1e-9:
			m = m.multiplicar(load("res://scripts/optics/matriz_abcd.gd").traslacion(distancia))
		var f: float = e.focal_efectiva()
		if is_finite(f) and absf(f) > 1e-12:
			m = m.multiplicar(load("res://scripts/optics/matriz_abcd.gd").lente(f))
		x_actual = e.posicion_x
	return m

## Distancia imagen para objeto a distancia `s` antes de la primera lente del sistema:
## se resuelve B = 0 para la matriz total T(s')·M·T(s).
func distancia_imagen_para(s: float) -> float:
	var m_obj = load("res://scripts/optics/matriz_abcd.gd").traslacion(s)
	var total = multiplicar(m_obj)
	# Queremos P = T(s')·(M·T(s)) con B_P = 0. Como T(s')·N = (B_N + s'·D_N, …),
	# se cumple B_P = 0 ⇔ s' = −B_N / D_N.
	if absf(total.d) < 1e-12:
		return INF
	return -total.b / total.d

func _to_string() -> String:
	return "[%.4f %.4f; %.4f %.4f]" % [a, b, c, d]
