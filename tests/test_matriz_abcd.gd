extends "res://tests/prueba_base.gd"
## Pruebas de la matriz ABCD paraxial y su comparación con la óptica geométrica.

const MatrizABCDScript = preload("res://scripts/optics/matriz_abcd.gd")
const BancoOpticoScript = preload("res://scripts/optics/banco_optico.gd")
const MedicionesOpticasScript = preload("res://scripts/analysis/mediciones_opticas.gd")

func probar_identidad() -> void:
	var m = MatrizABCDScript.identidad()
	afirmar_cerca(m.a, 1.0, 1e-12, "A=1")
	afirmar_cerca(m.b, 0.0, 1e-12, "B=0")
	afirmar_cerca(m.c, 0.0, 1e-12, "C=0")
	afirmar_cerca(m.d, 1.0, 1e-12, "D=1")

func probar_traslacion() -> void:
	var t = MatrizABCDScript.traslacion(50.0)
	var v: Vector2 = t.aplicar(10.0, 0.2)
	afirmar_cerca(v.x, 20.0, 1e-5, "y' = y + α·t = 10 + 0.2·50 = 20")
	afirmar_cerca(v.y, 0.2, 1e-6, "α' = α")

func probar_lente_matricial() -> void:
	var l = MatrizABCDScript.lente(100.0)
	var v: Vector2 = l.aplicar(10.0, 0.0)
	afirmar_cerca(v.x, 10.0, 1e-6, "la lente no cambia la altura")
	afirmar_cerca(v.y, -0.1, 1e-6, "α' = −y/f = −0.1")

func probar_determinante_sistema() -> void:
	# Para un sistema en aire, det(M) = 1.
	var m = MatrizABCDScript.traslacion(130.0).multiplicar(MatrizABCDScript.lente(120.0))
	m = m.multiplicar(MatrizABCDScript.traslacion(70.0))
	afirmar_cerca(m.determinante(), 1.0, 1e-9, "det(M) = 1 en un sistema en aire")

func probar_distancia_imagen_matricial() -> void:
	# Sistema: lente f=100 en x=0. Objeto a s=300 antes ⇒ s'=150 después.
	var m = MatrizABCDScript.lente(100.0)
	var s2: float = m.distancia_imagen_para(300.0)
	afirmar_cerca(s2, 150.0, 1e-9, "ABCD: s' = 150 coincide con 1/f = 1/s + 1/s'")
	# Objeto en el foco ⇒ imagen en el infinito
	var s2inf: float = m.distancia_imagen_para(100.0)
	afirmar(s2inf == INF, "objeto en el foco ⇒ B nunca se anula ⇒ infinito")

func probar_matricial_vs_geometrico() -> void:
	# El modelo matricial y el trazado de rayos deben coincidir.
	var banco = BancoOpticoScript.escena_lente_delgada(120.0, 300.0)
	var med = MedicionesOpticasScript.new()
	var comp: Dictionary = med.comparar_imagen(banco)
	afirmar_cerca(comp["imagen_teorica"], comp["imagen_trazada"], 1.0,
		"imagen teórica (ABCD) ≈ imagen por trazado")
	afirmar(is_finite(comp["error_relativo"]), "el error relativo es finito")
	afirmar(comp["error_relativo"] < 0.02, "error relativo < 2 %")

func probar_sistema_dos_lentes() -> void:
	# Dos lentes: f1=100 en x=0 y f2=80 en x=120. Objeto a s=200 de la primera.
	var elementos: Array = [
		load("res://scripts/optics/elemento_optico.gd").lente_delgada("L1", 0.0, 100.0, 30.0),
		load("res://scripts/optics/elemento_optico.gd").lente_delgada("L2", 120.0, 80.0, 30.0),
	]
	var m = MatrizABCDScript.sistema_de_elementos(elementos, -200.0)
	afirmar_cerca(m.determinante(), 1.0, 1e-9, "det = 1 para el sistema de dos lentes")
	# Verificación manual: T(200) → L1 → T(120) → L2
	var manual = MatrizABCDScript.traslacion(200.0)
	manual = manual.multiplicar(MatrizABCDScript.lente(100.0))
	manual = manual.multiplicar(MatrizABCDScript.traslacion(120.0))
	manual = manual.multiplicar(MatrizABCDScript.lente(80.0))
	afirmar_cerca(m.a, manual.a, 1e-9, "A coincide con el producto manual")
	afirmar_cerca(m.b, manual.b, 1e-9, "B coincide con el producto manual")
	afirmar_cerca(m.c, manual.c, 1e-9, "C coincide con el producto manual")
	afirmar_cerca(m.d, manual.d, 1e-9, "D coincide con el producto manual")

func probar_aumento_sistema() -> void:
	# El aumento de un sistema lente delgada sale de la matriz completa
	# T(s')·L(f)·T(s): su A es el aumento lateral m = −s'/s y su B vale 0.
	var s: float = 300.0
	var f: float = 100.0
	var s2: float = 150.0
	var m = MatrizABCDScript.traslacion(s2).multiplicar(
		MatrizABCDScript.lente(f).multiplicar(MatrizABCDScript.traslacion(s)))
	afirmar_cerca(m.b, 0.0, 1e-6, "B = 0 en el plano imagen (convergencia)")
	afirmar_cerca(m.a, -0.5, 1e-6, "A = m = −s'/s = −0.5 para s=300, f=100")
