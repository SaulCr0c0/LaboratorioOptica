extends RefCounted
## Sensor virtual: acumula la energía (irradiancia) de los rayos que impactan
## y permite calcular el diagrama de manchas (spot diagram).

## Resolución de la rejilla interna (nxn celdas sobre la apertura cuadrada).
var resolucion: int = 64
var apertura: float = 30.0   # mm, mitad del lado del área sensible
var acumulado: PackedFloat32Array = PackedFloat32Array()
var impactos: Array = []     # lista de Vector3 (puntos de impacto en el plano yz)

func _init(p_apertura: float = 30.0, p_resolucion: int = 64) -> void:
	apertura = p_apertura
	resolucion = p_resolucion
	acumulado.resize(resolucion * resolucion)
	acumulado.fill(0.0)

func reiniciar() -> void:
	acumulado.fill(0.0)
	impactos.clear()

## Registra un impacto en el plano del sensor (usa componentes y,z del punto).
func registrar(punto: Vector3, intensidad: float = 1.0) -> void:
	impactos.append(Vector2(punto.y, punto.z))
	var lado: float = apertura * 2.0
	var ix: int = int(floor((punto.y + apertura) / lado * resolucion))
	var iy: int = int(floor((punto.z + apertura) / lado * resolucion))
	if ix < 0 or iy < 0 or ix >= resolucion or iy >= resolucion:
		return
	acumulado[iy * resolucion + ix] += intensidad

func total_energia() -> float:
	var suma: float = 0.0
	for v in acumulado:
		suma += v
	return suma

## Intensidad máxima de la rejilla (para normalizar la visualización).
func intensidad_maxima() -> float:
	var m: float = 0.0
	for v in acumulado:
		if v > m:
			m = v
	return m

## Centroide del diagrama de manchas (mm).
func centroide() -> Vector2:
	if impactos.is_empty():
		return Vector2.ZERO
	var suma: Vector2 = Vector2.ZERO
	for p in impactos:
		suma += p
	return suma / float(impactos.size())

## Radio RMS de la mancha (mm): medida clásica de la calidad de la imagen.
func radio_rms() -> float:
	if impactos.is_empty():
		return 0.0
	var c: Vector2 = centroide()
	var suma: float = 0.0
	for p in impactos:
		suma += (p - c).length_squared()
	return sqrt(suma / float(impactos.size()))

## Radio que contiene el porcentaje dado de rayos (0..1).
func radio_contencion(porcentaje: float = 0.9) -> float:
	if impactos.is_empty():
		return 0.0
	var c: Vector2 = centroide()
	var radios: Array = []
	for p in impactos:
		radios.append((p - c).length())
	radios.sort()
	var idx: int = int(clampf(porcentaje, 0.0, 1.0) * float(radios.size() - 1))
	return radios[idx]

## Mapa de intensidad como Array de Arrays (para exportar o dibujar).
func mapa_intensidades() -> Array:
	var filas: Array = []
	for y in range(resolucion):
		var fila: PackedFloat32Array = PackedFloat32Array()
		for x in range(resolucion):
			fila.append(acumulado[y * resolucion + x])
		filas.append(fila)
	return filas

func numero_impactos() -> int:
	return impactos.size()
