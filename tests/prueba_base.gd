extends RefCounted
## Micro-framework de pruebas para el Laboratorio de Óptica (sin dependencias externas).
## Cada prueba se define como una clase que extiende PruebaBase y declara
## métodos `probar_*`. El runner (tests/ejecutar_pruebas.gd) los descubre y ejecuta.

var _afirmaciones: int = 0
var _fallos: Array = []
var _actual: String = ""

func iniciar(prueba: String) -> void:
	_actual = prueba

## Afirmación booleana básica.
func afirmar(condicion: bool, mensaje: String) -> void:
	_afirmaciones += 1
	if not condicion:
		_fallos.append("%s → %s" % [_actual, mensaje])

## Compara flotantes con tolerancia.
func afirmar_cerca(valor: float, esperado: float, tolerancia: float, mensaje: String) -> void:
	_afirmaciones += 1
	var dif: float = absf(valor - esperado)
	if is_nan(valor) or dif > tolerancia:
		_fallos.append("%s → %s (esperado %.6f ± %.6f, obtenido %.6f)" % [_actual, mensaje, esperado, tolerancia, valor])

## Compara vectores con tolerancia.
func afirmar_vec_cerca(v: Vector3, esperado: Vector3, tolerancia: float, mensaje: String) -> void:
	_afirmaciones += 1
	var dif: float = v.distance_to(esperado)
	if dif > tolerancia:
		_fallos.append("%s → %s (esperado %s, obtenido %s, dif %.6f)" % [_actual, mensaje, esperado, v, dif])

func afirmar_igual_texto(valor, esperado, mensaje: String) -> void:
	_afirmaciones += 1
	if str(valor) != str(esperado):
		_fallos.append("%s → %s (esperado «%s», obtenido «%s»)" % [_actual, mensaje, esperado, valor])

func afirmar_nulo(valor, mensaje: String) -> void:
	_afirmaciones += 1
	if valor != null:
		_fallos.append("%s → %s (se esperaba null)" % [_actual, mensaje])

func afirmar_no_nulo(valor, mensaje: String) -> void:
	_afirmaciones += 1
	if valor == null:
		_fallos.append("%s → %s (no se esperaba null)" % [_actual, mensaje])

## Ejecuta todos los métodos `probar_*` de la instancia.
func ejecutar() -> Dictionary:
	for metodo in get_method_list():
		var nombre: String = metodo["name"]
		if nombre.begins_with("probar_"):
			_actual = nombre
			call(nombre)
	return { "afirmaciones": _afirmaciones, "fallos": _fallos }

func total_afirmaciones() -> int:
	return _afirmaciones

func fallos() -> Array:
	return _fallos
