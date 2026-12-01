extends "res://tests/prueba_base.gd"
## Pruebas de reflexión, refracción (Snell vectorial) y reflexión total interna.

const OpticaMatematica = preload("res://scripts/core/optica_matematica.gd")
const CuadricaScript = preload("res://scripts/core/cuadrica.gd")

func probar_reflexion_normal_incidente() -> void:
	# Rayo perpendicular a un espejo: vuelve sobre sí mismo.
	var i := Vector3(1.0, 0.0, 0.0)
	var n := Vector3(-1.0, 0.0, 0.0)  # contra el rayo
	var r: Vector3 = OpticaMatematica.reflexionar(i, n)
	afirmar_vec_cerca(r, Vector3(-1.0, 0.0, 0.0), 1e-9, "reflexión normal invierte la dirección")

func probar_reflexion_45() -> void:
	# Incidencia 45° sobre espejo horizontal (normal +Y contra el rayo).
	var i := Vector3(1.0, -1.0, 0.0).normalized()
	var n := Vector3(0.0, 1.0, 0.0)
	var r: Vector3 = OpticaMatematica.reflexionar(i, n)
	afirmar_vec_cerca(r, Vector3(1.0, 1.0, 0.0).normalized(), 1e-9, "reflexión a 45°")
	# La magnitud se conserva
	afirmar_cerca(r.length(), 1.0, 1e-6, "la reflexión conserva la magnitud")

func probar_refraccion_normal_incidente() -> void:
	# Rayo perpendicular: no se desvía (aire → vidrio).
	var i := Vector3(1.0, 0.0, 0.0)
	var n := Vector3(-1.0, 0.0, 0.0)
	var t: Vector3 = OpticaMatematica.refractar(i, n, 1.0, 1.5)
	afirmar_vec_cerca(t, Vector3(1.0, 0.0, 0.0), 1e-9, "incidencia normal no desvía")

func probar_snell_vectorial() -> void:
	# Interfaz horizontal (normal +Y). Rayo a 30° de la NORMAL, viniendo de abajo.
	# La geometría: i forma 30° con +Y ⇒ i = (−sin30, cos30) viajando hacia la interfaz.
	var theta1: float = deg_to_rad(30.0)
	var i := Vector3(-sin(theta1), cos(theta1), 0.0)
	var n := Vector3(0.0, -1.0, 0.0)  # normal contra el rayo (viene de abajo, I·N ≤ 0)
	afirmar_cerca(-i.dot(n), cos(theta1), 1e-6, "el ángulo con la normal es 30°")
	var t: Vector3 = OpticaMatematica.refractar(i, n, 1.0, 1.5)
	# θ2 se mide entre t y la normal opuesta (el rayo refractado sigue a −Y relativo a n).
	var theta2: float = acos(clampf(-t.dot(n), -1.0, 1.0))
	afirmar_cerca(rad_to_deg(theta2), 19.47, 0.05, "Snell vectorial: θ2 ≈ 19.47°")
	# Verificación de la ley: n1 sinθ1 = n2 sinθ2
	afirmar_cerca(1.0 * sin(theta1), 1.5 * sin(theta2), 1e-6, "n1·sinθ1 = n2·sinθ2")

func probar_tir() -> void:
	# Vidrio→aire a 50° de la normal: hay reflexión total interna.
	var theta: float = deg_to_rad(50.0)
	var i := Vector3(-sin(theta), cos(theta), 0.0)
	var n := Vector3(0.0, -1.0, 0.0)
	afirmar(OpticaMatematica.hay_tir(i, n, 1.5, 1.0), "50° en vidrio→aire produce TIR")
	# Y la refracción devuelve cero
	var t: Vector3 = OpticaMatematica.refractar(i, n, 1.5, 1.0)
	afirmar_vec_cerca(t, Vector3.ZERO, 1e-12, "refractar devuelve ZERO con TIR")

func probar_sin_tir_entrando() -> void:
	# Aire→vidrio nunca hay TIR.
	var i := Vector3(1.0, 0.0, 0.0)
	var n := Vector3(-1.0, 0.0, 0.0)
	afirmar(not OpticaMatematica.hay_tir(i, n, 1.0, 1.5), "aire→vidrio sin TIR")

func probar_normal_contra_rayo() -> void:
	# La normal geométrica debe orientarse contra el rayo para refractar/reflejar.
	var n_geom := Vector3(1.0, 0.0, 0.0)
	var dir := Vector3(1.0, 0.0, 0.0)  # entrando: dot(dir, N) > 0 ⇒ N no está contra el rayo
	var n_contra: Vector3 = CuadricaScript.normal_contra_rayo(dir, n_geom)
	afirmar(n_contra.dot(dir) <= 0.0, "la normal orientada debe cumplir I·N ≤ 0")

func probar_entrada() -> void:
	var n_geom := Vector3(1.0, 0.0, 0.0)
	afirmar(CuadricaScript.es_entrada(Vector3(-1.0, 0.0, 0.0), n_geom),
		"dot(dir, N) < 0 ⇒ el rayo entra")
	afirmar(not CuadricaScript.es_entrada(Vector3(1.0, 0.0, 0.0), n_geom),
		"dot(dir, N) > 0 ⇒ el rayo sale")

func probar_reflexion_especular_ley() -> void:
	# Ángulo de incidencia = ángulo de reflexión (ambos medidos desde la normal).
	var i := Vector3(1.0, -1.0, 0.0).normalized()
	var n := Vector3(0.0, 1.0, 0.0)
	var r: Vector3 = OpticaMatematica.reflexionar(i, n)
	# El incidente viaja hacia la superficie: I·N ≤ 0 ⇒ θi = acos(−I·N).
	var ang_i: float = acos(clampf(-i.dot(n), -1.0, 1.0))
	# El reflejado se aleja: R·N ≥ 0 ⇒ θr = acos(R·N).
	var ang_r: float = acos(clampf(r.dot(n), -1.0, 1.0))
	afirmar_cerca(ang_i, ang_r, 1e-9, "θi = θr")
