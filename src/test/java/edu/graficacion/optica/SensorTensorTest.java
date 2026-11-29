package edu.graficacion.optica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.graficacion.optica.analysis.SensorTensor;
import edu.graficacion.optica.core.OpticaMatematica;
import edu.graficacion.optica.core.PuntoHomogeneo;
import edu.graficacion.optica.core.RayoOptico;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas del sensor virtual H×W (T4.1): acumulación de radiancia por
 * proyección perspectiva (intersección rayo-plano + factor de oblicuidad),
 * splat bilineal, normalización y recortes.
 */
class SensorTensorTest {

    private static final double DELTA = 1.0e-9;

    private static RayoOptico rayo(double ox, double oy, double oz, double dx, double dy, double dz) {
        RayoOptico r = new RayoOptico();
        r.origen = PuntoHomogeneo.desdeCartesiano(ox, oy, oz);
        r.direccion = new double[]{dx, dy, dz};
        return r;
    }

    private static SensorTensor sensorDePrueba() {
        SensorTensor s = new SensorTensor();
        s.alto = 4;
        s.ancho = 4;
        s.altoFisico = 4.0;
        s.anchoFisico = 4.0;
        s.reiniciar();
        return s;
    }

    private static final double[] PLANO = {0.0, 0.0, 0.0};
    private static final double[] NORMAL = {1.0, 0.0, 0.0};

    // ---------- T4.1: acumulación por proyección perspectiva ----------

    @Test
    @DisplayName("El rayo deposita su intensidad exactamente en el píxel que le corresponde")
    void acumulaEnElPixelEsperado() {
        SensorTensor s = sensorDePrueba();
        // Impacto en (y, z) = (0.5, 0.5) mm → columna = 2, fila = 1 en la malla 4×4 de 4×4 mm
        boolean impacto = s.acumularRayo(rayo(-10, 0.5, 0.5, 1, 0, 0), 20.0, PLANO, NORMAL);

        assertTrue(impacto);
        assertEquals(1.0, s.radiancia[1][2], DELTA);
        assertEquals(1.0, s.radianciaNormalizada(1, 2), DELTA);
        assertEquals(0.0, s.radiancia[0][0], DELTA);
    }

    @Test
    @DisplayName("La proyección perspectiva pondera por el coseno de oblicuidad |D·N|")
    void ponderaPorOblicuidad() {
        SensorTensor s = sensorDePrueba();
        // Rayo a 45° (dirección unitaria): |D·N| = √2/2 → deposita esa fracción de intensidad
        RayoOptico oblicuo = rayo(-1, 0, 0, 1, 1, 0);
        oblicuo.direccion = OpticaMatematica.normalizar(oblicuo.direccion);
        boolean impacto = s.acumularRayo(oblicuo, 10.0, PLANO, NORMAL);

        assertTrue(impacto);
        double total = 0.0;
        for (double[] renglon : s.radiancia) {
            for (double v : renglon) {
                total += v;
            }
        }
        assertEquals(Math.sqrt(2.0) / 2.0, total, DELTA);
    }

    @Test
    @DisplayName("El splat bilineal reparte el peso entre los 4 píxeles vecinos")
    void splatBilineal() {
        SensorTensor s = sensorDePrueba();
        // Impacto en (y, z) = (0, 0) mm → cae entre los píxeles (1,1), (1,2), (2,1), (2,2)
        s.acumularRayo(rayo(-10, 0, 0, 1, 0, 0), 20.0, PLANO, NORMAL);

        assertEquals(0.25, s.radiancia[1][1], DELTA);
        assertEquals(0.25, s.radiancia[1][2], DELTA);
        assertEquals(0.25, s.radiancia[2][1], DELTA);
        assertEquals(0.25, s.radiancia[2][2], DELTA);
    }

    // ---------- Recortes ----------

    @Test
    @DisplayName("No deposita rayos paralelos al sensor, fuera de él ni tramos que mueren antes")
    void recortesDelSensor() {
        SensorTensor s = sensorDePrueba();

        assertFalse(s.acumularRayo(rayo(-10, 0, 0, 0, 1, 0), 20.0, PLANO, NORMAL), "paralelo al sensor");
        assertFalse(s.acumularRayo(rayo(-10, 5, 0, 1, 0, 0), 20.0, PLANO, NORMAL), "fuera del área sensible");
        assertFalse(s.acumularRayo(rayo(-10, 0, 0, 1, 0, 0), 1.0, PLANO, NORMAL), "el tramo muere antes del plano");
        assertFalse(s.acumularRayo(rayo(10, 0, 0, 1, 0, 0), 20.0, PLANO, NORMAL), "el plano queda detrás del rayo");
        assertEquals(0.0, s.radianciaMaxima(), DELTA);
    }

    @Test
    @DisplayName("reiniciar pone el tensor a cero (nueva exposición)")
    void reiniciarPoneACero() {
        SensorTensor s = sensorDePrueba();
        s.acumularRayo(rayo(-10, 0.5, 0.5, 1, 0, 0), 20.0, PLANO, NORMAL);
        assertTrue(s.radianciaMaxima() > 0.0);

        s.reiniciar();
        assertEquals(0.0, s.radianciaMaxima(), DELTA);
        assertEquals(0.0, s.radianciaNormalizada(1, 2), DELTA);
    }
}
