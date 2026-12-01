extends Camera3D
## Cámara orbital para la vista 3D del banco óptico.
## Arrastrar = orbitar · Rueda = zoom · Clic derecho + arrastrar = desplazar (pan).

@export var objetivo: Vector3 = Vector3(0.0, 0.0, 0.0)
@export var distancia: float = 600.0
@export var distancia_min: float = 30.0
@export var distancia_max: float = 5000.0
@export var sensibilidad_orbita: float = 0.005
@export var sensibilidad_pan: float = 0.6

var _yaw: float = -0.6
var _pitch: float = -0.35
var _arrastrando_orbita: bool = false
var _arrastrando_pan: bool = false

func _ready() -> void:
	_actualizar()

func _unhandled_input(event: InputEvent) -> void:
	if event is InputEventMouseButton:
		if event.button_index == MOUSE_BUTTON_LEFT:
			_arrastrando_orbita = event.pressed
		elif event.button_index == MOUSE_BUTTON_RIGHT:
			_arrastrando_pan = event.pressed
		elif event.button_index == MOUSE_BUTTON_WHEEL_UP and event.pressed:
			distancia = clampf(distancia * 0.9, distancia_min, distancia_max)
			_actualizar()
		elif event.button_index == MOUSE_BUTTON_WHEEL_DOWN and event.pressed:
			distancia = clampf(distancia * 1.1, distancia_min, distancia_max)
			_actualizar()
	elif event is InputEventMouseMotion:
		if _arrastrando_orbita:
			_yaw -= event.relative.x * sensibilidad_orbita
			_pitch = clampf(_pitch - event.relative.y * sensibilidad_orbita, -1.5, 1.5)
			_actualizar()
		elif _arrastrando_pan:
			var derecha: Vector3 = global_transform.basis.x
			var arriba: Vector3 = global_transform.basis.y
			objetivo -= derecha * event.relative.x * sensibilidad_pan * distancia * 0.001
			objetivo += arriba * event.relative.y * sensibilidad_pan * distancia * 0.001
			_actualizar()

## Centra la cámara en un punto del banco (usado por el panel de control).
func centrar_en(punto: Vector3) -> void:
	objetivo = punto
	_actualizar()

func vista_lateral() -> void:
	_yaw = -PI / 2.0
	_pitch = 0.0
	_actualizar()

func vista_3_4() -> void:
	_yaw = -0.6
	_pitch = -0.35
	_actualizar()

func vista_frontal() -> void:
	_yaw = 0.0
	_pitch = 0.0
	_actualizar()

func _actualizar() -> void:
	var offset: Vector3 = Vector3(
		cos(_pitch) * cos(_yaw),
		-sin(_pitch),
		cos(_pitch) * sin(_yaw)) * distancia
	global_position = objetivo + offset
	look_at_from_position(global_position, objetivo, Vector3.UP)
