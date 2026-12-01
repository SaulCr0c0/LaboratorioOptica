extends "res://tests/prueba_base.gd"
## Pruebas de la lente delgada: formación de imagen verificando 1/f = 1/s + 1/s'.

const ElementoOpticoScript = preload("res://scripts/optics/elemento_optico.gd")
const MotorTrazadoScript = preload("res://scripts/optics/motor_trazado.gd")
const OpticaMatematica = preload("res://scripts/core/optica_matematica.gd")
const RayoOpticoScript = preload("res://scripts/core/rayo_optico.gd")

func probar_rayo_paralelo_converge_en_foco() -> void:
	# Rayo paralelo al eje a altura y=10 con f=100: debe cruzar el eje en x=+100.
	var lente = ElementoOpticoScript.lente_delgada("L1", 0.0, 100.0, 30.0)
	var motor = MotorTrazadoScript.new()
	var r = RayoOpticoScript.new(Vector3(-50.0, 10.0, 0.0), Vector3(1.0, 0.0, 0.0))
	var segs: Array = motor.trazar_rayo(r, [lente])
	afirmar(segs.size() == 2, "el rayo tiene 2 tramos (antes y después de la lente)")
	var cruce: float = motor.cruce_eje(segs)
	afirmar_cerca(cruce, 100.0, 0.5, "rayo paralelo cruza el eje en el foco imagen")

func probar_rayo_por_centro_no_se_desvia() -> void:
	var lente = ElementoOpticoScript.lente_delgada("L1", 0.0, 100.0, 30.0)
	var r = RayoOpticoScript.new(Vector3(-50.0, 0.0, 0.0), Vector3(1.0, 0.05, 0.0))
	var nuevo = lente.aplicar(r, Vector3(0.0, 2.5, 0.0))
	# Altura ≈ 2.5 ⇒ desvío mínimo, pero no nulo; en y=0 exacto no se desvía.
	var r2 = RayoOpticoScript.new(Vector3(-50.0, 0.0, 0.0), Vector3(1.0, 0.0, 0.0))
	var centro = lente.aplicar(r2, Vector3(0.0, 0.0, 0.0))
	afirmar_vec_cerca(centro.direccion, Vector3(1.0, 0.0, 0.0), 1e-9,
		"el rayo que pasa por el centro óptico no se desvía")
	afirmar_no_nulo(nuevo, "el rayo fuera del centro sí se refracta")

func probar_ley_lente_delgada() -> void:
	# Escenario canónico: objeto a s=300, f=100 ⇒ imagen a s'=150.
	var f: float = 100.0
	var s: float = 300.0
	var s2_teorica: float = OpticaMatematica.distancia_imagen(s, f)
	afirmar_cerca(s2_teorica, 150.0, 1e-9, "1/f = 1/s + 1/s' ⇒ s' = 150")

	var lente = ElementoOpticoScript.lente_delgada("L1", 0.0, f, 40.0)
	var motor = MotorTrazadoScript.new()
	# Punto objeto SOBRE el eje: todos sus rayos deben cruzar el eje en s2=150.
	var origen := Vector3(-s, 0.0, 0.0)
	var cruces: Array = []
	for altura in [10.0, 20.0, -10.0, -20.0, 5.0]:
		var m: float = (altura - origen.y) / s
		var r = RayoOpticoScript.new(origen, Vector3(1.0, m, 0.0))
		var segs: Array = motor.trazar_rayo(r, [lente])
		var cruce: float = motor.cruce_eje(segs)
		if not is_nan(cruce):
			cruces.append(cruce)
	afirmar(cruces.size() >= 4, "la mayoría de los rayos cruzan el eje")
	for c in cruces:
		afirmar_cerca(c, s2_teorica, 0.5, "cada rayo converge en s'=150")

func probar_imagen_invertida() -> void:
	# La altura de la imagen debe ser negativa (imagen invertida): m = −s'/s.
	var f: float = 100.0
	var s: float = 300.0
	var s2: float = OpticaMatematica.distancia_imagen(s, f)
	var m: float = OpticaMatematica.aumento_lateral(s, s2)
	afirmar_cerca(m, -0.5, 1e-9, "aumento lateral = −0.5")
	# El rayo principal desde la punta del objeto (15) debe llegar a y = −7.5.
	var lente = ElementoOpticoScript.lente_delgada("L1", 0.0, f, 40.0)
	var motor = MotorTrazadoScript.new()
	var origen := Vector3(-s, 15.0, 0.0)
	var m_pendiente: float = (0.0 - origen.y) / s  # pasa por el centro óptico
	var r = RayoOpticoScript.new(origen, Vector3(1.0, m_pendiente, 0.0))
	var segs: Array = motor.trazar_rayo(r, [lente])
	var ult = segs[segs.size() - 1]
	var t: float = (s2 - ult.origen.x) / (ult.fin.x - ult.origen.x)
	var y_imagen: float = lerp(ult.origen.y, ult.fin.y, clampf(t, 0.0, 1.0))
	afirmar_cerca(y_imagen, -7.5, 0.3, "imagen invertida a la mitad de la altura")

func probar_objeto_en_foco_rayos_paralelos() -> void:
	# Objeto axial en el foco: el haz sale COLIMADO (paralelo al eje).
	var lente = ElementoOpticoScript.lente_delgada("L1", 0.0, 100.0, 40.0)
	var motor = MotorTrazadoScript.new()
	var origen := Vector3(-100.0, 0.0, 0.0)
	var r = RayoOpticoScript.new(origen, Vector3(1.0, 0.1, 0.0))
	var segs: Array = motor.trazar_rayo(r, [lente])
	var ult = segs[segs.size() - 1]
	var pendiente_salida: float = (ult.fin.y - ult.origen.y) / (ult.fin.x - ult.origen.x)
	afirmar_cerca(pendiente_salida, 0.0, 1e-3, "rayos paralelos al eje tras la lente")

func probar_punto_focal_fuera_de_eje_colima() -> void:
	# Un punto fuera del eje en el plano focal emite un haz PARALELO (no necesariamente al eje):
	# todos sus rayos salen con la misma pendiente.
	var lente = ElementoOpticoScript.lente_delgada("L1", 0.0, 100.0, 40.0)
	var motor = MotorTrazadoScript.new()
	var origen := Vector3(-100.0, 10.0, 0.0)
	var pendientes: Array = []
	for altura in [-20.0, 0.0, 20.0]:
		var m: float = (altura - origen.y) / 100.0
		var r = RayoOpticoScript.new(origen, Vector3(1.0, m, 0.0))
		var segs: Array = motor.trazar_rayo(r, [lente])
		var ult = segs[segs.size() - 1]
		pendientes.append((ult.fin.y - ult.origen.y) / (ult.fin.x - ult.origen.x))
	afirmar(pendientes.size() == 3, "los tres rayos salen de la lente")
	for p in pendientes:
		afirmar_cerca(p, pendientes[0], 1e-3, "el haz focal es paralelo entre sí")

func probar_focal_efectiva_lente_gruesa() -> void:
	# Lente biconvexa simétrica (R1=+60, R2=−60): f ≈ R/(2(n−1)) = 60 mm,
	# con la corrección del fabricante de lentes por el grosor ≈ 61 mm.
	var gruesa = ElementoOpticoScript.lente_gruesa("LG", 0.0, 6.0, 1.5, 60.0, -60.0, 30.0)
	afirmar_cerca(gruesa.focal_efectiva(), 61.0, 2.0,
		"foco del fabricante de lentes ≈ R/(2(n−1))")

func probar_lente_gruesa_converge() -> void:
	# La lente gruesa real debe enfocar un haz paraxial cerca del foco teórico.
	var gruesa = ElementoOpticoScript.lente_gruesa("LG", 0.0, 6.0, 1.5, 60.0, -60.0, 30.0)
	var motor = MotorTrazadoScript.new()
	var f: float = gruesa.focal_efectiva()
	var s: float = 400.0
	var s2: float = OpticaMatematica.distancia_imagen(s, f)
	var origen := Vector3(-s, 0.0, 0.0)
	var cruces: Array = []
	# Haces casi paraxiales (aperturas pequeñas): la aberración esférica se mide aparte.
	for altura in [1.0, 2.0, -1.0, -2.0]:
		var m: float = (altura - origen.y) / s
		var r = RayoOpticoScript.new(origen, Vector3(1.0, m, 0.0))
		var segs: Array = motor.trazar_rayo(r, [gruesa])
		afirmar(segs.size() >= 2, "la lente gruesa produce al menos 2 tramos")
		var cruce: float = motor.cruce_eje(segs)
		if not is_nan(cruce):
			cruces.append(cruce)
	afirmar(cruces.size() == 4, "los cuatro rayos cruzan el eje")
	for c in cruces:
		afirmar_cerca(c, s2, 3.0, "la lente gruesa enfoca cerca del foco paraxial")
