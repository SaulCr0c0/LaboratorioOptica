extends "res://tests/prueba_base.gd"
## Pruebas de intersección rayo-esfera y rayo-plano.

const CuadricaScript = preload("res://scripts/core/cuadrica.gd")

func probar_esfera_basica() -> void:
	var esfera = CuadricaScript.crear_esfera(Vector3(10.0, 0.0, 0.0), 5.0)
	var hit: Dictionary = esfera.intersectar(Vector3.ZERO, Vector3(1.0, 0.0, 0.0))
	afirmar(not hit.is_empty(), "el rayo debe golpear la esfera")
	afirmar_cerca(hit["t"], 5.0, 1e-6, "t = 5 (centro 10, radio 5)")
	afirmar_vec_cerca(hit["punto"], Vector3(5.0, 0.0, 0.0), 1e-6, "punto de impacto")

func probar_esfera_normal_hacia_afuera() -> void:
	var esfera = CuadricaScript.crear_esfera(Vector3(10.0, 0.0, 0.0), 5.0)
	var hit: Dictionary = esfera.intersectar(Vector3.ZERO, Vector3(1.0, 0.0, 0.0))
	afirmar_vec_cerca(hit["normal"], Vector3(-1.0, 0.0, 0.0), 1e-6,
		"la normal geométrica apunta hacia afuera (−X en la cara de entrada)")

func probar_esfera_fallida() -> void:
	var esfera = CuadricaScript.crear_esfera(Vector3(10.0, 0.0, 0.0), 5.0)
	var hit: Dictionary = esfera.intersectar(Vector3.ZERO, Vector3(0.0, 1.0, 0.0))
	afirmar(hit.is_empty(), "el rayo paralelo no golpea la esfera")

func probar_esfera_dos_cortes() -> void:
	# Rayo que entra a la esfera: debe devolver el corte más cercano.
	var esfera = CuadricaScript.crear_esfera(Vector3(10.0, 0.0, 0.0), 5.0)
	var hit: Dictionary = esfera.intersectar(Vector3(0.0, 0.0, 0.0), Vector3(1.0, 0.0, 0.0))
	afirmar_cerca(hit["t"], 5.0, 1e-6, "corte más cercano (t=5, no t=15)")

func probar_plano() -> void:
	var plano = CuadricaScript.crear_plano(Vector3(20.0, 0.0, 0.0), Vector3(1.0, 0.0, 0.0))
	var hit: Dictionary = plano.intersectar(Vector3.ZERO, Vector3(1.0, 0.0, 0.0))
	afirmar(not hit.is_empty(), "el rayo golpea el plano")
	afirmar_cerca(hit["t"], 20.0, 1e-6, "t = 20")
	afirmar_vec_cerca(hit["normal"], Vector3(1.0, 0.0, 0.0), 1e-9,
		"el plano conserva su normal explícita (gradiente degenerado)")

func probar_plano_paralelo() -> void:
	var plano = CuadricaScript.crear_plano(Vector3(20.0, 0.0, 0.0), Vector3(1.0, 0.0, 0.0))
	var hit: Dictionary = plano.intersectar(Vector3.ZERO, Vector3(0.0, 1.0, 0.0))
	afirmar(hit.is_empty(), "rayo paralelo al plano: sin intersección")

func probar_plano_detras() -> void:
	var plano = CuadricaScript.crear_plano(Vector3(-20.0, 0.0, 0.0), Vector3(1.0, 0.0, 0.0))
	var hit: Dictionary = plano.intersectar(Vector3.ZERO, Vector3(1.0, 0.0, 0.0))
	afirmar(hit.is_empty(), "el plano detrás del rayo no cuenta (t > t_min)")

func probar_rango_t() -> void:
	var esfera = CuadricaScript.crear_esfera(Vector3(100.0, 0.0, 0.0), 5.0)
	var hit: Dictionary = esfera.intersectar(Vector3.ZERO, Vector3(1.0, 0.0, 0.0), 1e-4, 50.0)
	afirmar(hit.is_empty(), "el impacto a t=95 está fuera del rango [0, 50]")

func probar_normal_en_esfera() -> void:
	var esfera = CuadricaScript.crear_esfera(Vector3.ZERO, 5.0)
	var n: Vector3 = esfera.normal_en(Vector3(0.0, 5.0, 0.0))
	afirmar_vec_cerca(n, Vector3.UP, 1e-9, "normal en el polo norte = +Y")
