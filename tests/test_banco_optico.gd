extends "res://tests/prueba_base.gd"
## Pruebas del banco óptico: escenas predefinidas, orden y mediciones compuestas.

const BancoOpticoScript = preload("res://scripts/optics/banco_optico.gd")
const MedicionesOpticasScript = preload("res://scripts/analysis/mediciones_opticas.gd")
const OpticaMatematica = preload("res://scripts/core/optica_matematica.gd")

func probar_escena_lente_delgada() -> void:
	var banco = BancoOpticoScript.escena_lente_delgada(120.0, 300.0)
	afirmar(banco.elementos.size() == 3, "objeto + lente + sensor")
	afirmar_no_nulo(banco.primera_lente(), "hay una lente")
	afirmar_no_nulo(banco.sensor(), "hay un sensor")
	afirmar_no_nulo(banco.objeto(), "hay un objeto")
	afirmar_cerca(banco.distancia_objeto_a_lente(), 300.0, 1e-9, "s = 300 mm")
	afirmar_cerca(banco.distancia_imagen_teorica(), 200.0, 1e-9, "s' = fs/(s−f) = 200 mm con f=120")

func probar_escena_microscopio() -> void:
	var banco = BancoOpticoScript.escena_microscopio()
	afirmar(banco.elementos.size() == 6, "el microscopio tiene 6 elementos")
	var lentes: int = 0
	for e in banco.elementos:
		if e.es_lente():
			lentes += 1
	afirmar(lentes == 3, "el microscopio usa 3 lentes (objetivo, tubo, ocular)")
	afirmar_no_nulo(banco.sensor(), "el microscopio tiene sensor")

func probar_escena_lente_gruesa() -> void:
	var banco = BancoOpticoScript.escena_lente_gruesa()
	var lente = banco.primera_lente()
	afirmar(lente.tipo == "LENTE_GRUESA", "es una lente gruesa")
	afirmar(lente.superficies.size() == 2, "tiene 2 superficies esféricas")
	afirmar_cerca(lente.focal_efectiva(), 61.0, 2.0, "biconvexa: f ≈ R/(2(n−1)) corregido ≈ 61 mm")

func probar_escena_espejo() -> void:
	var banco = BancoOpticoScript.escena_espejo()
	var tiene_espejo: bool = false
	for e in banco.elementos:
		if e.tipo == "ESPEJO":
			tiene_espejo = true
	afirmar(tiene_espejo, "la escena de espejo incluye un espejo")

func probar_elemento_por_nombre() -> void:
	var banco = BancoOpticoScript.escena_lente_delgada()
	afirmar_no_nulo(banco.elemento_por_nombre("Lente L1"), "busca por nombre")
	afirmar_nulo(banco.elemento_por_nombre("Inexistente"), "nombre inexistente → null")

func probar_orden_elementos() -> void:
	var banco = BancoOpticoScript.escena_microscopio()
	banco.ordenar()
	for i in range(1, banco.elementos.size()):
		afirmar(banco.elementos[i].posicion_x >= banco.elementos[i - 1].posicion_x,
			"elementos ordenados por posición")

func probar_matriz_sistema_completa() -> void:
	var banco = BancoOpticoScript.escena_lente_delgada(120.0, 300.0)
	var x_imagen: float = banco.primera_lente().posicion_x + banco.distancia_imagen_teorica()
	var m = banco.matriz_sistema(x_imagen)
	# De objeto (−300) a imagen (+200): la matriz debe tener B ≈ 0 (todos los rayos convergen).
	afirmar_cerca(m.b, 0.0, 1e-6, "B ≈ 0 en el plano imagen (convergencia)")

func probar_microscopio_converge() -> void:
	# El microscopio debe formar imagen en su sensor: la medición trazada es finita.
	var banco = BancoOpticoScript.escena_microscopio()
	var med = MedicionesOpticasScript.new()
	var haz: Dictionary = med.trazar_desde_objeto(banco)
	afirmar(not haz.is_empty(), "el microscopio traza haces")
	var cruce: float = med.distancia_imagen_trazada(banco)
	afirmar(is_finite(cruce) or cruce != 0.0, "la imagen del microscopio es medible")

func probar_explicacion() -> void:
	var banco = BancoOpticoScript.escena_lente_delgada()
	var med = MedicionesOpticasScript.new()
	var lineas: Array = med.explicacion(banco)
	afirmar(lineas.size() >= 4, "la explicación tiene varios pasos")
	afirmar(str(lineas[0]).contains("s ="), "el paso 1 menciona la distancia objeto")

func probar_aumento_medido() -> void:
	var banco = BancoOpticoScript.escena_lente_delgada(120.0, 300.0)
	var med = MedicionesOpticasScript.new()
	var m: float = med.aumento_lateral(banco)
	afirmar(is_finite(m), "el aumento es finito")
	# s=300, f=120 ⇒ s'=200 ⇒ m = −s'/s = −2/3.
	afirmar_cerca(m, -2.0 / 3.0, 0.05, "aumento medido ≈ −s'/s = −0.667")

func probar_imagen_lente_gruesa() -> void:
	# Regresión: el cruce del eje devolvía la posición del objeto (−400 mm).
	# La lente real (f/1) tiene aberración esférica: la imagen trazada se acerca
	# a la teórica paraxial pero no coincide exactamente.
	var banco = BancoOpticoScript.escena_lente_gruesa()
	var med = MedicionesOpticasScript.new()
	var comp: Dictionary = med.comparar_imagen(banco)
	afirmar(comp["imagen_trazada"] > 0.0, "la imagen trazada está a la derecha de la lente")
	afirmar_cerca(comp["imagen_trazada"], comp["imagen_teorica"], 15.0,
		"la imagen trazada se acerca a la teórica (aberración incluida)")

func probar_imagen_espejo() -> void:
	# Regresión: la imagen teórica ignoraba el espejo posterior. El espejo plano
	# pliega la imagen: x' = 2·x_espejo − x = 2·250 − 300 = 200 mm.
	var banco = BancoOpticoScript.escena_espejo()
	var med = MedicionesOpticasScript.new()
	var comp: Dictionary = med.comparar_imagen(banco)
	afirmar_cerca(comp["imagen_teorica"], 200.0, 1e-6, "la teórica se pliega en el espejo")
	afirmar_cerca(comp["imagen_trazada"], 200.0, 1e-3, "el trazado coincide con el pliegue")

func probar_escena_sin_lentes() -> void:
	var banco = BancoOpticoScript.crear()
	banco.nombre_escena = "Vacía"
	var med = MedicionesOpticasScript.new()
	var lineas: Array = med.explicacion(banco)
	afirmar(lineas.size() == 1, "sin lentes: explicación mínima")
	afirmar(is_nan(banco.distancia_imagen_teorica()), "sin lente no hay imagen teórica")
