package edu.graficacion.optica;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.graficacion.optica.core.Cuadrica;
import edu.graficacion.optica.core.Cuaternio;
import edu.graficacion.optica.core.Matriz4x4;
import edu.graficacion.optica.core.PuntoHomogeneo;
import edu.graficacion.optica.core.RayoOptico;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas del núcleo matemático (T1.2 y T1.6): coordenadas homogéneas,
 * rayos, cuádricas, cuaternios y transformaciones 4×4.
 */
class NucleoMatematicoTest {

    private static final double DELTA = 1.0e-9;

    // ---------- T1.2: coordenadas homogéneas (tema 3.5) ----------

    @Test
    @DisplayName("w = 0 identifica puntos en el infinito (haces paralelos)")
    void puntoEnElInfinito() {
        assertTrue(new PuntoHomogeneo(1, 0, 0, 0).esPuntoEnElInfinito());
        assertFalse(PuntoHomogeneo.desdeCartesiano(3, 4, 5).esPuntoEnElInfinito());
        assertEquals(1.0, PuntoHomogeneo.desdeCartesiano(3, 4, 5).w);
    }

    @Test
    @DisplayName("Conversión homogéneo → cartesiano divide entre w")
    void conversionCartesiana() {
        double[] c = new PuntoHomogeneo(6, 8, 10, 2).aCartesiano();
        assertArrayEquals(new double[]{3, 4, 5}, c, DELTA);
    }

    @Test
    @DisplayName("Un punto en el infinito no tiene posición cartesiana")
    void infinitoSinCartesiana() {
        assertThrows(IllegalStateException.class, () -> new PuntoHomogeneo(1, 0, 0, 0).aCartesiano());
    }

    // ---------- T1.2: rayos (tema 3.3) ----------

    @Test
    @DisplayName("P(t) = origen + t·dirección")
    void puntoEnDelRayo() {
        RayoOptico r = new RayoOptico();
        r.origen = PuntoHomogeneo.desdeCartesiano(1, 2, 3);
        r.direccion = new double[]{1, 0, 0};
        assertArrayEquals(new double[]{6, 2, 3}, r.puntoEn(5), DELTA);
    }

    // ---------- T1.2: cuádricas (temas 3.5 y 3.11) ----------

    @Test
    @DisplayName("La cuádrica de una esfera se anula exactamente sobre su superficie")
    void cuadricaDeEsfera() {
        Cuadrica esfera = Cuadrica.esfera(0, 0, 0, 2);
        assertEquals(0.0, esfera.evaluar(new PuntoHomogeneo(2, 0, 0, 1)), DELTA);
        assertEquals(0.0, esfera.evaluar(new PuntoHomogeneo(0, -2, 0, 1)), DELTA);
        assertEquals(-4.0, esfera.evaluar(new PuntoHomogeneo(0, 0, 0, 1)), DELTA); // interior
    }

    @Test
    @DisplayName("La cuádrica de un plano se anula sobre el plano")
    void cuadricaDePlano() {
        Cuadrica plano = Cuadrica.plano(1, 0, 0, 1, 0, 0);
        assertEquals(0.0, plano.evaluar(new PuntoHomogeneo(1, 5, 7, 1)), DELTA);
        assertEquals(4.0, plano.evaluar(new PuntoHomogeneo(3, 0, 0, 1)), DELTA); // (3−1)²
    }

    @Test
    @DisplayName("Coeficientes de la intersección rayo-esfera: a t² + b t + c = 0")
    void coeficientesDeInterseccion() {
        Cuadrica esfera = Cuadrica.esfera(0, 0, 0, 2);
        double[] abc = esfera.coeficientesInterseccion(new double[]{-5, 0, 0}, new double[]{1, 0, 0});
        assertEquals(1.0, abc[0], DELTA);   // a
        assertEquals(-10.0, abc[1], DELTA); // b
        assertEquals(21.0, abc[2], DELTA);  // c → raíces 3 y 7
    }

    @Test
    @DisplayName("La normal de la esfera apunta hacia fuera")
    void normalDeLaEsfera() {
        Cuadrica esfera = Cuadrica.esfera(0, 0, 0, 2);
        assertArrayEquals(new double[]{1, 0, 0}, esfera.normalEn(new double[]{2, 0, 0}), DELTA);
    }

    // ---------- T1.6: cuaternios (tema 3.8: sin gimbal lock) ----------

    @Test
    @DisplayName("Orientar hacia una dirección rota el eje +X hacia ella")
    void orientarHacia() {
        Cuaternio q = Cuaternio.orientarHacia(0, 0, 1);
        assertArrayEquals(new double[]{0, 0, 1}, q.rotar(new double[]{1, 0, 0}), 1.0e-9);
        assertArrayEquals(new double[]{0, 1, 0},
                Cuaternio.orientarHacia(0, 1, 0).rotar(new double[]{1, 0, 0}), 1.0e-9);
    }

    @Test
    @DisplayName("La composición de cuaternios equivale a aplicar las rotaciones en orden")
    void composicionDeCuaternios() {
        Cuaternio a = Cuaternio.orientarHacia(0, 0, 1);
        Cuaternio b = Cuaternio.orientarHacia(0, 1, 0);
        double[] v = {1, 2, 3};
        assertArrayEquals(a.rotar(b.rotar(v)), a.multiplicar(b).rotar(v), 1.0e-9);
    }

    @Test
    @DisplayName("slerp interpola entre orientaciones (alfa = 0 → a, alfa = 1 → b)")
    void slerpEntreOrientaciones() {
        Cuaternio a = Cuaternio.orientarHacia(1, 0, 0);
        Cuaternio b = Cuaternio.orientarHacia(0, 1, 0);
        assertArrayEquals(new double[]{1, 0, 0},
                Cuaternio.slerp(a, b, 0.0).rotar(new double[]{1, 0, 0}), 1.0e-6);
        assertArrayEquals(new double[]{0, 1, 0},
                Cuaternio.slerp(a, b, 1.0).rotar(new double[]{1, 0, 0}), 1.0e-6);
    }

    // ---------- T1.6: transformaciones 4×4 (temas 3.4 y 3.6) ----------

    @Test
    @DisplayName("La traslación desplaza puntos homogéneos")
    void traslacionDePuntos() {
        PuntoHomogeneo p = Matriz4x4.traslacion(1, 2, 3).aplicar(PuntoHomogeneo.desdeCartesiano(0, 0, 0));
        assertArrayEquals(new double[]{1, 2, 3}, p.aCartesiano(), DELTA);
    }

    @Test
    @DisplayName("componer aplica primero esta transformación y luego la otra")
    void composicionDeTransformaciones() {
        Matriz4x4 compuesta = Matriz4x4.traslacion(1, 0, 0).componer(Matriz4x4.traslacion(0, 5, 0));
        assertArrayEquals(new double[]{1, 5, 0},
                compuesta.aplicar(PuntoHomogeneo.desdeCartesiano(0, 0, 0)).aCartesiano(), DELTA);
    }

    @Test
    @DisplayName("La inversa deshace la transformación")
    void inversaDeTransformacion() {
        Matriz4x4 t = Matriz4x4.traslacion(1, 2, 3);
        assertArrayEquals(new double[]{1, 2, 3},
                t.inversa().aplicar(t.aplicar(PuntoHomogeneo.desdeCartesiano(1, 2, 3))).aCartesiano(), DELTA);
    }

    @Test
    @DisplayName("Transformar una cuádrica traslada la superficie (Q' = M⁻ᵀ·Q·M⁻¹)")
    void cuadricaTransformada() {
        Cuadrica esfera = Cuadrica.esfera(0, 0, 0, 2).transformar(Matriz4x4.traslacion(5, 0, 0));
        assertEquals(0.0, esfera.evaluar(new PuntoHomogeneo(7, 0, 0, 1)), DELTA);  // sobre la nueva superficie
        assertEquals(5.0, esfera.evaluar(new PuntoHomogeneo(2, 0, 0, 1)), DELTA);  // (2−5)² − 4
    }
}
