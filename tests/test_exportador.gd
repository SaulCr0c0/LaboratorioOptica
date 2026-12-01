extends "res://tests/prueba_base.gd"
## Pruebas del exportador: serialización JSON válida y guardado de archivos.

const ExportadorScript = preload("res://scripts/analysis/exportador.gd")
const BancoOpticoScript = preload("res://scripts/optics/banco_optico.gd")
const MedicionesOpticasScript = preload("res://scripts/analysis/mediciones_opticas.gd")
const MapaAberracionesScript = preload("res://scripts/analysis/mapa_aberraciones.gd")

func probar_serializar_escena() -> void:
	var banco = BancoOpticoScript.escena_lente_delgada()
	var exportador = ExportadorScript.new()
	var datos: Dictionary = exportador.serializar_escena(banco)
	afirmar(datos["proyecto"].begins_with("Laboratorio"), "tiene nombre de proyecto")
	afirmar(datos["elementos"].size() == 3, "serializa los 3 elementos")
	afirmar(datos["unidad"] == "mm", "declara las unidades")
	afirmar(datos["eje_optico"] == "+X", "declara el eje óptico")

func probar_json_valido() -> void:
	var banco = BancoOpticoScript.escena_lente_delgada()
	var med = MedicionesOpticasScript.new()
	var comp: Dictionary = med.comparar_imagen(banco)
	var exportador = ExportadorScript.new()
	var datos: Dictionary = exportador.serializar_escena(banco, comp)
	var texto: String = JSON.stringify(datos)
	var parseado = JSON.parse_string(texto)
	afirmar_no_nulo(parseado, "el JSON generado es parseable")
	afirmar(parseado is Dictionary, "el JSON raíz es un objeto")

func probar_saneo_nan() -> void:
	# NAN/INF no son JSON válidos: deben convertirse en null.
	var exportador = ExportadorScript.new()
	var datos: Dictionary = exportador.serializar_escena(
		BancoOpticoScript.escena_lente_delgada(),
		{ "valor_malo": NAN, "valor_bueno": 1.5 })
	var parseado = JSON.parse_string(JSON.stringify(datos))
	afirmar_no_nulo(parseado, "JSON con NAN sigue siendo válido")
	afirmar(parseado["mediciones"]["valor_malo"] == null, "NAN → null")
	afirmar_cerca(float(parseado["mediciones"]["valor_bueno"]), 1.5, 1e-9, "los valores finitos se conservan")

func probar_exportar_json_archivo() -> void:
	var banco = BancoOpticoScript.escena_microscopio()
	var exportador = ExportadorScript.new()
	var ruta: String = "/tmp/opencode/prueba_escena.json"
	var ok: bool = exportador.exportar_json(ruta, banco, {})
	afirmar(ok, "el archivo JSON se escribió")
	var archivo := FileAccess.open(ruta, FileAccess.READ)
	afirmar_no_nulo(archivo, "el archivo se puede reabrir")
	if archivo != null:
		var contenido: String = archivo.get_as_text()
		archivo.close()
		afirmar(contenido.contains("Microscopio"), "el JSON contiene la escena")
		var parseado = JSON.parse_string(contenido)
		afirmar_no_nulo(parseado, "el archivo es JSON válido")

func probar_exportar_ruta_invalida() -> void:
	var exportador = ExportadorScript.new()
	var ok: bool = exportador.exportar_json("/ruta/que/no/existe/x/y/z.json",
		BancoOpticoScript.escena_lente_delgada(), {})
	afirmar(not ok, "ruta inválida devuelve false")

func probar_serializar_aberraciones() -> void:
	var banco = BancoOpticoScript.escena_lente_gruesa()
	var mapa = MapaAberracionesScript.new()
	var resultados: Array = mapa.mapear(banco, [0.0, 10.0])
	var exportador = ExportadorScript.new()
	var serial: Array = exportador.serializar_aberraciones(resultados)
	afirmar(serial.size() == 2, "serializa cada campo")
	afirmar(serial[0].has("radio_rms_mm"), "incluye el RMS en mm")
	afirmar_no_nulo(JSON.parse_string(JSON.stringify(serial)), "las aberraciones son JSON válido")

func probar_exportar_png_imagen() -> void:
	var exportador = ExportadorScript.new()
	var img := Image.create(64, 64, false, Image.FORMAT_RGB8)
	img.fill(Color(1.0, 0.5, 0.2))
	var ruta: String = "/tmp/opencode/prueba_vista.png"
	var ok: bool = exportador.exportar_png(ruta, img)
	afirmar(ok, "el PNG se guardó")
	afirmar(FileAccess.file_exists(ruta), "el archivo PNG existe")
	afirmar(not exportador.exportar_png(ruta, null), "imagen null devuelve false")
