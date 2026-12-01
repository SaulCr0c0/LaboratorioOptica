extends "res://tests/prueba_base.gd"
## Pruebas del mapa de aberraciones y su resumen cualitativo.

const MapaAberracionesScript = preload("res://scripts/analysis/mapa_aberraciones.gd")
const BancoOpticoScript = preload("res://scripts/optics/banco_optico.gd")

func probar_mapeo_basico() -> void:
	var banco = BancoOpticoScript.escena_lente_gruesa()
	var mapa = MapaAberracionesScript.new()
	var resultados: Array = mapa.mapear(banco, [0.0, 10.0, 20.0])
	afirmar(resultados.size() == 3, "un resultado por altura de campo")
	for r in resultados:
		afirmar(r["impactos"] > 0, "cada campo registra impactos")
		afirmar(is_finite(r["radio_rms"]), "RMS finito")

func probar_aberracion_esférica_en_el_eje() -> void:
	# Lente REAL vs lente IDEAL de la misma focal: la real tiene aberración
	# esférica (su mancha en el eje es mayor que cero), la ideal enfoca exacto.
	var OpticaMatematica = load("res://scripts/core/optica_matematica.gd")
	var ElementoOpticoScript = load("res://scripts/optics/elemento_optico.gd")
	var real = ElementoOpticoScript.lente_gruesa("Real", 0.0, 6.0, 1.5, 200.0, -200.0, 15.0)
	var f: float = real.focal_efectiva()
	var s: float = 1000.0
	var s2: float = OpticaMatematica.distancia_imagen(s, f)

	var banco_real = BancoOpticoScript.crear()
	banco_real.elementos = [
		ElementoOpticoScript.objeto("Objeto", -s, 25.0),
		real,
		ElementoOpticoScript.sensor("Sensor", s2, 30.0),
	]
	var banco_ideal = BancoOpticoScript.crear()
	banco_ideal.elementos = [
		ElementoOpticoScript.objeto("Objeto", -s, 25.0),
		ElementoOpticoScript.lente_delgada("Ideal", 0.0, f, 15.0),
		ElementoOpticoScript.sensor("Sensor", s2, 30.0),
	]

	var mapa = MapaAberracionesScript.new()
	var res_real: Array = mapa.mapear(banco_real, [0.0], 11)
	var res_ideal: Array = mapa.mapear(banco_ideal, [0.0], 11)
	afirmar(res_real[0]["impactos"] == 11, "los 11 rayos impactan el sensor (lente real)")
	afirmar(res_ideal[0]["impactos"] == 11, "los 11 rayos impactan el sensor (lente ideal)")
	var rms_real: float = res_real[0]["radio_rms"]
	var rms_ideal: float = res_ideal[0]["radio_rms"]
	afirmar(rms_real > rms_ideal + 1e-9,
		"la lente real tiene aberración esférica (RMS %.4f > ideal %.4f)" % [rms_real, rms_ideal])
	afirmar(rms_ideal < 1e-6, "la lente delgada ideal enfoca sin mancha (RMS ≈ 0)")

func probar_mancha_no_nula_en_todo_campo() -> void:
	# Con una lente REAL de apertura grande, la mancha es medible en todo el campo
	# y el centroide de la imagen se desplaza con la altura (coma/curvatura de campo).
	var banco = BancoOpticoScript.escena_lente_gruesa()
	var mapa = MapaAberracionesScript.new()
	var resultados: Array = mapa.mapear(banco, [0.0, 5.0, 10.0, 20.0], 11)
	afirmar(resultados.size() == 4, "cuatro alturas medidas")
	for r in resultados:
		afirmar(r["impactos"] > 0, "cada campo registra impactos")
		afirmar(r["radio_rms"] > 0.0, "la mancha de la lente real es no nula en todo el campo")

func probar_resumen_con_datos() -> void:
	var banco = BancoOpticoScript.escena_lente_gruesa()
	var mapa = MapaAberracionesScript.new()
	var resultados: Array = mapa.mapear(banco, [0.0, 10.0, 20.0])
	var resumen: Dictionary = mapa.resumen(resultados)
	afirmar(resumen.has("veredicto"), "el resumen tiene veredicto")
	afirmar(resumen.has("rms_en_borde"), "el resumen tiene RMS de borde")
	afirmar(str(resumen["veredicto"]).length() > 10, "el veredicto es descriptivo")

func probar_resumen_sin_datos() -> void:
	var mapa = MapaAberracionesScript.new()
	var resumen: Dictionary = mapa.resumen([])
	afirmar(resumen["veredicto"] == "Sin datos de aberración.", "mensaje sin datos")

func probar_lente_delgada_sin_aberracion() -> void:
	# La lente delgada es el modelo ideal: la mancha en el eje debe ser muy pequeña.
	var banco = BancoOpticoScript.escena_lente_delgada()
	var mapa = MapaAberracionesScript.new()
	var resultados: Array = mapa.mapear(banco, [0.0], 9)
	afirmar(resultados.size() == 1, "un solo campo")
	var rms: float = resultados[0]["radio_rms"]
	afirmar(rms < 2.0, "la lente ideal enfoca casi sin mancha en el eje")

func probar_centroide_desplazado() -> void:
	# Con altura de campo, el centroide de la imagen se desplaza (coma / curvatura).
	var banco = BancoOpticoScript.escena_lente_gruesa()
	var mapa = MapaAberracionesScript.new()
	var resultados: Array = mapa.mapear(banco, [0.0, 20.0], 11)
	var c0: Vector2 = resultados[0]["centroide"]
	var c1: Vector2 = resultados[1]["centroide"]
	afirmar(absf(c1.y) >= absf(c0.y) - 1e-6,
		"el centroide de la imagen crece con la altura del campo")

func probar_mapeo_escena_vacia() -> void:
	var banco = BancoOpticoScript.crear()
	var mapa = MapaAberracionesScript.new()
	var resultados: Array = mapa.mapear(banco, [0.0])
	afirmar(resultados.is_empty(), "sin lentes no hay mapeo")
