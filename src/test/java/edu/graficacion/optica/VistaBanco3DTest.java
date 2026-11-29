package edu.graficacion.optica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.graficacion.optica.core.Cuaternio;
import edu.graficacion.optica.ui.VistaBanco3D;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de la órbita de cámara con cuaternios (T3.4): rotación sin gimbal
 * lock en ningún eje, límite de elevación, zoom acotado y matriz afín
 * ortonormal lista para la cámara de JavaFX.
 */
class VistaBanco3DTest {

    private static final double DELTA = 1.0e-9;

    private static void assertOrtonormal(double[][] m) {
        // Columnas de la rotación ortonormales (producto punto y módulo)
        for (int i = 0; i < 3; i++) {
            double norma = 0.0;
            for (int f = 0; f < 3; f++) {
                assertTrue(Double.isFinite(m[f][i]), "coeficientes finitos");
                norma += m[f][i] * m[f][i];
            }
            assertEquals(1.0, norma, 1.0e-9, "columna " + i + " unitaria");
            for (int j = i + 1; j < 3; j++) {
                double dot = 0.0;
                for (int f = 0; f < 3; f++) {
                    dot += m[f][i] * m[f][j];
                }
                assertEquals(0.0, dot, 1.0e-9, "columnas ortogonales");
            }
        }
        // Determinante +1 (rotación propia, sin reflexión)
        double det = m[0][0] * (m[1][1] * m[2][2] - m[1][2] * m[2][1])
                - m[0][1] * (m[1][0] * m[2][2] - m[1][2] * m[2][0])
                + m[0][2] * (m[1][0] * m[2][1] - m[1][1] * m[2][0]);
        assertEquals(1.0, det, 1.0e-9, "determinante +1");
    }

    @Test
    @DisplayName("Con orientación identidad la cámara queda en (0, 0, −distancia) mirando al banco")
    void identidadMantieneLaConfiguracionBase() {
        VistaBanco3D v = new VistaBanco3D();
        double[][] m = v.matrizCamara();
        assertEquals(0.0, m[0][3], DELTA);
        assertEquals(0.0, m[1][3], DELTA);
        assertEquals(-300.0, m[2][3], DELTA); // misma configuración base que la vista 3D del S2
        assertOrtonormal(m);
    }

    @Test
    @DisplayName("Orbitar actualiza acimut y elevación con cuaternio unitario")
    void orbitarActualizaLaOrientacion() {
        VistaBanco3D v = new VistaBanco3D();
        v.orbitar(0.3, 0.2);
        assertEquals(0.3, v.acimut, DELTA);
        assertEquals(0.2, v.elevacion, DELTA);
        double norma = Math.sqrt(v.orientacionCamara.w * v.orientacionCamara.w
                + v.orientacionCamara.x * v.orientacionCamara.x
                + v.orientacionCamara.y * v.orientacionCamara.y
                + v.orientacionCamara.z * v.orientacionCamara.z);
        assertEquals(1.0, norma, DELTA, "cuaternio unitario");
    }

    @Test
    @DisplayName("La cámara siempre queda sobre la esfera de órbita y mira al centro del banco")
    void laCamaraSiempreMiraElCentro() {
        VistaBanco3D v = new VistaBanco3D();
        v.centro = new double[]{50.0, 0.0, 0.0};
        v.orbitar(1.1, 0.5);
        double[] p = v.posicionCamara();
        double dx = p[0] - v.centro[0];
        double dy = p[1] - v.centro[1];
        double dz = p[2] - v.centro[2];
        assertEquals(v.distanciaCamara, Math.sqrt(dx * dx + dy * dy + dz * dz), DELTA);

        // La dirección hacia el centro es el eje +Z local de la cámara (la mirada)
        double[] mirada = v.orientacionCamara.rotar(new double[]{0.0, 0.0, 1.0});
        assertEquals(-dx / v.distanciaCamara, mirada[0], DELTA);
        assertEquals(-dy / v.distanciaCamara, mirada[1], DELTA);
        assertEquals(-dz / v.distanciaCamara, mirada[2], DELTA);
    }

    @Test
    @DisplayName("Órbitas sucesivas en cualquier eje mantienen la rotación válida (sin gimbal lock)")
    void orbitasMultiplesSinGimbalLock() {
        VistaBanco3D v = new VistaBanco3D();
        double[][] deltas = {
                {0.1, 0.05}, {-0.2, -0.15}, {3.1416, 0.3}, {0.0, -1.2},
                {100.0, 0.0}, {0.0, 100.0}, {-2.7, 1.5707}, {5.0, -5.0}
        };
        for (int i = 0; i < 50; i++) {
            double[] d = deltas[i % deltas.length];
            v.orbitar(d[0], d[1]);
            assertOrtonormal(v.matrizCamara());
        }
    }

    @Test
    @DisplayName("La elevación se limita antes de los polos (el paso por el polo sería gimbal lock)")
    void elevacionLimitadaAnteLosPolos() {
        VistaBanco3D v = new VistaBanco3D();
        v.orbitar(0.0, 100.0);
        assertEquals(v.elevacionMax, v.elevacion, DELTA);
        assertOrtonormal(v.matrizCamara());
        v.orbitar(0.0, -200.0);
        assertEquals(-v.elevacionMax, v.elevacion, DELTA);
        assertOrtonormal(v.matrizCamara());
    }

    @Test
    @DisplayName("Una vuelta completa de acimut devuelve la cámara al punto de partida")
    void vueltaCompletaDeAcimut() {
        VistaBanco3D v = new VistaBanco3D();
        v.orbitar(0.7, 0.3);
        double[] inicio = v.posicionCamara();
        v.orbitar(2.0 * Math.PI, 0.0);
        double[] fin = v.posicionCamara();
        assertEquals(inicio[0], fin[0], 1.0e-6);
        assertEquals(inicio[1], fin[1], 1.0e-6);
        assertEquals(inicio[2], fin[2], 1.0e-6);
    }

    @Test
    @DisplayName("El zoom acerca y aleja sin perder la orientación, acotado a [min, max]")
    void zoomAcotado() {
        VistaBanco3D v = new VistaBanco3D();
        v.orbitar(0.4, 0.1);
        Cuaternio orientacionAntes = v.orientacionCamara;

        v.hacerZoom(0.5);
        assertEquals(150.0, v.distanciaCamara, DELTA);
        v.hacerZoom(0.0001);
        assertEquals(v.distanciaMin, v.distanciaCamara, DELTA);
        v.hacerZoom(10000.0);
        assertEquals(v.distanciaMax, v.distanciaCamara, DELTA);

        assertEquals(orientacionAntes.w, v.orientacionCamara.w, DELTA);
        assertEquals(orientacionAntes.x, v.orientacionCamara.x, DELTA);
        assertEquals(orientacionAntes.y, v.orientacionCamara.y, DELTA);
        assertEquals(orientacionAntes.z, v.orientacionCamara.z, DELTA);
    }

    @Test
    @DisplayName("rotacionEje: rotación de 90° sobre +Y lleva +X a −Z")
    void rotacionEjeBasica() {
        double[] r = Cuaternio.rotacionEje(new double[]{0.0, 1.0, 0.0}, Math.PI / 2.0)
                .rotar(new double[]{1.0, 0.0, 0.0});
        assertEquals(0.0, r[0], DELTA);
        assertEquals(0.0, r[1], DELTA);
        assertEquals(-1.0, r[2], DELTA);
    }
}
