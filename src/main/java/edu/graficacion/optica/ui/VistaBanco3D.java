package edu.graficacion.optica.ui;

import edu.graficacion.optica.core.Cuaternio;

/**
 * Vista 3D del banco óptico: órbita de la cámara mediante cuaternios (sin
 * gimbal lock) alrededor del sistema de elementos ópticos.
 * Se implementa sobre JavaFX 3D (SubScene + PerspectiveCamera + meshes).
 *
 * <p>Temas: 3.8 (orientación 3D) · HU-5 · Sprint 3 · Tarea T3.4</p>
 */
public class VistaBanco3D {

    /** Orientación actual de la cámara (cuaternio). */
    public Cuaternio orientacionCamara = new Cuaternio();

    /** Distancia de la cámara al centro del banco (mm). */
    public double distanciaCamara = 300.0;

    /** Órbita: aplica una rotación incremental (azimut, elevación) por cuaternios. */
    public void orbitar(double deltaAzimut, double deltaElevacion) {
        // TODO(S3/T3.4)
        throw new UnsupportedOperationException("TODO(S3/T3.4)");
    }

    /** Zoom de la cámara (acercar/alejar sin perder la orientación). */
    public void hacerZoom(double factor) {
        // TODO(S3/T3.4)
        throw new UnsupportedOperationException("TODO(S3/T3.4)");
    }
}
