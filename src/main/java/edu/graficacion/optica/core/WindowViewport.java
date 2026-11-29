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
    public double mundoMinX = -80.0, mundoMaxX = 80.0;
    public double mundoMinY = -40.0, mundoMaxY = 40.0;

    /** Extensión del viewport en píxeles. */
    public double pixelMinX = 0.0, pixelMaxX = 900.0;
    public double pixelMinY = 0.0, pixelMaxY = 560.0;

    /**
     * Mapea un punto del mundo a píxeles del viewport.
     * El eje Y del mundo apunta hacia arriba; el del canvas, hacia abajo (se invierte).
     */
    public double[] mundoAPixel(double mx, double my) {
        double px = (mx - mundoMinX) / (mundoMaxX - mundoMinX) * (pixelMaxX - pixelMinX) + pixelMinX;
        double py = (mundoMaxY - my) / (mundoMaxY - mundoMinY) * (pixelMaxY - pixelMinY) + pixelMinY;
        return new double[]{px, py};
    }

    /** Mapea un punto de píxeles de vuelta al mundo (para interacción del usuario). */
    public double[] pixelAMundo(double px, double py) {
        double mx = (px - pixelMinX) / (pixelMaxX - pixelMinX) * (mundoMaxX - mundoMinX) + mundoMinX;
        double my = mundoMaxY - (py - pixelMinY) / (pixelMaxY - pixelMinY) * (mundoMaxY - mundoMinY);
        return new double[]{mx, my};
    }

    /**
     * Aplica zoom centrado en un punto del mundo (sincronización entre viewports,
     * tema 3.10). factor &lt; 1 acerca; factor &gt; 1 aleja.
     */
    public void zoom(double factor, double centroMundoX, double centroMundoY) {
        double nuevoAncho = (mundoMaxX - mundoMinX) * factor;
        double nuevoAlto = (mundoMaxY - mundoMinY) * factor;
        double fx = (centroMundoX - mundoMinX) / (mundoMaxX - mundoMinX);
        double fy = (centroMundoY - mundoMinY) / (mundoMaxY - mundoMinY);
        mundoMinX = centroMundoX - fx * nuevoAncho;
        mundoMaxX = mundoMinX + nuevoAncho;
        mundoMinY = centroMundoY - fy * nuevoAlto;
        mundoMaxY = mundoMinY + nuevoAlto;
    }

    /** Ancho visible de la ventana del mundo (mm). */
    public double anchoMundo() {
        return mundoMaxX - mundoMinX;
    }
}
