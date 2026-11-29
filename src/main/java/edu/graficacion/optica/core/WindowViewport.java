package edu.graficacion.optica.core;

/**
 * Transformación window-viewport: mapea coordenadas del mundo (banco óptico, en mm)
 * a coordenadas de pantalla (píxeles del viewport del diagrama 2D) y viceversa.
 * Permite el escalado del banco completo (mm) a la mancha focal (µm) y el
 * zoom sincronizado entre viewports.
 *
 * <p>Temas: 3.10 (window-viewport) · HU-3 · Sprint 2 · Tareas T2.4, T2.6</p>
 */
public class WindowViewport {

    /** Extensión de la ventana en el mundo (mm). */
    public double mundoMinX = 0.0, mundoMaxX = 100.0;
    public double mundoMinY = -50.0, mundoMaxY = 50.0;

    /** Extensión del viewport en píxeles. */
    public double pixelMinX = 0.0, pixelMaxX = 800.0;
    public double pixelMinY = 0.0, pixelMaxY = 600.0;

    /** Mapea un punto del mundo a píxeles del viewport. */
    public double[] mundoAPixel(double mx, double my) {
        // TODO(S2/T2.4)
        throw new UnsupportedOperationException("TODO(S2/T2.4)");
    }

    /** Mapea un punto de píxeles de vuelta al mundo (para interacción del usuario). */
    public double[] pixelAMundo(double px, double py) {
        // TODO(S2/T2.4)
        throw new UnsupportedOperationException("TODO(S2/T2.4)");
    }

    /** Aplica zoom centrado en un punto del mundo (sincronización entre viewports). */
    public void zoom(double factor, double centroMundoX, double centroMundoY) {
        // TODO(S2/T2.6)
        throw new UnsupportedOperationException("TODO(S2/T2.6)");
    }
}
