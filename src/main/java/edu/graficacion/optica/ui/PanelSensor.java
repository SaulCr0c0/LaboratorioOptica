package edu.graficacion.optica.ui;

import edu.graficacion.optica.analysis.SensorTensor;

/**
 * Vista del sensor/plano focal: muestra la imagen formada (tensor de radiancia)
 * como imagen en pantalla, con soporte para mapa de falso color de aberraciones.
 * Se implementa con ImageView + WritableImage de JavaFX.
 *
 * <p>Temas: 3.1, 3.10 · HU-6 · Sprint 4 · Tarea T4.1</p>
 */
public class PanelSensor {

    /** Tensor del sensor que alimenta esta vista. */
    public SensorTensor sensor = new SensorTensor();

    /** Si true, muestra el mapa de falso color en lugar del gris/RGB directo. */
    public boolean mostrarFalsoColor = false;

    /** Redibuja la vista desde el tensor (normalización + escala de color). */
    public void actualizar() {
        // TODO(S4/T4.1)
        throw new UnsupportedOperationException("TODO(S4/T4.1)");
    }
}
