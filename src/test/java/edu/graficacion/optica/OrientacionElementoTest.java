package edu.graficacion.optica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.graficacion.optica.core.Cuaternio;
import edu.graficacion.optica.optics.ElementoOptico;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de la interpolación de orientaciones de elementos con slerp (T3.6):
 * interpolación por el camino corto sin gimbal lock.
 */
class OrientacionElementoTest {

    private static final double DELTA = 1.0e-9;

    @Test
    @DisplayName("slerp interpola la orientación del elemento: alfa = 0 conserva, alfa = 1 alcanza el destino")
    void slerpInterpolaLaOrientacion() {
        Cuaternio destino = Cuaternio.orientarHacia(0.0, 1.0, 0.0); // +X local hacia +Y

        ElementoOptico inicio = ElementoOptico.crearLenteDelgada(0.0, 100.0, 20.0);
        inicio.interpolarOrientacion(destino, 0.0);
        double[] eje = inicio.orientacion.rotar(new double[]{1.0, 0.0, 0.0});
        assertEquals(1.0, eje[0], DELTA);
        assertEquals(0.0, eje[1], DELTA);

        ElementoOptico fin = ElementoOptico.crearLenteDelgada(0.0, 100.0, 20.0);
        fin.interpolarOrientacion(destino, 1.0);
        eje = fin.orientacion.rotar(new double[]{1.0, 0.0, 0.0});
        assertEquals(0.0, eje[0], DELTA);
        assertEquals(1.0, eje[1], DELTA);
    }

    @Test
    @DisplayName("A mitad de camino (alfa = 0.5) la orientación queda a 45° sobre el camino corto")
    void slerpMitadDeCamino() {
        ElementoOptico e = ElementoOptico.crearLenteDelgada(0.0, 100.0, 20.0);
        e.interpolarOrientacion(Cuaternio.orientarHacia(0.0, 1.0, 0.0), 0.5);

        double[] eje = e.orientacion.rotar(new double[]{1.0, 0.0, 0.0});
        assertEquals(Math.sqrt(0.5), eje[0], 1.0e-9);
        assertEquals(Math.sqrt(0.5), eje[1], 1.0e-9);

        double norma = Math.sqrt(e.orientacion.w * e.orientacion.w + e.orientacion.x * e.orientacion.x
                + e.orientacion.y * e.orientacion.y + e.orientacion.z * e.orientacion.z);
        assertEquals(1.0, norma, DELTA, "cuaternio unitario");
    }

    @Test
    @DisplayName("orientarHacia orienta el eje óptico local (+X) del elemento sin gimbal lock")
    void orientarHaciaActualizaElCuaternio() {
        ElementoOptico e = ElementoOptico.crearEspejo(10.0, 20.0);
        e.orientarHacia(0.0, 0.0, 1.0);
        double[] eje = e.orientacion.rotar(new double[]{1.0, 0.0, 0.0});
        assertEquals(0.0, eje[0], DELTA);
        assertEquals(0.0, eje[1], DELTA);
        assertEquals(1.0, eje[2], DELTA);

        // Caso degenerado (antiparalelo) resuelto sin gimbal lock
        e.orientarHacia(-1.0, 0.0, 0.0);
        eje = e.orientacion.rotar(new double[]{1.0, 0.0, 0.0});
        assertTrue(eje[0] < -1.0 + 1.0e-9, "el eje óptico apunta hacia −X");
    }
}
