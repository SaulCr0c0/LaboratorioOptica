extends Node3D
## Visualizador 3D del banco óptico: construye la mesa, los elementos ópticos
## (lentes, espejos, diafragmas, sensor) y los haces de rayos trazados.
##
## Escala de la escena: 1 unidad Godot = 1 mm del banco óptico.

const SegmentoTrazadoScript = preload("res://scripts/optics/segmento_trazado.gd")

## Colores por clase de rayo.
var colores_rayos := {
	"PRINCIPAL": Color(1.0, 0.85, 0.2),
	"MARGINAL": Color(0.2, 0.9, 1.0),
	"ORDINARIO": Color(1.0, 0.45, 0.15),
}

var _nodo_banco: Node3D
var _nodo_rayos: Node3D
var _nodo_elementos: Node3D

func _ready() -> void:
	_asegurar_nodos()

## Construye la estructura de nodos si aún no existe (también fuera del árbol de escena).
func _asegurar_nodos() -> void:
	if _nodo_elementos != null:
		return
	_nodo_banco = Node3D.new()
	_nodo_banco.name = "Banco"
	add_child(_nodo_banco)
	_nodo_elementos = Node3D.new()
	_nodo_elementos.name = "Elementos"
	add_child(_nodo_elementos)
	_nodo_rayos = Node3D.new()
	_nodo_rayos.name = "Rayos"
	add_child(_nodo_rayos)
	_construir_mesa()

## Limpia y vuelve a dibujar elementos + rayos según el banco y los segmentos dados.
func actualizar(banco, segmentos_por_clase: Dictionary) -> void:
	_asegurar_nodos()
	for hijo in _nodo_elementos.get_children():
		hijo.queue_free()
	for hijo in _nodo_rayos.get_children():
		hijo.queue_free()
	if banco == null:
		return
	for e in banco.elementos:
		_nodo_elementos.add_child(_crear_elemento(e))
	for clase in segmentos_por_clase.keys():
		var color: Color = colores_rayos.get(clase, Color(0.9, 0.9, 0.9))
		for seg in segmentos_por_clase[clase]:
			var nodo := _crear_rayo(seg, color)
			if nodo != null:
				_nodo_rayos.add_child(nodo)

# ---------------------------------------------------------------------------
# Construcción de la geometría
# ---------------------------------------------------------------------------

## Mesa óptica: riel central + base oscura.
func _construir_mesa() -> void:
	var base := MeshInstance3D.new()
	var malla_base := BoxMesh.new()
	malla_base.size = Vector3(1400.0, 20.0, 260.0)
	base.mesh = malla_base
	base.position = Vector3(250.0, -70.0, 0.0)
	var mat_base := StandardMaterial3D.new()
	mat_base.albedo_color = Color(0.12, 0.13, 0.16)
	mat_base.roughness = 0.6
	mat_base.metallic = 0.4
	base.material_override = mat_base
	_nodo_banco.add_child(base)

	var riel := MeshInstance3D.new()
	var malla_riel := BoxMesh.new()
	malla_riel.size = Vector3(1400.0, 8.0, 40.0)
	riel.mesh = malla_riel
	riel.position = Vector3(250.0, -56.0, 0.0)
	var mat_riel := StandardMaterial3D.new()
	mat_riel.albedo_color = Color(0.35, 0.37, 0.4)
	mat_riel.metallic = 0.8
	mat_riel.roughness = 0.3
	riel.material_override = mat_riel
	_nodo_banco.add_child(riel)

	# Rejilla sutil de referencia sobre la mesa.
	for i in range(-6, 13):
		var marca := MeshInstance3D.new()
		var malla_marca := BoxMesh.new()
		malla_marca.size = Vector3(1.5, 0.6, 120.0)
		marca.mesh = malla_marca
		marca.position = Vector3(i * 100.0, -51.6, 0.0)
		var mat_marca := StandardMaterial3D.new()
		mat_marca.albedo_color = Color(0.5, 0.52, 0.55)
		mat_marca.emission_enabled = true
		mat_marca.emission = Color(0.25, 0.27, 0.3)
		marca.material_override = mat_marca
		_nodo_banco.add_child(marca)

	# Eje óptico visual (línea tenue a lo largo del banco).
	var eje := MeshInstance3D.new()
	var malla_eje := CylinderMesh.new()
	malla_eje.top_radius = 0.8
	malla_eje.bottom_radius = 0.8
	malla_eje.height = 1400.0
	eje.mesh = malla_eje
	eje.rotation_degrees = Vector3(0.0, 0.0, 90.0)
	eje.position = Vector3(250.0, 0.0, 0.0)
	var mat_eje := StandardMaterial3D.new()
	mat_eje.albedo_color = Color(0.4, 0.75, 1.0)
	mat_eje.emission_enabled = true
	mat_eje.emission = Color(0.15, 0.4, 0.7)
	mat_eje.emission_energy_multiplier = 1.4
	eje.material_override = mat_eje
	_nodo_banco.add_child(eje)

## Crea el nodo 3D de un elemento óptico según su tipo.
func _crear_elemento(e) -> Node3D:
	var raiz := Node3D.new()
	raiz.name = e.nombre
	raiz.position = Vector3(e.posicion_x, 0.0, 0.0)

	match e.tipo:
		"LENTE_DELGADA":
			raiz.add_child(_malla_lente_delgada(e))
		"LENTE_GRUESA":
			raiz.add_child(_malla_lente_gruesa(e))
		"ESPEJO":
			raiz.add_child(_malla_espejo(e))
		"DIAFRAGMA":
			raiz.add_child(_malla_diafragma(e))
		"SENSOR":
			raiz.add_child(_malla_sensor(e))
		"OBJETO":
			raiz.add_child(_malla_objeto(e))
	raiz.add_child(_malla_soporte(e))
	return raiz

func _malla_lente_delgada(e) -> MeshInstance3D:
	var mi := MeshInstance3D.new()
	var cilindro := CylinderMesh.new()
	cilindro.top_radius = e.apertura_radio
	cilindro.bottom_radius = e.apertura_radio
	cilindro.height = 4.0
	cilindro.radial_segments = 64
	mi.mesh = cilindro
	mi.rotation_degrees = Vector3(0.0, 0.0, 90.0)
	mi.material_override = _material_cristal(Color(0.55, 0.78, 1.0, 0.35))
	return mi

func _malla_lente_gruesa(e) -> Node3D:
	var raiz := Node3D.new()
	# Silueta biconvexa: dos tapas esféricas + disco central.
	var disco := MeshInstance3D.new()
	var cilindro := CylinderMesh.new()
	cilindro.top_radius = e.apertura_radio
	cilindro.bottom_radius = e.apertura_radio
	cilindro.height = e.grosor
	cilindro.radial_segments = 64
	disco.mesh = cilindro
	disco.rotation_degrees = Vector3(0.0, 0.0, 90.0)
	disco.material_override = _material_cristal(Color(0.62, 0.85, 1.0, 0.4))
	raiz.add_child(disco)
	var borde := MeshInstance3D.new()
	var toro := TorusMesh.new()
	toro.inner_radius = e.apertura_radio - 2.5
	toro.outer_radius = e.apertura_radio
	borde.mesh = toro
	borde.rotation_degrees = Vector3(0.0, 90.0, 0.0)
	var mat_borde := StandardMaterial3D.new()
	mat_borde.albedo_color = Color(0.75, 0.85, 0.95)
	mat_borde.metallic = 0.7
	mat_borde.roughness = 0.25
	borde.material_override = mat_borde
	raiz.add_child(borde)
	return raiz

func _malla_espejo(e) -> MeshInstance3D:
	var mi := MeshInstance3D.new()
	var cilindro := CylinderMesh.new()
	cilindro.top_radius = e.apertura_radio
	cilindro.bottom_radius = e.apertura_radio
	cilindro.height = 6.0
	cilindro.radial_segments = 64
	mi.mesh = cilindro
	mi.rotation_degrees = Vector3(0.0, 0.0, 90.0)
	var mat := StandardMaterial3D.new()
	mat.albedo_color = Color(0.9, 0.92, 0.95)
	mat.metallic = 1.0
	mat.roughness = 0.05
	mi.material_override = mat
	return mi

func _malla_diafragma(e) -> Node3D:
	var raiz := Node3D.new()
	var lamina := MeshInstance3D.new()
	var caja := BoxMesh.new()
	caja.size = Vector3(3.0, e.apertura_radio * 2.0 + 20.0, e.apertura_radio * 2.0 + 20.0)
	lamina.mesh = caja
	var mat := StandardMaterial3D.new()
	mat.albedo_color = Color(0.15, 0.15, 0.17)
	mat.roughness = 0.8
	lamina.material_override = mat
	raiz.add_child(lamina)
	# El hueco se representa con un anillo luminoso del radio de apertura.
	var anillo := MeshInstance3D.new()
	var toro := TorusMesh.new()
	toro.inner_radius = e.apertura_radio - 1.5
	toro.outer_radius = e.apertura_radio + 1.5
	anillo.mesh = toro
	anillo.rotation_degrees = Vector3(0.0, 90.0, 0.0)
	var mat_anillo := StandardMaterial3D.new()
	mat_anillo.albedo_color = Color(1.0, 0.6, 0.2)
	mat_anillo.emission_enabled = true
	mat_anillo.emission = Color(1.0, 0.5, 0.1)
	anillo.material_override = mat_anillo
	raiz.add_child(anillo)
	return raiz

func _malla_sensor(e) -> Node3D:
	var raiz := Node3D.new()
	var pantalla := MeshInstance3D.new()
	var plano := BoxMesh.new()
	plano.size = Vector3(3.0, e.apertura_radio * 2.0, e.apertura_radio * 2.0)
	pantalla.mesh = plano
	var mat := StandardMaterial3D.new()
	mat.albedo_color = Color(0.92, 0.92, 0.9)
	mat.roughness = 0.9
	pantalla.material_override = mat
	raiz.add_child(pantalla)
	var marco := MeshInstance3D.new()
	var toro := TorusMesh.new()
	toro.inner_radius = e.apertura_radio * 1.414 - 2.0
	toro.outer_radius = e.apertura_radio * 1.414 + 2.0
	marco.mesh = toro
	marco.rotation_degrees = Vector3(0.0, 90.0, 0.0)
	var mat_marco := StandardMaterial3D.new()
	mat_marco.albedo_color = Color(0.85, 0.3, 0.25)
	mat_marco.emission_enabled = true
	mat_marco.emission = Color(0.6, 0.15, 0.1)
	marco.material_override = mat_marco
	raiz.add_child(marco)
	return raiz

func _malla_objeto(e) -> Node3D:
	var raiz := Node3D.new()
	# Objeto dibujado como flecha luminosa sobre el eje (altura = apertura).
	var asta := MeshInstance3D.new()
	var cilindro := CylinderMesh.new()
	cilindro.top_radius = 1.2
	cilindro.bottom_radius = 1.2
	cilindro.height = e.apertura_radio
	asta.mesh = cilindro
	asta.position = Vector3(0.0, e.apertura_radio * 0.5, 0.0)
	var mat := StandardMaterial3D.new()
	mat.albedo_color = Color(1.0, 0.8, 0.3)
	mat.emission_enabled = true
	mat.emission = Color(1.0, 0.7, 0.2)
	mat.emission_energy_multiplier = 1.6
	asta.material_override = mat
	raiz.add_child(asta)
	var punta := MeshInstance3D.new()
	var cono := CylinderMesh.new()
	cono.top_radius = 0.0
	cono.bottom_radius = 3.5
	cono.height = 8.0
	punta.mesh = cono
	punta.position = Vector3(0.0, e.apertura_radio + 4.0, 0.0)
	punta.material_override = mat
	raiz.add_child(punta)
	# Fuente de luz real (luz puntual tenue) para dar volumen a la escena.
	var luz := OmniLight3D.new()
	luz.position = Vector3(0.0, e.apertura_radio * 0.5, 0.0)
	luz.light_color = Color(1.0, 0.85, 0.55)
	luz.light_energy = 1.2
	luz.omni_range = 400.0
	raiz.add_child(luz)
	return raiz

## Soporte/montura metálica que "sostiene" cada elemento sobre el riel.
func _malla_soporte(e) -> MeshInstance3D:
	var soporte := MeshInstance3D.new()
	var caja := BoxMesh.new()
	caja.size = Vector3(16.0, 52.0, 16.0)
	soporte.mesh = caja
	soporte.position = Vector3(0.0, -26.0, 0.0)
	var mat := StandardMaterial3D.new()
	mat.albedo_color = Color(0.28, 0.3, 0.33)
	mat.metallic = 0.85
	mat.roughness = 0.35
	soporte.material_override = mat
	return soporte

## Cilindro delgado entre dos puntos: la representación de un tramo de rayo.
func _crear_rayo(seg, color: Color) -> MeshInstance3D:
	var largo: float = seg.longitud()
	if largo < 1e-6:
		return null
	var mi := MeshInstance3D.new()
	var cilindro := CylinderMesh.new()
	cilindro.top_radius = 0.7
	cilindro.bottom_radius = 0.7
	cilindro.height = largo
	cilindro.radial_segments = 12
	mi.mesh = cilindro
	mi.position = seg.punto_medio()
	var dir: Vector3 = seg.direccion()
	# El cilindro nace alineado con +Y: se rota para alinearlo con la dirección del tramo.
	mi.quaternion = Quaternion(Vector3.UP, dir)
	var mat := StandardMaterial3D.new()
	mat.albedo_color = color
	mat.emission_enabled = true
	mat.emission = color
	mat.emission_energy_multiplier = 2.2
	mat.roughness = 0.4
	mi.material_override = mat
	return mi

## Material de cristal transparente para las lentes.
func _material_cristal(color: Color) -> StandardMaterial3D:
	var mat := StandardMaterial3D.new()
	mat.albedo_color = color
	mat.transparency = BaseMaterial3D.TRANSPARENCY_ALPHA
	mat.roughness = 0.05
	mat.metallic = 0.1
	mat.cull_mode = BaseMaterial3D.CULL_DISABLED
	return mat
