package edu.graficacion.optica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.graficacion.optica.core.WindowViewport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de la transformación window-viewport (T2.4 y T2.6, tema 3.10):
 * escalado mundo(mm) ↔ píxeles y zoom centrado.
 */
class WindowViewportTest {

    private static final double DELTA = 1.0e-9;

    @Test
    @DisplayName("mundoAPixel y pixelAMundo son inversas entre sí")
    void idaYVuelta() {
        WindowViewport wv = new WindowViewport();
        double[] mundo = {25.0, -10.0};
        double[] pixel = wv.mundoAPixel(mundo[0], mundo[1]);
        double[] vuelta = wv.pixelAMundo(pixel[0], pixel[1]);
        assertEquals(mundo[0], vuelta[0], DELTA);
        assertEquals(mundo[1], vuelta[1], DELTA);
    }

    @Test
    @DisplayName("El eje Y del mundo apunta hacia arriba en pantalla (inversión vertical)")
    void ejeYInvertido() {
        WindowViewport wv = new WindowViewport();
        double[] arriba = wv.mundoAPixel(0, 10);
        double[] abajo = wv.mundoAPixel(0, -10);
        assertTrue(arriba[1] < abajo[1], "y mayor en el mundo → píxel menor en pantalla");
    }

    @Test
    @DisplayName("El zoom reduce la ventana del mundo manteniendo el centro fijo")
    void zoomCentrado() {
        WindowViewport wv = new WindowViewport();
        double anchoAntes = wv.anchoMundo();
        double[] pixelAntes = wv.mundoAPixel(10.0, 0.0); // antes del zoom
        wv.zoom(0.5, 10.0, 0.0);
        assertEquals(anchoAntes / 2.0, wv.anchoMundo(), 1.0e-6);
        // El punto del centro del zoom queda en el mismo píxel
        double[] pixelDespues = wv.mundoAPixel(10.0, 0.0);
        assertEquals(pixelAntes[0], pixelDespues[0], 1.0e-6);
        assertEquals(pixelAntes[1], pixelDespues[1], 1.0e-6);
    }
}
