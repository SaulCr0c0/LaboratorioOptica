package edu.graficacion.optica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.graficacion.optica.core.OpticaMatematica;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de reflexión especular, ley de Snell vectorial, ángulo crítico y
 * reflexión interna total con umbral ε (T1.4).
 */
class SnellYReflexionTest {

    private static final double DELTA = 1.0e-9;

    // ---------- Reflexión especular: R = I − 2(I·N)N ----------

    @Test
    @DisplayName("Reflexión frontal devuelve el rayo sobre sí mismo")
    void reflexionFrontal() {
        double[] r = OpticaMatematica.reflejar(new double[]{1, 0, 0}, new double[]{-1, 0, 0});
        assertArray(r, new double[]{-1, 0, 0});
    }

    @Test
    @DisplayName("Reflexión oblicua: ángulo de incidencia = ángulo de reflexión")
    void reflexionOblicua() {
        double[] i = OpticaMatematica.normalizar(new double[]{1, -1, 0});
        double[] n = {0, 1, 0};
        double[] r = OpticaMatematica.reflejar(i, n);
        assertArray(r, OpticaMatematica.normalizar(new double[]{1, 1, 0}));
        // Verificación numérica de la ley de reflexión
        assertEquals(Math.acos(-OpticaMatematica.punto(i, n)),
                Math.acos(OpticaMatematica.punto(r, n)), DELTA);
    }

    // ---------- Ley de Snell vectorial: n1·sin θ1 = n2·sin θ2 ----------

    @Test
    @DisplayName("Refracción normal: el rayo no se desvía")
    void refraccionNormal() {
        double[] t = OpticaMatematica.refractar(new double[]{1, 0, 0}, new double[]{-1, 0, 0}, 1.0, 1.5);
        assertNotNull(t);
        assertArray(t, new double[]{1, 0, 0});
    }

    @Test
    @DisplayName("Refracción oblicua cumple n1·sin θ1 = n2·sin θ2")
    void refraccionCumpleSnell() {
        double theta1 = Math.toRadians(30.0);
        double[] i = {Math.sin(theta1), -Math.cos(theta1), 0};
        double[] n = {0, 1, 0};
        double n1 = 1.0, n2 = 1.5;
        double[] t = OpticaMatematica.refractar(i, n, n1, n2);
        assertNotNull(t);
        double theta2 = Math.acos(-OpticaMatematica.punto(t, n));
        assertEquals(n1 * Math.sin(theta1), n2 * Math.sin(theta2), DELTA);
    }

    // ---------- Ángulo crítico y reflexión interna total (RIT) ----------

    @Test
    @DisplayName("Ángulo crítico θc = asin(n2/n1); no existe si n1 ≤ n2")
    void anguloCritico() {
        assertEquals(Math.asin(1.0 / 1.5), OpticaMatematica.anguloCritico(1.5, 1.0), DELTA);
        assertTrue(Double.isNaN(OpticaMatematica.anguloCritico(1.0, 1.5)));
    }

    @Test
    @DisplayName("Superado el ángulo crítico ocurre reflexión interna total (Snell devuelve null)")
    void reflexionInternaTotal() {
        double theta1 = Math.toRadians(60.0); // > θc ≈ 41.8° para n = 1.5 → aire
        double[] i = {Math.sin(theta1), -Math.cos(theta1), 0};
        double[] n = {0, 1, 0};
        assertNull(OpticaMatematica.refractar(i, n, 1.5, 1.0));
        assertTrue(OpticaMatematica.superaAnguloCritico(theta1, 1.5, 1.0));
    }

    @Test
    @DisplayName("Bajo el ángulo crítico el rayo se refracta (sin RIT)")
    void bajoElAnguloCritico() {
        double theta1 = Math.toRadians(30.0); // < θc
        double[] i = {Math.sin(theta1), -Math.cos(theta1), 0};
        double[] n = {0, 1, 0};
        assertNotNull(OpticaMatematica.refractar(i, n, 1.5, 1.0));
        assertFalse(OpticaMatematica.superaAnguloCritico(theta1, 1.5, 1.0));
    }

    // ---------- Estabilidad numérica: incidencias casi tangenciales ----------

    @Test
    @DisplayName("Incidencia casi tangencial (ε) hace fallback a RIT en lugar de NaN")
    void incidenciaTangencialEstable() {
        double[] i = OpticaMatematica.normalizar(new double[]{1, -1.0e-9, 0});
        double[] n = {0, 1, 0};
        assertNull(OpticaMatematica.refractar(i, n, 1.0, 1.5)); // cos θi < ε → fallback
    }

    private static void assertArray(double[] real, double[] esperado) {
        for (int k = 0; k < 3; k++) {
            assertEquals(esperado[k], real[k], DELTA, "componente " + k);
        }
    }
}
