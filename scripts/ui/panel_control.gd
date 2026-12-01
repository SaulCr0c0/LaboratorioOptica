extends Control
## Panel de control: selecciona la escena, ajusta parámetros y muestra
## mediciones y explicación paso a paso.

signal escena_cambiada(indice: int)
signal parametro_cambiado(nombre: String, valor: float)
signal exportar_json_solicitado
signal exportar_png_solicitado

var _selector: OptionButton
var _deslizadores: Dictionary = {}
var _etiquetas_valor: Dictionary = {}
var _mediciones: RichTextLabel
var _explicacion: RichTextLabel

func _ready() -> void:
	var scroll := ScrollContainer.new()
	scroll.set_anchors_preset(Control.PRESET_FULL_RECT)
	scroll.size_flags_vertical = Control.SIZE_EXPAND_FILL
	add_child(scroll)

	var caja := VBoxContainer.new()
	caja.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	caja.add_theme_constant_override("separation", 10)
	scroll.add_child(caja)

	caja.add_child(_titulo("🔬 Escena"))
	_selector = OptionButton.new()
	_selector.add_item("Lente delgada + objeto", 0)
	_selector.add_item("Microscopio compuesto (3 lentes)", 1)
	_selector.add_item("Lente gruesa + aberraciones", 2)
	_selector.add_item("Espejo cóncavo", 3)
	_selector.item_selected.connect(func(i): escena_cambiada.emit(i))
	caja.add_child(_selector)

	caja.add_child(_titulo("🎛️ Parámetros"))
	_agregar_deslizador(caja, "distancia_objeto", "Distancia objeto (mm)", 50.0, 800.0, 300.0)
	_agregar_deslizador(caja, "altura_objeto", "Altura objeto (mm)", 1.0, 40.0, 15.0)
	_agregar_deslizador(caja, "focal", "Foco de la lente (mm)", 30.0, 400.0, 120.0)
	_agregar_deslizador(caja, "apertura", "Apertura (mm)", 5.0, 60.0, 30.0)

	caja.add_child(_titulo("📊 Mediciones"))
	_mediciones = RichTextLabel.new()
	_mediciones.bbcode_enabled = true
	_mediciones.fit_content = true
	_mediciones.custom_minimum_size = Vector2(0.0, 120.0)
	caja.add_child(_mediciones)

	caja.add_child(_titulo("🧭 Explicación paso a paso"))
	_explicacion = RichTextLabel.new()
	_explicacion.bbcode_enabled = true
	_explicacion.fit_content = true
	_explicacion.custom_minimum_size = Vector2(0.0, 160.0)
	caja.add_child(_explicacion)

	var botones := HBoxContainer.new()
	botones.add_theme_constant_override("separation", 8)
	var b_json := Button.new()
	b_json.text = "💾 Exportar JSON"
	b_json.pressed.connect(func(): exportar_json_solicitado.emit())
	botones.add_child(b_json)
	var b_png := Button.new()
	b_png.text = "🖼️ Exportar PNG"
	b_png.pressed.connect(func(): exportar_png_solicitado.emit())
	botones.add_child(b_png)
	caja.add_child(botones)

func _titulo(texto: String) -> Label:
	var l := Label.new()
	l.text = texto
	l.add_theme_font_size_override("font_size", 15)
	return l

func _agregar_deslizador(caja: VBoxContainer, nombre: String, etiqueta: String,
		minimo: float, maximo: float, inicial: float) -> void:
	var fila := VBoxContainer.new()
	var l := Label.new()
	l.text = etiqueta
	l.add_theme_font_size_override("font_size", 12)
	fila.add_child(l)
	var slider := HSlider.new()
	slider.min_value = minimo
	slider.max_value = maximo
	slider.value = inicial
	slider.step = 1.0
	slider.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	var valor := Label.new()
	valor.text = "%.0f mm" % inicial
	valor.add_theme_font_size_override("font_size", 11)
	slider.value_changed.connect(func(v: float):
		valor.text = "%.0f mm" % v
		parametro_cambiado.emit(nombre, v))
	fila.add_child(slider)
	fila.add_child(valor)
	caja.add_child(fila)
	_deslizadores[nombre] = slider
	_etiquetas_valor[nombre] = valor

func valor(nombre: String) -> float:
	return _deslizadores[nombre].value if _deslizadores.has(nombre) else NAN

## Fija un valor sin emitir la señal (p. ej. al cambiar de escena).
func fijar_valor(nombre: String, v: float) -> void:
	if _deslizadores.has(nombre):
		_deslizadores[nombre].set_value_no_signal(v)
		_etiquetas_valor[nombre].text = "%.0f mm" % v

func mostrar_mediciones(texto: String) -> void:
	_mediciones.text = texto

func mostrar_explicacion(lineas: Array) -> void:
	var texto: String = ""
	for l in lineas:
		texto += "• " + str(l) + "\n"
	_explicacion.text = texto
