extends "res://tests/prueba_base.gd"
## Pruebas de integración de la escena de la UI (headless): la escena principal
## debe construirse sin errores y orquestar el banco, los haces y el panel.
## NOTA: los nodos se insertan en el árbol real (root) para que _ready() se dispare.

func _arbol() -> SceneTree:
	return Engine.get_main_loop() as SceneTree

func probar_escena_principal_carga() -> void:
	var packed = load("res://scenes/main.tscn")
	afirmar_no_nulo(packed, "main.tscn se carga")
	var raiz = packed.instantiate()
	afirmar_no_nulo(raiz, "la escena se instancia")
	afirmar(raiz is Control, "la raíz es un Control")

	# Se añade al árbol real para que _ready() construya la UI.
	var contenedor := Node.new()
	contenedor.name = "ContenedorPrueba"
	_arbol().root.add_child(contenedor)
	contenedor.add_child(raiz)

	afirmar(raiz.get_child_count() > 0, "la UI se construyó con hijos")

	var subvistas: Array = []
	_buscar_tipo(raiz, "SubViewport", subvistas)
	afirmar(subvistas.size() >= 1, "existe la SubViewport de la vista 3D")

	var controles: Array = []
	_buscar_tipo(raiz, "Control", controles)
	afirmar(controles.size() > 10, "la UI tiene controles (diagrama 2D, plano focal, panel)")

	contenedor.queue_free()

func probar_ui_tiene_3d() -> void:
	var packed = load("res://scenes/main.tscn")
	var raiz = packed.instantiate()
	var contenedor := Node.new()
	_arbol().root.add_child(contenedor)
	contenedor.add_child(raiz)

	var nodos3d: Array = []
	_buscar_tipo(raiz, "Node3D", nodos3d)
	afirmar(nodos3d.size() >= 2, "hay mundo 3D con visualizador y cámara")

	var camaras: Array = []
	_buscar_tipo(raiz, "Camera3D", camaras)
	afirmar(camaras.size() >= 1, "hay una Camera3D orbital")

	var luces: Array = []
	_buscar_tipo(raiz, "Light3D", luces)
	afirmar(luces.size() >= 1, "hay iluminación en la escena 3D")

	contenedor.queue_free()

func probar_scripts_ui_compilan() -> void:
	for ruta in [
		"res://scripts/ui/main.gd",
		"res://scripts/ui/panel_control.gd",
		"res://scripts/ui/visualizador_3d.gd",
		"res://scripts/ui/camara_orbital.gd",
		"res://scripts/ui/diagrama_rayos_2d.gd",
		"res://scripts/ui/plano_focal_2d.gd",
	]:
		var script = load(ruta)
		afirmar_no_nulo(script, "%s compila" % ruta.get_file())
		if script != null:
			afirmar(script.can_instantiate(), "%s puede instanciarse" % ruta.get_file())

func probar_visualizador_con_banco() -> void:
	var visualizador = load("res://scripts/ui/visualizador_3d.gd").new()
	var contenedor := Node3D.new()
	_arbol().root.add_child(contenedor)
	contenedor.add_child(visualizador)

	var banco = load("res://scripts/optics/banco_optico.gd").escena_lente_delgada()
	var motor = load("res://scripts/optics/motor_trazado.gd").new()
	var haz: Dictionary = motor.trazar_haces_clasicos(
		Vector3(banco.posicion_objeto(), banco.altura_objeto, 0.0), banco.elementos, 30.0)
	var segmentos := {}
	for clase in haz.keys():
		segmentos[clase] = haz[clase]
	visualizador.actualizar(banco, segmentos)

	var elementos: Node = visualizador.get_node_or_null("Elementos")
	afirmar_no_nulo(elementos, "el visualizador crea el nodo de elementos")
	if elementos != null:
		afirmar(elementos.get_child_count() == banco.elementos.size(),
			"un nodo 3D por cada elemento del banco")
	var rayos: Node = visualizador.get_node_or_null("Rayos")
	afirmar_no_nulo(rayos, "el visualizador crea el nodo de rayos")
	if rayos != null:
		var total: int = 0
		for clase in segmentos.keys():
			total += segmentos[clase].size()
		afirmar(rayos.get_child_count() > 0 and rayos.get_child_count() <= total,
			"cada tramo se dibuja como malla")
	contenedor.queue_free()

func probar_camara_orbital_responde() -> void:
	var camara = load("res://scripts/ui/camara_orbital.gd").new()
	var contenedor := Node3D.new()
	_arbol().root.add_child(contenedor)
	contenedor.add_child(camara)
	camara.centrar_en(Vector3(100.0, 0.0, 0.0))
	afirmar_cerca(camara.objetivo.x, 100.0, 1e-6, "la cámara centra su objetivo")
	camara.vista_lateral()
	afirmar_cerca(camara.global_position.x, 100.0, 1.0, "vista lateral: la cámara queda sobre +Z")
	contenedor.queue_free()

func _buscar_tipo(nodo: Node, tipo: String, salida: Array) -> void:
	for hijo in nodo.get_children():
		if hijo.is_class(tipo):
			salida.append(hijo)
		_buscar_tipo(hijo, tipo, salida)
