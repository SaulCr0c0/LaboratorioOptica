extends RefCounted
## Exportación de resultados: JSON con la descripción de la escena y mediciones,
## y PNG con la captura de la vista.

## Serializa el banco óptico y sus mediciones a un Dictionary apto para JSON.
func serializar_escena(banco, mediciones: Dictionary = {}) -> Dictionary:
	var elementos: Array = []
	for e in banco.elementos:
		elementos.append({
			"nombre": e.nombre,
			"tipo": e.tipo,
			"posicion_x_mm": snappedf(e.posicion_x, 0.001),
			"apertura_radio_mm": snappedf(e.apertura_radio, 0.001),
			"focal_mm": e.focal_efectiva(),
		})
	# _sanear convierte NAN/INF (p. ej. focal de sensores/objetos) en null: JSON válido.
	return _sanear({
		"proyecto": "Laboratorio Virtual de Óptica Geométrica",
		"escena": banco.nombre_escena,
		"descripcion": banco.descripcion,
		"unidad": "mm",
		"eje_optico": "+X",
		"altura_objeto_mm": banco.altura_objeto,
		"distancia_objeto_mm": banco.distancia_objeto,
		"elementos": elementos,
		"mediciones": mediciones,
	})

## Guarda la escena + mediciones como JSON. Devuelve true si tuvo éxito.
func exportar_json(ruta: String, banco, mediciones: Dictionary = {}) -> bool:
	var datos: Dictionary = serializar_escena(banco, mediciones)
	var texto: String = JSON.stringify(datos, "  ")
	var archivo := FileAccess.open(ruta, FileAccess.WRITE)
	if archivo == null:
		push_error("No se pudo escribir: %s" % ruta)
		return false
	archivo.store_string(texto)
	archivo.close()
	return true

## Guarda una imagen de la vista (Image de Godot) como PNG.
func exportar_png(ruta: String, imagen: Image) -> bool:
	if imagen == null:
		return false
	var err: int = imagen.save_png(ruta)
	if err != OK:
		push_error("No se pudo guardar PNG (%d): %s" % [err, ruta])
		return false
	return true

## Convierte la escena actual (vista 3D/2D) en un PNG. `viewport` es un Viewport de Godot.
func exportar_captura(ruta: String, viewport: Viewport) -> bool:
	if viewport == null:
		return false
	var img: Image = viewport.get_texture().get_image()
	return exportar_png(ruta, img)

## Serializa el mapa de aberraciones a JSON-friendly.
func serializar_aberraciones(resultados: Array) -> Array:
	var salida: Array = []
	for r in resultados:
		salida.append({
			"altura_campo_mm": r["altura_campo"],
			"radio_rms_mm": snappedf(r["radio_rms"], 0.0001),
			"radio_contencion_90_mm": snappedf(r["radio_contencion_90"], 0.0001),
			"impactos": r["impactos"],
			"centroide_y_mm": snappedf(r["centroide"].y, 0.0001),
		})
	return salida

## JSON.stringify no admite NAN/INF: se sustituyen por null para un JSON válido.
func _sanear(valor):
	if valor is Dictionary:
		var d := {}
		for k in valor.keys():
			d[k] = _sanear(valor[k])
		return d
	if valor is Array:
		var a: Array = []
		for v in valor:
			a.append(_sanear(v))
		return a
	if valor is float:
		if is_nan(valor) or is_inf(valor):
			return null
		return snappedf(valor, 0.000001)
	if valor is Vector2:
		return { "x": _sanear(valor.x), "y": _sanear(valor.y) }
	if valor is Vector3:
		return { "x": _sanear(valor.x), "y": _sanear(valor.y), "z": _sanear(valor.z) }
	return valor
