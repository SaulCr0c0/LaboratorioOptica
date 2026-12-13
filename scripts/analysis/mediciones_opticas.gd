extends RefCounted
## Mediciones ópticas: compara el modelo matricial ABCD (paraxial) con el
## trazado real de rayos para una escena dada.

const MotorTrazadoScript = preload("res://scripts/optics/motor_trazado.gd")
const OpticaMatematica = preload("res://scripts/core/optica_matematica.gd")

## Traza el abanico de rayos desde la punta del objeto y devuelve
## { "principal": Array, "marginal": Array, "ordinario": Array, "cruces": Dictionary }.
func trazar_desde_objeto(banco, altura: float = NAN) -> Dictionary:
	var motor = MotorTrazadoScript.new()
	var h: float = banco.altura_objeto if is_nan(altura) else altura
	var origen: Vector3 = Vector3(banco.posicion_objeto(), h, 0.0)
	var lente = banco.primera_lente()
	if lente == null:
		return {}
	var apertura: float = lente.apertura_radio
	var dist: float = lente.posicion_x - origen.x
	if absf(dist) < 1e-9:
		return {}
	var haz := {}
	for clase in [MotorTrazadoScript.CLASE_PRINCIPAL, MotorTrazadoScript.CLASE_MARGINAL, MotorTrazadoScript.CLASE_ORDINARIO]:
		var altura_lente: float = 0.0
		match clase:
			MotorTrazadoScript.CLASE_PRINCIPAL: altura_lente = 0.0
			MotorTrazadoScript.CLASE_MARGINAL: altura_lente = apertura
			_: altura_lente = apertura * 0.5
		var m: float = (altura_lente - origen.y) / dist
		var r = load("res://scripts/core/rayo_optico.gd").new(origen, Vector3(1.0, m, 0.0))
		haz[clase] = motor.trazar_rayo(r, banco.elementos, clase)
	return haz

## Distancia imagen medida por trazado: cruce del eje óptico del haz trazado
## desde el eje (se prefiere el rayo MARGINAL; si la apertura lo recorta,
## sirve el primer cruce disponible de otro haz).
func distancia_imagen_trazada(banco) -> float:
	var haz: Dictionary = trazar_desde_objeto(banco, 0.0)
	if haz.is_empty():
		return NAN
	# Con altura 0 todos los haces nacen sobre el eje; solo cuentan sus cruces posteriores.
	var motor = MotorTrazadoScript.new()
	for clase in haz:
		var cruce: float = motor.cruce_eje(haz[clase])
		if not is_nan(cruce):
			return cruce - banco.primera_lente().posicion_x
	return NAN

## Comparación matricial vs trazado para la distancia imagen.
func comparar_imagen(banco) -> Dictionary:
	var s: float = banco.distancia_objeto_a_lente()
	var teorica: float = banco.distancia_imagen_teorica()
	var trazada: float = distancia_imagen_trazada(banco)
	var error_abs: float = absf(teorica - trazada) if is_finite(teorica) and is_finite(trazada) else NAN
	var error_rel: float = error_abs / absf(teorica) if is_finite(error_abs) and absf(teorica) > 1e-9 else NAN
	return {
		"distancia_objeto": s,
		"imagen_teorica": teorica,
		"imagen_trazada": trazada,
		"error_absoluto": error_abs,
		"error_relativo": error_rel,
	}

## Aumento lateral medido: altura de la imagen (cruce del rayo principal en el sensor) / altura objeto.
func aumento_lateral(banco, altura_objeto: float = NAN) -> float:
	var h: float = banco.altura_objeto if is_nan(altura_objeto) else altura_objeto
	if absf(h) < 1e-12:
		return NAN
	var haz: Dictionary = trazar_desde_objeto(banco, h)
	if haz.is_empty() or not haz.has(MotorTrazadoScript.CLASE_PRINCIPAL):
		return NAN
	var segmentos: Array = haz[MotorTrazadoScript.CLASE_PRINCIPAL]
	if segmentos.is_empty():
		return NAN
	var s: float = banco.distancia_imagen_teorica()
	if not is_finite(s):
		return NAN
	var x_imagen: float = banco.primera_lente().posicion_x + s
	for seg in segmentos:
		if (seg.origen.x <= x_imagen and seg.fin.x >= x_imagen) or (seg.fin.x <= x_imagen and seg.origen.x >= x_imagen):
			var t: float = (x_imagen - seg.origen.x) / maxf(1e-12, seg.fin.x - seg.origen.x) if seg.fin.x != seg.origen.x else 0.0
			var y: float = lerp(seg.origen.y, seg.fin.y, clampf(t, 0.0, 1.0))
			return y / h
	return NAN

## Pasos explicativos del trazado (para el panel «Explicación paso a paso»).
func explicacion(banco) -> Array:
	var lineas: Array = []
	var s: float = banco.distancia_objeto_a_lente()
	var lente = banco.primera_lente()
	if lente == null:
		return ["La escena no tiene lentes: no hay formación de imagen."]
	var f: float = lente.focal_efectiva()
	lineas.append("1) Objeto a s = %.1f mm de la lente «%s» (f = %.1f mm)." % [s, lente.nombre, f])
	lineas.append("2) Modelo paraxial (ABCD): 1/f = 1/s + 1/s' → s' = %.2f mm." % OpticaMatematica.distancia_imagen(s, f))
	var teorica: float = banco.distancia_imagen_teorica()
	lineas.append("3) Trazado real: el rayo MARGINAL dobla m' = m − y/f en la lente y converge hacia el eje.")
	var med: Dictionary = comparar_imagen(banco)
	if is_finite(med["imagen_trazada"]):
		var err_txt: String = ""
		if is_finite(med["error_relativo"]):
			err_txt = " (error vs teoría: %.3f %%)" % (med["error_relativo"] * 100.0)
		lineas.append("4) Imagen medida por trazado: s' = %.2f mm%s." % [med["imagen_trazada"], err_txt])
	if is_finite(teorica):
		lineas.append("5) Aumento lateral m = −s'/s = %.3f (inverso y de la misma naturaleza que la imagen)." % OpticaMatematica.aumento_lateral(s, teorica))
	return lineas
