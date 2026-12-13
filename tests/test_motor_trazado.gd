extends "res://tests/prueba_base.gd"
## Pruebas del motor de trazado: segmentos, bloqueos, diafragmas y espejos.

const MotorTrazadoScript = preload("res://scripts/optics/motor_trazado.gd")
const RayoOpticoScript = preload("res://scripts/core/rayo_optico.gd")
const ElementoOpticoScript = preload("res://scripts/optics/elemento_optico.gd")

func probar_tramo_inicial() -> void:
	# Sin elementos, el rayo produce un único tramo de fuga.
	var motor = MotorTrazadoScript.new()
	var segs: Array = motor.trazar_rayo(RayoOpticoScript.new(Vector3.ZERO, Vector3(1.0, 0.1, 0.0)), [])
	afirmar(segs.size() == 1, "sin elementos: 1 tramo")
	afirmar(segs[0].clase == "ORDINARIO", "clase por defecto ORDINARIO")

func probar_cadenas_de_segmentos() -> void:
	# Objeto → lente → sensor: los segmentos deben encadenarse sin huecos.
	var lente = ElementoOpticoScript.lente_delgada("L1", 0.0, 100.0, 30.0)
	var sensor = ElementoOpticoScript.sensor("S1", 150.0, 30.0)
	var motor = MotorTrazadoScript.new()
	var r = RayoOpticoScript.new(Vector3(-300.0, 15.0, 0.0), Vector3(1.0, -0.03, 0.0))
	var segs: Array = motor.trazar_rayo(r, [lente, sensor])
	afirmar(segs.size() == 2, "2 tramos: objeto→lente y lente→sensor")
	for i in range(1, segs.size()):
		afirmar_vec_cerca(segs[i].origen, segs[i - 1].fin, 1e-6, "los segmentos se encadenan")

func probar_clasificacion_rayos() -> void:
	var lente = ElementoOpticoScript.lente_delgada("L1", 0.0, 100.0, 30.0)
	var motor = MotorTrazadoScript.new()
	var haz: Dictionary = motor.trazar_haces_clasicos(Vector3(-300.0, 15.0, 0.0), [lente], 30.0)
	afirmar(haz.has("PRINCIPAL"), "hay rayo principal")
	afirmar(haz.has("MARGINAL"), "hay rayo marginal")
	afirmar(haz.has("ORDINARIO"), "hay rayo ordinario")
	# El principal debe pasar por el centro óptico (altura ≈ 0 en la lente).
	var segs_p: Array = haz["PRINCIPAL"]
	var altura_lente: float = INF
	for seg in segs_p:
		if seg.origen.x <= 0.0 and seg.fin.x >= 0.0:
			var t: float = (0.0 - seg.origen.x) / (seg.fin.x - seg.origen.x)
			altura_lente = absf(lerp(seg.origen.y, seg.fin.y, t))
	afirmar_cerca(altura_lente, 0.0, 1e-6, "el rayo principal pasa por el centro óptico")

func probar_diafragma_bloquea() -> void:
	# Un diafragma estrecho debe cortar los rayos altos.
	var diafragma = ElementoOpticoScript.diafragma("D1", 50.0, 5.0)
	var motor = MotorTrazadoScript.new()
	var r_alto = RayoOpticoScript.new(Vector3.ZERO, Vector3(1.0, 0.3, 0.0))
	var segs: Array = motor.trazar_rayo(r_alto, [diafragma])
	afirmar(segs.size() == 1, "el rayo alto se corta en el diafragma")
	afirmar(segs[0].fin.x <= 50.0 + 1e-6, "el tramo termina en el plano del diafragma")
	# El rayo bajo lo atraviesa.
	var r_bajo = RayoOpticoScript.new(Vector3.ZERO, Vector3(1.0, 0.02, 0.0))
	var segs2: Array = motor.trazar_rayo(r_bajo, [diafragma])
	afirmar(segs2.size() == 2, "el rayo bajo atraviesa el diafragma")

func probar_espejo_refleja() -> void:
	var espejo = ElementoOpticoScript.espejo("E1", 100.0, 30.0)
	var motor = MotorTrazadoScript.new()
	var r = RayoOpticoScript.new(Vector3.ZERO, Vector3(1.0, 0.0, 0.0))
	var segs: Array = motor.trazar_rayo(r, [espejo])
	afirmar(segs.size() >= 2, "el espejo genera tramo de ida y de vuelta")
	var ult = segs[segs.size() - 1]
	afirmar(ult.fin.x < ult.origen.x, "tras reflejar, el rayo viaja hacia −X")

func probar_bloqueo_por_apertura() -> void:
	# Rayo fuera de la apertura de la lente: se corta al no alcanzarla.
	var lente = ElementoOpticoScript.lente_delgada("L1", 0.0, 100.0, 10.0)
	var motor = MotorTrazadoScript.new()
	var r = RayoOpticoScript.new(Vector3(-100.0, 0.0, 0.0), Vector3(1.0, 0.5, 0.0))
	var segs: Array = motor.trazar_rayo(r, [lente])
	# Llega a x=0 con y=50 > 10 ⇒ fuera de apertura.
	afirmar(segs.size() == 1, "el rayo no alcanza la lente (fuera de apertura)")

func probar_cruce_eje() -> void:
	var motor = MotorTrazadoScript.new()
	var segs: Array = [
		load("res://scripts/optics/segmento_trazado.gd").crear(Vector3(0.0, 10.0, 0.0), Vector3(100.0, -10.0, 0.0)),
	]
	var cruce: float = motor.cruce_eje(segs)
	afirmar_cerca(cruce, 50.0, 1e-6, "el rayo cruza el eje en x=50")

func probar_cruce_eje_desde_el_eje() -> void:
	# Regresión: un rayo que nace SOBRE el eje no debe confundir su origen
	# con un cruce (antes devolvía la posición del objeto, x = −400 mm).
	var motor = MotorTrazadoScript.new()
	var seg: Array = [
		load("res://scripts/optics/segmento_trazado.gd").crear(Vector3(0.0, 0.0, 0.0), Vector3(10.0, 10.0, 0.0)),
	]
	afirmar(is_nan(motor.cruce_eje(seg)), "salir del eje no es un cruce")
	var segs2: Array = [
		load("res://scripts/optics/segmento_trazado.gd").crear(Vector3(0.0, 0.0, 0.0), Vector3(10.0, 10.0, 0.0)),
		load("res://scripts/optics/segmento_trazado.gd").crear(Vector3(10.0, 10.0, 0.0), Vector3(30.0, -10.0, 0.0)),
	]
	afirmar_cerca(motor.cruce_eje(segs2), 20.0, 1e-6, "el cruce real está en x=20")

func probar_seguridad_max_interacciones() -> void:
	# Un espejo que devuelve el rayo hacia otro espejo no debe colgar el motor.
	var e1 = ElementoOpticoScript.espejo("E1", 100.0, 30.0)
	var e2 = ElementoOpticoScript.espejo("E2", -100.0, 30.0)
	var motor = MotorTrazadoScript.new()
	motor.max_interacciones = 16
	var r = RayoOpticoScript.new(Vector3.ZERO, Vector3(1.0, 0.0, 0.0))
	var segs: Array = motor.trazar_rayo(r, [e1, e2])
	afirmar(segs.size() <= motor.max_interacciones + 1, "respeta el máximo de interacciones")
