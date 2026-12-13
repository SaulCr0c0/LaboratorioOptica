extends RefCounted
## Motor de trazado de rayos: propaga rayos por una cadena de ElementoOptico
## y devuelve los SegmentoTrazado para dibujarlos (2D/3D) y analizarlos.

const RayoOpticoScript = preload("res://scripts/core/rayo_optico.gd")
const SegmentoTrazadoScript = preload("res://scripts/optics/segmento_trazado.gd")

## Clases de rayo para el diagrama (colores distintos en la UI).
const CLASE_PRINCIPAL := "PRINCIPAL"   # pasa por el centro óptico (altura 0 en la lente)
const CLASE_MARGINAL := "MARGINAL"     # toca el borde de la apertura
const CLASE_ORDINARIO := "ORDINARIO"   # cualquier otro

## Número máximo de interacciones por rayo (seguridad contra bucles).
var max_interacciones: int = 32
## Si es true, los rayos que chocan un diafragma/borde se cortan (no hay rebote).
var cortar_en_obstaculo: bool = true

## Traza un rayo a través de `elementos` (ordenados por posicion_x creciente).
## Devuelve Array de SegmentoTrazado, incluyendo el tramo inicial desde el origen.
func trazar_rayo(rayo, elementos: Array, clase: String = CLASE_ORDINARIO) -> Array:
	var segmentos: Array = []
	var actual = rayo
	var ordenados: Array = elementos.duplicate()
	ordenados.sort_custom(func(a, b): return a.posicion_x < b.posicion_x)

	for _i in range(max_interacciones):
		var objetivo = _siguiente_elemento(actual, ordenados)
		if objetivo == null:
			# Tramo final hasta el infinito (se corta para dibujo).
			var fin_inf: Vector3 = actual.origen + actual.direccion * 10000.0
			segmentos.append(SegmentoTrazadoScript.crear(actual.origen, fin_inf, clase))
			break
		var impacto: Dictionary = _intersectar_elemento(actual, objetivo)
		if impacto.is_empty():
			# No alcanza el plano del elemento (apunta hacia otro lado): tramo de fuga.
			var fin_fuga: Vector3 = actual.origen + actual.direccion * 5000.0
			segmentos.append(SegmentoTrazadoScript.crear(actual.origen, fin_fuga, clase))
			break
		var punto: Vector3 = impacto["punto"]
		segmentos.append(SegmentoTrazadoScript.crear(actual.origen, punto, clase))
		if impacto.get("bloqueado", false):
			# El rayo llegó al plano del elemento pero fuera de su apertura:
			# lo corta la montura/diafragma (físicamente choca con el soporte).
			break

		var siguiente = objetivo.aplicar(actual, punto)
		if siguiente == null:
			# Bloqueado (diafragma, borde de apertura o TIR): fin del camino.
			break
		actual = siguiente
	return segmentos

## Traza un abanico de rayos desde un punto objeto (en el plano y = altura, z = 0)
## con distintas pendientes, devolviendo un Array de { "rayo": RayoOptico, "clase": String, "segmentos": Array }.
func trazar_abanico(origen: Vector3, pendientes: Array, elementos: Array) -> Array:
	var resultados: Array = []
	for p in pendientes:
		var dir: Vector3 = Vector3(1.0, float(p), 0.0).normalized()
		var r = RayoOpticoScript.new(origen, dir)
		var clase: String = CLASE_ORDINARIO
		resultados.append({ "rayo": r, "clase": clase, "segmentos": trazar_rayo(r, elementos, clase) })
	return resultados

## Traza los tres rayos canónicos desde un punto objeto: principal, marginal y ordinario.
func trazar_haces_clasicos(origen: Vector3, elementos: Array, apertura: float = 20.0) -> Dictionary:
	var salida := {}
	var lente = _primera_lente(elementos)
	if lente == null:
		return salida
	var x_lente: float = lente.posicion_x
	var dist: float = x_lente - origen.x
	if absf(dist) < 1e-9:
		return salida

	# PRINCIPAL: pasa por el centro óptico (altura 0 en la lente).
	var m_principal: float = -origen.y / dist
	salida[CLASE_PRINCIPAL] = _trazar_con_pendiente(origen, m_principal, elementos, CLASE_PRINCIPAL)

	# MARGINAL: toca el borde de la apertura (altura +apertura en la lente).
	var m_marginal: float = (apertura - origen.y) / dist
	salida[CLASE_MARGINAL] = _trazar_con_pendiente(origen, m_marginal, elementos, CLASE_MARGINAL)

	# ORDINARIO: altura intermedia en la lente.
	var m_ordinario: float = (apertura * 0.5 - origen.y) / dist
	salida[CLASE_ORDINARIO] = _trazar_con_pendiente(origen, m_ordinario, elementos, CLASE_ORDINARIO)
	return salida

func _trazar_con_pendiente(origen: Vector3, m: float, elementos: Array, clase: String) -> Array:
	var dir: Vector3 = Vector3(1.0, m, 0.0).normalized()
	var r = RayoOpticoScript.new(origen, dir)
	return trazar_rayo(r, elementos, clase)

## Devuelve el primer elemento (lente o espejo) de la cadena, o null.
func _primera_lente(elementos: Array):
	for e in elementos:
		if e.es_lente():
			return e
	return null

## ¿Hacia dónde sigue el rayo? El siguiente elemento cuyo plano está por delante.
func _siguiente_elemento(rayo, elementos: Array):
	for e in elementos:
		if rayo.direccion.x > 0.0 and e.posicion_x > rayo.origen.x + 1e-6:
			return e
		if rayo.direccion.x < 0.0 and e.posicion_x < rayo.origen.x - 1e-6:
			return e
	return null

## Intersección del rayo con el plano del elemento (x = posicion_x).
## Devuelve {} si el rayo no alcanza el plano, o { punto, bloqueado } si lo alcanza
## (bloqueado = true cuando impacta fuera de la apertura y la montura lo corta).
func _intersectar_elemento(rayo, elemento) -> Dictionary:
	if absf(rayo.direccion.x) < 1e-12:
		return {}
	var t: float = (elemento.posicion_x - rayo.origen.x) / rayo.direccion.x
	if t <= 1e-6:
		return {}
	var punto: Vector3 = rayo.punto_en(t)
	return { "t": t, "punto": punto, "bloqueado": not elemento.dentro_de_apertura(punto) }

## Punto de cruce del eje óptico por el rayo (útil para localizar la imagen):
## primer cruce estrictamente posterior al origen del rayo, en todo su recorrido.
## Devuelve NAN si el rayo no vuelve a cruzar el eje.
func cruce_eje(segmentos: Array) -> float:
	for seg in segmentos:
		var y0: float = seg.origen.y
		var y1: float = seg.fin.y
		if absf(y1 - y0) < 1e-12:
			continue
		var alfa: float = -y0 / (y1 - y0)
		# alfa > 0 descarta el falso cruce de un rayo que nace sobre el eje (y0 = 0):
		# salir del eje no es cruzarlo.
		if alfa > 1e-9 and alfa <= 1.0 + 1e-9:
			return lerp(seg.origen.x, seg.fin.x, clampf(alfa, 0.0, 1.0))
	return NAN
