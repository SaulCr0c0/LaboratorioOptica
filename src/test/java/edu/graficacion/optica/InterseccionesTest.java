package edu.graficacion.optica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.graficacion.optica.core.Cuadrica;
import edu.graficacion.optica.core.RayoOptico;
import edu.graficacion.optica.core.PuntoHomogeneo;
import edu.graficacion.optica.optics.SuperficieOptica;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de intersección rayo-superficie (T1.3): rayo-esfera (0, 1 y 2
 * intersecciones), rayo-plano (incluye caso paralelo) y rayo-cuádrica general,
 * descartando raíces negativas.
 */
class InterseccionesTest {

    private static final double DELTA = 1.0e-9;

    private static RayoOptico rayo(double ox, double oy, double oz, double dx, double dy, double dz) {
        RayoOptico r = new RayoOptico();
        r.origen = PuntoHomogeneo.desdeCartesiano(ox, oy, oz);
        r.direccion = new double[]{dx, dy, dz};
        return r;
    }

    private static SuperficieOptica esfera(double cx, double cy, double cz, double radio) {
        SuperficieOptica s = new SuperficieOptica();
        s.tipo = SuperficieOptica.Tipo.ESFERA;
        s.geometria = Cuadrica.esfera(cx, cy, cz, radio);
        return s;
    }

    private static SuperficieOptica plano(double px, double py, double pz, double nx, double ny, double nz) {
        SuperficieOptica s = new SuperficieOptica();
        s.tipo = SuperficieOptica.Tipo.PLANO;
        s.geometria = Cuadrica.plano(px, py, pz, nx, ny, nz);
        return s;
    }

    // ---------- Rayo-esfera (0, 1 y 2 intersecciones) ----------

    @Test
    @DisplayName("Rayo-esfera con 2 intersecciones: devuelve la más cercana (t = 3)")
    void esferaConDosIntersecciones() {
        assertEquals(3.0, esfera(0, 0, 0, 2).intersectar(rayo(-5, 0, 0, 1, 0, 0)), DELTA);
    }

    @Test
    @DisplayName("Rayo-esfera tangente: 1 intersección (t = 5)")
    void esferaTangente() {
        assertEquals(5.0, esfera(0, 0, 0, 2).intersectar(rayo(-5, 2, 0, 1, 0, 0)), DELTA);
    }

    @Test
    @DisplayName("Rayo-esfera que la esquiva: sin intersección")
    void esferaSinInterseccion() {
        assertTrue(Double.isNaN(esfera(0, 0, 0, 2).intersectar(rayo(-5, 3, 0, 1, 0, 0))));
    }

    @Test
    @DisplayName("Raíces negativas descartadas: desde dentro sale por t = 2")
    void raicesNegativasDescartadas() {
        assertEquals(2.0, esfera(0, 0, 0, 2).intersectar(rayo(0, 0, 0, 1, 0, 0)), DELTA);
    }

    @Test
    @DisplayName("Impactos detrás del rayo no cuentan")
    void impactoDetrasNoCuenta() {
        assertTrue(Double.isNaN(esfera(0, 0, 0, 2).intersectar(rayo(5, 0, 0, 1, 0, 0))));
    }

    // ---------- Rayo-plano ----------

    @Test
    @DisplayName("Rayo-plano perpendicular: t correcto (t = 5)")
    void planoPerpendicular() {
        assertEquals(5.0, plano(0, 0, 0, 1, 0, 0).intersectar(rayo(-5, 1, 1, 1, 0, 0)), DELTA);
    }

    @Test
    @DisplayName("Rayo paralelo al plano: sin intersección")
    void planoParalelo() {
        assertTrue(Double.isNaN(plano(0, 0, 0, 1, 0, 0).intersectar(rayo(-5, 0, 0, 0, 1, 0))));
    }

    // ---------- Rayo-cuádrica general ----------

    @Test
    @DisplayName("Rayo-cuádrica general: se resuelve la ecuación de 2.º grado")
    void cuadricaGeneral() {
        // Esfera desplazada y escalada como cuádrica general vía transformación
        Cuadrica general = Cuadrica.esfera(1, 0, 0, 3);
        SuperficieOptica s = new SuperficieOptica();
        s.tipo = SuperficieOptica.Tipo.CUADRICA;
        s.geometria = general;
        // Rayo desde (-5,0,0) hacia +X: impacta en x = -2 → t = 3
        assertEquals(3.0, s.intersectar(rayo(-5, 0, 0, 1, 0, 0)), DELTA);
    }

    // ---------- Verificación punto-en-círculo (tema 3.11) ----------

    @Test
    @DisplayName("Punto-en-círculo: la apertura acepta puntos dentro y recorta los de fuera")
    void puntoEnApertura() {
        SuperficieOptica s = plano(0, 0, 0, 1, 0, 0);
        s.radioApertura = 5.0;
        s.centroApertura = new double[]{0, 0, 0};
        assertTrue(s.puntoEnApertura(new double[]{0, 3, 4}));   // distancia 5 (borde)
        assertTrue(s.puntoEnApertura(new double[]{0, 1, 0}));
        assertTrue(!s.puntoEnApertura(new double[]{0, 4, 4}));  // distancia ≈ 5.66
    }
}
