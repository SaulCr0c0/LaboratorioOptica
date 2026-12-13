extends RefCounted
## Banco óptico: colección ordenada de elementos ópticos sobre el eje +X (mm).
## Construye las escenas predefinidas del laboratorio.

const ElementoOpticoScript = preload("res://scripts/optics/elemento_optico.gd")
const MotorTrazadoScript = preload("res://scripts/optics/motor_trazado.gd")
const MatrizABCDScript = preload("res://scripts/optics/matriz_abcd.gd")
const OpticaMatematica = preload("res://scripts/core/optica_matematica.gd")

var nombre_escena: String = ""
var descripcion: String = ""
var elementos: Array = []
## Altura del objeto (mm) sobre el eje óptico, para las escenas con objeto.
var altura_objeto: float = 15.0
var distancia_objeto: float = 300.0

static func crear() -> RefCounted:
	return load("res://scripts/optics/banco_optico.gd").new()

# ---------------------------------------------------------------------------
# Escenas predefinidas
# ---------------------------------------------------------------------------

## Escena clásica: objeto → lente delgada → pantalla. Verifica 1/f = 1/s + 1/s'.
static func escena_lente_delgada(f: float = 120.0, s: float = 300.0) -> RefCounted:
	var b = crear()
	b.nombre_escena = "Lente delgada + objeto"
	b.descripcion = "Objeto a %.0f mm de una lente delgada de f = %.0f mm. Imagen real en s' = fs/(s−f)." % [s, f]
	b.distancia_objeto = s
	b.altura_objeto = 15.0
	var s2: float = OpticaMatematica.distancia_imagen(s, f)
	b.elementos = [
		ElementoOpticoScript.objeto("Objeto", -s, 20.0),
		ElementoOpticoScript.lente_delgada("Lente L1", 0.0, f, 30.0),
		ElementoOpticoScript.sensor("Sensor", s2, 30.0),
	]
	return b

## Escena S3: microscopio compuesto de 3 lentes (objetivo + tubo + ocular + lente de proyección).
static func escena_microscopio() -> RefCounted:
	var b = crear()
	b.nombre_escena = "Microscopio compuesto (3 lentes)"
	b.descripcion = "Objetivo f=12 mm, lente de tubo f=60 mm y ocular f=25 mm. Aumento compuesto ≈ (−L/f_obj)·(−f_oc…)"
	b.distancia_objeto = 18.0
	b.altura_objeto = 2.0
	b.elementos = [
		ElementoOpticoScript.objeto("Objeto", -18.0, 6.0),
		ElementoOpticoScript.lente_delgada("Objetivo", 0.0, 12.0, 12.0),
		ElementoOpticoScript.lente_delgada("Lente de tubo", 90.0, 60.0, 15.0),
		ElementoOpticoScript.diafragma("Diafragma de campo", 120.0, 10.0),
		ElementoOpticoScript.lente_delgada("Ocular", 150.0, 25.0, 15.0),
		ElementoOpticoScript.sensor("Sensor", 210.0, 20.0),
	]
	return b

## Escena con lente gruesa real (dos superficies esféricas) para ver aberración.
static func escena_lente_gruesa() -> RefCounted:
	var b = crear()
	b.nombre_escena = "Lente gruesa + aberraciones"
	b.descripcion = "Lente biconvexa real (R=60 mm, n=1.5, grosor 6 mm): se comparan modelo paraxial y trazado real."
	b.distancia_objeto = 400.0
	b.altura_objeto = 20.0
	var lente = ElementoOpticoScript.lente_gruesa("Lente real", 0.0, 6.0, 1.5, 60.0, -60.0, 30.0)
	# Biconvexa simétrica: f ≈ R/(2(n−1)) corregido por el grosor (fabricante de lentes).
	var f_real: float = lente.focal_efectiva()
	b.elementos = [
		ElementoOpticoScript.objeto("Objeto", -400.0, 25.0),
		lente,
		ElementoOpticoScript.sensor("Sensor", OpticaMatematica.distancia_imagen(400.0, f_real), 30.0),
	]
	return b

## Escena con espejo cóncavo (modelo por foco) para demostrar reflexión.
static func escena_espejo() -> RefCounted:
	var b = crear()
	b.nombre_escena = "Espejo cóncavo"
	b.descripcion = "Objeto frente a un espejo reflectante: el rayo se refleja y forma imagen del mismo lado."
	b.distancia_objeto = 300.0
	b.altura_objeto = 15.0
	b.elementos = [
		ElementoOpticoScript.objeto("Objeto", -300.0, 20.0),
		ElementoOpticoScript.lente_delgada("Lente L1", 0.0, 150.0, 30.0),
		ElementoOpticoScript.espejo("Espejo", 250.0, 30.0),
	]
	return b

# ---------------------------------------------------------------------------

func agregar(elemento) -> void:
	elementos.append(elemento)

func ordenar() -> void:
	elementos.sort_custom(func(a, b): return a.posicion_x < b.posicion_x)

func elemento_por_nombre(n: String):
	for e in elementos:
		if e.nombre == n:
			return e
	return null

func primera_lente():
	for e in elementos:
		if e.es_lente():
			return e
	return null

func sensor():
	for e in elementos:
		if e.tipo == ElementoOpticoScript.SENSOR:
			return e
	return null

func objeto():
	for e in elementos:
		if e.tipo == ElementoOpticoScript.OBJETO:
			return e
	return null

## Posición del objeto (x) o, si no hay objeto, x = −distancia_objeto respecto a la primera lente.
func posicion_objeto() -> float:
	var o = objeto()
	if o != null:
		return o.posicion_x
	var l = primera_lente()
	return (l.posicion_x if l != null else 0.0) - distancia_objeto

## Distancia objeto s respecto a la primera lente.
func distancia_objeto_a_lente() -> float:
	var l = primera_lente()
	if l == null:
		return distancia_objeto
	return l.posicion_x - posicion_objeto()

## Distancia imagen teórica (paraxial) para la primera lente, medida desde ella.
## Si un espejo posterior queda entre la lente y la imagen, la imagen se pliega
## sobre él: x' = 2·x_espejo − x (el espejo del modelo es plano).
func distancia_imagen_teorica() -> float:
	var l = primera_lente()
	if l == null:
		return NAN
	var s2: float = OpticaMatematica.distancia_imagen(distancia_objeto_a_lente(), l.focal_efectiva())
	if not is_finite(s2):
		return s2
	var x_imagen: float = l.posicion_x + s2
	for e in elementos:
		if e.tipo == ElementoOpticoScript.ESPEJO and e.posicion_x < x_imagen:
			x_imagen = 2.0 * e.posicion_x - x_imagen
	return x_imagen - l.posicion_x

## Matriz ABCD completa desde el objeto hasta `x_fin`.
func matriz_sistema(x_fin: float = INF) -> RefCounted:
	var m = MatrizABCDScript.identidad()
	var ordenados: Array = elementos.duplicate()
	ordenados.sort_custom(func(a, b): return a.posicion_x < b.posicion_x)
	var x_actual: float = posicion_objeto()
	for e in ordenados:
		if e.posicion_x < x_actual:
			continue
		if not e.es_lente():
			continue
		var distancia: float = e.posicion_x - x_actual
		if absf(distancia) > 1e-9:
			m = m.multiplicar(MatrizABCDScript.traslacion(distancia))
		var f: float = e.focal_efectiva()
		if is_finite(f) and absf(f) > 1e-12:
			m = m.multiplicar(MatrizABCDScript.lente(f))
		x_actual = e.posicion_x
	if is_finite(x_fin) and x_fin > x_actual:
		m = m.multiplicar(MatrizABCDScript.traslacion(x_fin - x_actual))
	return m

func _to_string() -> String:
	return "Banco «%s» con %d elementos" % [nombre_escena, elementos.size()]
