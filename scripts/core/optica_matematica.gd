extends RefCounted
## Matemática de la interacción luz-materia: ley de Snell, reflexión y reflexión total interna (TIR).
## Todas las funciones son estáticas y puras. Ángulos en radianes, direcciones normalizadas.

## Reflexión especular. `normal` debe estar orientada contra el rayo incidente (I·N ≤ 0).
static func reflexionar(incidente: Vector3, normal: Vector3) -> Vector3:
	return incidente - 2.0 * incidente.dot(normal) * normal

## Refracción de Snell (vectorial). `normal` contra el rayo (I·N ≤ 0), n1 → n2.
## Devuelve Vector3.ZERO si hay reflexión total interna (usar hay_tir antes para distinguir).
static func refractar(incidente: Vector3, normal: Vector3, n1: float, n2: float) -> Vector3:
	var cos_i: float = clampf(-incidente.dot(normal), -1.0, 1.0)
	var eta: float = n1 / n2
	var sin2_t: float = eta * eta * (1.0 - cos_i * cos_i)
	if sin2_t > 1.0:
		return Vector3.ZERO
	var cos_t: float = sqrt(maxf(0.0, 1.0 - sin2_t))
	return (eta * incidente + (eta * cos_i - cos_t) * normal).normalized()

## ¿Ocurre reflexión total interna al pasar de n1 a n2?
static func hay_tir(incidente: Vector3, normal: Vector3, n1: float, n2: float) -> bool:
	if n1 <= n2:
		return false
	var cos_i: float = clampf(-incidente.dot(normal), -1.0, 1.0)
	var sin2_t: float = (n1 * n1) / (n2 * n2) * (1.0 - cos_i * cos_i)
	return sin2_t > 1.0

## Ángulo crítico (rad) para la transición n1 → n2. Devuelve PI/2 si no existe.
static func angulo_critico(n1: float, n2: float) -> float:
	if n1 <= n2:
		return PI / 2.0
	return asin(clampf(n2 / n1, -1.0, 1.0))

## Ley de Snell escalar: n1·sin(θ1) = n2·sin(θ2). Devuelve θ2 (rad) o -1.0 si hay TIR.
static func snell_angulo(theta1: float, n1: float, n2: float) -> float:
	var s: float = n1 * sin(theta1) / n2
	if absf(s) > 1.0:
		return -1.0
	return asin(s)

## Modelo de lente delgada por pendientes (paraxial): m' = m − y/f.
## `pendiente` es m = dy/dx y `altura` es y (mm) en el plano de la lente.
static func pendiente_tras_lente_delgada(pendiente: float, altura: float, focal: float) -> float:
	return pendiente - altura / focal

## Distancia imagen para objeto a distancia s con lente de foco f: 1/f = 1/s + 1/s'.
## Devuelve INF si el objeto está en el foco (imagen en el infinito) o s == f.
static func distancia_imagen(distancia_objeto: float, focal: float) -> float:
	if is_equal_approx(distancia_objeto, focal):
		return INF
	return (focal * distancia_objeto) / (distancia_objeto - focal)

## Aumento lateral transversal: m = −s'/s.
static func aumento_lateral(distancia_objeto: float, distancia_imagen: float) -> float:
	if absf(distancia_objeto) < 1e-12:
		return INF
	return -distancia_imagen / distancia_objeto

## Ángulo de reflexión (rad) dado el incidente y la normal contra el rayo.
static func angulo_reflexion(incidente: Vector3, normal: Vector3) -> float:
	var cos_i: float = clampf(-incidente.dot(normal), -1.0, 1.0)
	return acos(cos_i)
