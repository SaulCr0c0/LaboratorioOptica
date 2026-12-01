extends "res://tests/prueba_base.gd"
## Pruebas del sensor virtual (tensor de irradiancia y diagrama de manchas).

const SensorTensorScript = preload("res://scripts/analysis/sensor_tensor.gd")

func probar_registro_basico() -> void:
	var s = SensorTensorScript.new(30.0)
	s.registrar(Vector3(0.0, 0.0, 0.0))
	afirmar(s.numero_impactos() == 1, "registra un impacto")
	afirmar_cerca(s.total_energia(), 1.0, 1e-6, "energía = 1")

func probar_centroide() -> void:
	var s = SensorTensorScript.new(30.0)
	s.registrar(Vector3(0.0, 10.0, 0.0))
	s.registrar(Vector3(0.0, 20.0, 0.0))
	s.registrar(Vector3(0.0, 30.0, 0.0))
	var c: Vector2 = s.centroide()
	afirmar_cerca(c.x, 20.0, 1e-6, "centroide Y = 20")

func probar_radio_rms() -> void:
	# Tres puntos alineados: RMS = desviación típica respecto al centroide.
	var s = SensorTensorScript.new(30.0)
	s.registrar(Vector3(0.0, -1.0, 0.0))
	s.registrar(Vector3(0.0, 1.0, 0.0))
	var rms: float = s.radio_rms()
	afirmar_cerca(rms, 1.0, 1e-6, "RMS = 1 para dos puntos a ±1 mm")

func probar_radio_rms_cero() -> void:
	var s = SensorTensorScript.new(30.0)
	s.registrar(Vector3(0.0, 5.0, 0.0))
	afirmar_cerca(s.radio_rms(), 0.0, 1e-9, "un solo punto ⇒ RMS = 0")

func probar_contencion() -> void:
	var s = SensorTensorScript.new(30.0)
	for i in range(10):
		s.registrar(Vector3(0.0, float(i), 0.0))
	var r90: float = s.radio_contencion(0.9)
	afirmar(r90 > 0.0, "r90 positivo")
	afirmar(r90 <= 9.0 + 1e-6, "r90 no supera la dispersión total")

func probar_rejilla_y_maximo() -> void:
	var s = SensorTensorScript.new(30.0, 32)
	s.registrar(Vector3(0.0, 0.0, 0.0), 3.0)
	s.registrar(Vector3(0.0, 0.0, 0.0), 2.0)
	afirmar_cerca(s.intensidad_maxima(), 5.0, 1e-6, "acumula intensidades en la misma celda")
	var mapa: Array = s.mapa_intensidades()
	afirmar(mapa.size() == 32, "el mapa tiene 32 filas")

func probar_fuera_del_area() -> void:
	# Impactos fuera de la apertura se registran como impactos pero no caen en la rejilla.
	var s = SensorTensorScript.new(10.0, 16)
	s.registrar(Vector3(0.0, 500.0, 500.0))
	afirmar(s.numero_impactos() == 1, "el impacto fuera de área se conserva")
	afirmar_cerca(s.total_energia(), 0.0, 1e-9, "pero no aporta energía a la rejilla")

func probar_reinicio() -> void:
	var s = SensorTensorScript.new(30.0)
	s.registrar(Vector3.ZERO)
	s.reiniciar()
	afirmar(s.numero_impactos() == 0, "reinicio limpia impactos")
	afirmar_cerca(s.total_energia(), 0.0, 1e-9, "reinicio limpia la rejilla")
