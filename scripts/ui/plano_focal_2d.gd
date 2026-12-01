extends Control
## Plano focal 2D: dibuja el diagrama de manchas (spot diagram) del sensor
## y su círculo de contención del 90 %.

var impactos: Array = []          # Array de Vector2 (mm)
var radio_rms: float = 0.0
var radio_contencion: float = 0.0
var apertura: float = 30.0

func actualizar(p_impactos: Array, p_rms: float, p_contencion: float, p_apertura: float) -> void:
	impactos = p_impactos
	radio_rms = p_rms
	radio_contencion = p_contencion
	apertura = p_apertura
	queue_redraw()

func _draw() -> void:
	draw_rect(Rect2(Vector2.ZERO, size), Color(0.07, 0.08, 0.1))
	var centro: Vector2 = size * 0.5
	var escala_px: float = minf(size.x, size.y) * 0.5 / maxf(1e-6, apertura)

	# Rejilla polar
	for r in [0.25, 0.5, 0.75, 1.0]:
		draw_arc(centro, apertura * escala_px * r, 0.0, TAU, 64,
			Color(1, 1, 1, 0.12), 1.0)
	draw_line(centro - Vector2(size.x * 0.45, 0.0), centro + Vector2(size.x * 0.45, 0.0),
		Color(1, 1, 1, 0.12))
	draw_line(centro - Vector2(0.0, size.y * 0.45), centro + Vector2(0.0, size.y * 0.45),
		Color(1, 1, 1, 0.12))

	# Puntos de impacto
	for p in impactos:
		var pos: Vector2 = centro + Vector2(p.x, -p.y) * escala_px
		draw_circle(pos, 2.2, Color(1.0, 0.75, 0.25, 0.85))

	# Círculo de contención 90 %
	if radio_contencion > 0.0:
		draw_arc(centro, radio_contencion * escala_px, 0.0, TAU, 96,
			Color(0.3, 0.9, 1.0, 0.9), 2.0)
	# Radio RMS
	if radio_rms > 0.0:
		draw_arc(centro, radio_rms * escala_px, 0.0, TAU, 96,
			Color(1.0, 0.4, 0.4, 0.9), 1.5)

	var texto: String = "Manchas · RMS %.3f mm · r90 %.3f mm · %d rayos" % [
		radio_rms, radio_contencion, impactos.size()]
	draw_string(ThemeDB.fallback_font, Vector2(10.0, size.y - 10.0), texto,
		HORIZONTAL_ALIGNMENT_LEFT, -1, 12, Color(0.8, 0.82, 0.86))
