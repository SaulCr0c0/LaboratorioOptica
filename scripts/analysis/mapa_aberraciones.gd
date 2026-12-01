extends RefCounted
## Mapa de aberraciones: analiza el diagrama de manchas del sensor
## para distintas alturas de campo y clasifica las aberraciones principales.

const MotorTrazadoScript = preload("res://scripts/optics/motor_trazado.gd")
const SensorTensorScript = preload("res://scripts/analysis/sensor_tensor.gd")

## Traza haces para varias alturas de campo y devuelve, por cada una,
## el sensor con los impactos y sus métricas.
func mapear(banco, alturas: Array = [0.0, 5.0, 10.0, 15.0, 20.0], rayos_por_haz: int = 9) -> Array:
	var motor = MotorTrazadoScript.new()
	var resultados: Array = []
	var lente = banco.primera_lente()
	if lente == null:
		return resultados
	var x_sensor: float = NAN
	var s = banco.sensor()
	if s != null:
		x_sensor = s.posicion_x
	for h in alturas:
		var sensor = SensorTensorScript.new(lente.apertura_radio * 1.2)
		var origen: Vector3 = Vector3(banco.posicion_objeto(), h, 0.0)
		var dist: float = lente.posicion_x - origen.x
		if absf(dist) < 1e-9:
			continue
		# Abanico de rayos que cubre la apertura de la lente.
		var n: int = maxi(3, rayos_por_haz)
		for i in range(n):
			var frac: float = -1.0 + 2.0 * float(i) / float(n - 1)
			var altura_lente: float = frac * lente.apertura_radio
			var m: float = (altura_lente - origen.y) / dist
			var r = load("res://scripts/core/rayo_optico.gd").new(origen, Vector3(1.0, m, 0.0))
			var segmentos: Array = motor.trazar_rayo(r, banco.elementos, MotorTrazadoScript.CLASE_ORDINARIO)
			_impactar_sensor(segmentos, x_sensor, sensor)
		resultados.append({
			"altura_campo": h,
			"sensor": sensor,
			"radio_rms": sensor.radio_rms(),
			"centroide": sensor.centroide(),
			"radio_contencion_90": sensor.radio_contencion(0.9),
			"impactos": sensor.numero_impactos(),
		})
	return resultados

func _impactar_sensor(segmentos: Array, x_sensor: float, sensor) -> void:
	if not is_finite(x_sensor):
		return
	for seg in segmentos:
		var x0: float = seg.origen.x
		var x1: float = seg.fin.x
		# Tolerancia: los tramos terminan EXACTAMENTE en el plano del sensor y el
		# redondeo de punto flotante puede dejar x1 un ULP por debajo de x_sensor.
		if (x0 <= x_sensor + 1e-6 and x1 >= x_sensor - 1e-6) or (x1 <= x_sensor + 1e-6 and x0 >= x_sensor - 1e-6):
			if absf(x1 - x0) < 1e-12:
				continue
			var t: float = (x_sensor - x0) / (x1 - x0)
			var p: Vector3 = seg.origen.lerp(seg.fin, clampf(t, 0.0, 1.0))
			sensor.registrar(p)
			return

## Clasificación cualitativa a partir del mapeo (para la UI).
func resumen(resultados: Array) -> Dictionary:
	if resultados.is_empty():
		return { "veredicto": "Sin datos de aberración." }
	var rms_borde: float = resultados[resultados.size() - 1]["radio_rms"]
	var rms_centro: float = resultados[0]["radio_rms"]
	var desplazamiento: float = absf(resultados[resultados.size() - 1]["centroide"].y)
	var tipos: Array = []
	if rms_centro > 1e-6:
		tipos.append("aberración esférica (mancha no nula en el eje)")
	if desplazamiento > rms_borde * 0.5:
		tipos.append("coma / curvatura de campo (el centroide se desplaza con la altura)")
	if rms_borde > rms_centro * 3.0 and rms_centro < 1e-6:
		tipos.append("astigmatismo y aberración esférica fuera de eje")
	var veredicto: String
	if tipos.is_empty():
		veredicto = "El sistema está cerca del comportamiento paraxial ideal en el campo muestreado."
	else:
		veredicto = "Se observan: " + ", ".join(tipos) + "."
	return {
		"rms_en_eje": rms_centro,
		"rms_en_borde": rms_borde,
		"desplazamiento_centroide_borde": desplazamiento,
		"tipos": tipos,
		"veredicto": veredicto,
	}
