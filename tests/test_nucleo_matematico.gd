extends "res://tests/prueba_base.gd"
## Pruebas del núcleo matemático: RayoOptico y OpticaMatematica (paraxial).

const RayoOpticoScript = preload("res://scripts/core/rayo_optico.gd")
const OpticaMatematica = preload("res://scripts/core/optica_matematica.gd")

func probar_rayo_normaliza_direccion() -> void:
	var r = RayoOpticoScript.new(Vector3(1.0, 2.0, 3.0), Vector3(0.0, 4.0, 0.0))
	afirmar_cerca(r.direccion.length(), 1.0, 1e-9, "la dirección debe estar normalizada")
	afirmar_vec_cerca(r.direccion, Vector3.UP, 1e-9, "la dirección debe apuntar a +Y")

func probar_punto_en() -> void:
	var r = RayoOpticoScript.new(Vector3.ZERO, Vector3(1.0, 0.0, 0.0))
	afirmar_vec_cerca(r.punto_en(10.0), Vector3(10.0, 0.0, 0.0), 1e-9, "punto a 10 mm sobre el eje")
	afirmar_vec_cerca(r.punto_en(0.0), Vector3.ZERO, 1e-9, "punto en el origen")

func probar_pendiente() -> void:
	var r = RayoOpticoScript.new(Vector3.ZERO, Vector3(1.0, 1.0, 0.0))
	afirmar_cerca(r.pendiente(), 1.0, 1e-9, "pendiente 45° = 1")

func probar_pendiente_lente_delgada() -> void:
	# m' = m − y/f: rayo paralelo (m=0) a altura y=10 con f=50 → m' = −0.2
	var m2: float = OpticaMatematica.pendiente_tras_lente_delgada(0.0, 10.0, 50.0)
	afirmar_cerca(m2, -0.2, 1e-9, "rayo paralelo converge con pendiente −y/f")

func probar_distancia_imagen() -> void:
	# 1/f = 1/s + 1/s' con f=100, s=300 → s' = 150
	var s2: float = OpticaMatematica.distancia_imagen(300.0, 100.0)
	afirmar_cerca(s2, 150.0, 1e-9, "1/f = 1/s + 1/s' para s=300, f=100")
	# Objeto en el foco → imagen en el infinito
	var inf: float = OpticaMatematica.distancia_imagen(100.0, 100.0)
	afirmar(inf == INF, "objeto en el foco ⇒ imagen en el infinito")
	# Objeto entre foco y lente (s < f) → imagen virtual (negativa)
	var s2v: float = OpticaMatematica.distancia_imagen(50.0, 100.0)
	afirmar(s2v < 0.0, "objeto dentro del foco ⇒ imagen virtual")

func probar_aumento_lateral() -> void:
	var m: float = OpticaMatematica.aumento_lateral(300.0, 150.0)
	afirmar_cerca(m, -0.5, 1e-9, "m = −s'/s = −0.5")

func probar_angulo_critico() -> void:
	# Vidrio n=1.5 → aire n=1: θc = asin(1/1.5) ≈ 41.81°
	var ac: float = OpticaMatematica.angulo_critico(1.5, 1.0)
	afirmar_cerca(rad_to_deg(ac), 41.81, 0.01, "ángulo crítico vidrio→aire")
	# De aire a vidrio no hay ángulo crítico
	var ac2: float = OpticaMatematica.angulo_critico(1.0, 1.5)
	afirmar_cerca(ac2, PI / 2.0, 1e-9, "sin ángulo crítico al entrar al vidrio")

func probar_snell_escalar() -> void:
	# n1=1, θ1=30°, n2=1.5 → θ2 = asin(sin30/1.5) ≈ 19.47°
	var t2: float = OpticaMatematica.snell_angulo(deg_to_rad(30.0), 1.0, 1.5)
	afirmar_cerca(rad_to_deg(t2), 19.47, 0.01, "ley de Snell escalar")
	# TIR: vidrio→aire a 50°
	var tir: float = OpticaMatematica.snell_angulo(deg_to_rad(50.0), 1.5, 1.0)
	afirmar_cerca(tir, -1.0, 1e-9, "debe reportar TIR (−1)")
