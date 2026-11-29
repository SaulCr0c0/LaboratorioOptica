package edu.graficacion.optica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.graficacion.optica.optics.ElementoOptico;
import edu.graficacion.optica.optics.MatrizABCD;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de las matrices ABCD y de las mediciones derivadas (T3.2):
 * bloques fundamentales, composición en el orden del recorrido, ecuación de
 * las lentes delgadas, lente gruesa (lensmaker), aumento lateral y focal
 * efectiva.
 */
class MatrizABCDTest {

    private static final double DELTA = 1.0e-9;

    // ---------- Bloques fundamentales ----------

    @Test
    @DisplayName("La identidad conserva (y, θ) y es neutra en la composición")
    void identidad() {
        MatrizABCD i = MatrizABCD.identidad();
        double[] r = i.aplicar(3.0, 0.5);
        assertEquals(3.0, r[0], DELTA);
        assertEquals(0.5, r[1], DELTA);

        MatrizABCD l = MatrizABCD.lenteDelgada(100.0);
        MatrizABCD c = i.componer(l);
        assertEquals(l.a, c.a, DELTA);
        assertEquals(l.b, c.b, DELTA);
        assertEquals(l.c, c.c, DELTA);
        assertEquals(l.d, c.d, DELTA);
    }

    @Test
    @DisplayName("La traslación desplaza la altura: y' = y + d·θ (tema 3.2)")
    void traslacion() {
        double[] r = MatrizABCD.traslacion(50.0).aplicar(2.0, 0.1);
        assertEquals(7.0, r[0], DELTA);
        assertEquals(0.1, r[1], DELTA);
    }

    @Test
    @DisplayName("La lente delgada cumple 1/f = 1/s + 1/s' y m = −s'/s")
    void lenteDelgadaCumpleEcuacionDeLasDelgadas() {
        MatrizABCD lente = MatrizABCD.lenteDelgada(100.0);
        double s = 150.0;
        double imagen = lente.distanciaImagen(s);
        assertEquals(300.0, imagen, DELTA);
        assertEquals(1.0 / 100.0, 1.0 / s + 1.0 / imagen, DELTA);
        assertEquals(-imagen / s, lente.aumentoLateral(s), DELTA);
        assertTrue(lente.esImagenReal(s));
    }

    @Test
    @DisplayName("Con el objeto dentro del foco la imagen es virtual (s' < 0)")
    void imagenVirtualDentroDelFoco() {
        MatrizABCD lente = MatrizABCD.lenteDelgada(100.0);
        double imagen = lente.distanciaImagen(50.0);
        assertEquals(-100.0, imagen, DELTA);
        assertFalse(lente.esImagenReal(50.0));
    }

    @Test
    @DisplayName("El espejo esférico cóncavo tiene f = R/2")
    void espejoEsferico() {
        assertEquals(50.0, MatrizABCD.espejoEsferico(100.0).distanciaFocalEfectiva(), DELTA);
    }

    // ---------- Composición ----------

    @Test
    @DisplayName("componer respeta el orden del recorrido: M_total = M2 · M1 (primero M1)")
    void composicionRespetaElOrdenDelRecorrido() {
        MatrizABCD total = MatrizABCD.lenteDelgada(100.0)   // M1 (primero)
                .componer(MatrizABCD.traslacion(50.0))
                .componer(MatrizABCD.lenteDelgada(200.0));  // M2 (al final)
        // M2 · T · M1 = [1 0; −0.005 1]·[1 50; 0 1]·[1 0; −0.01 1]
        assertEquals(0.5, total.a, DELTA);
        assertEquals(50.0, total.b, DELTA);
        assertEquals(-0.0125, total.c, DELTA);
        assertEquals(0.75, total.d, DELTA);
    }

    @Test
    @DisplayName("La lente gruesa (2 superficies + grosor) cumple la fórmula del fabricante")
    void lenteGruesaCumpleLensmaker() {
        double r1 = 20.0, r2 = -20.0, indice = 1.5, grosor = 6.0;
        MatrizABCD lente = MatrizABCD.superficieRefractante(r1, 1.0, indice)
                .componer(MatrizABCD.traslacion(grosor))
                .componer(MatrizABCD.superficieRefractante(r2, indice, 1.0));
        double esperado = (indice - 1.0) * (1.0 / r1 - 1.0 / r2
                + (indice - 1.0) * grosor / (indice * r1 * r2));
        assertEquals(esperado, 1.0 / lente.distanciaFocalEfectiva(), DELTA);
    }

    @Test
    @DisplayName("Dos lentes en contacto: 1/f = 1/f1 + 1/f2")
    void focalEfectivaDeDosLentesEnContacto() {
        MatrizABCD total = MatrizABCD.lenteDelgada(100.0).componer(MatrizABCD.lenteDelgada(200.0));
        assertEquals(1.0 / 100.0 + 1.0 / 200.0, 1.0 / total.distanciaFocalEfectiva(), DELTA);
    }

    @Test
    @DisplayName("El aumento total es el producto de los aumentos de cada etapa")
    void aumentoTotalEsProductoDeEtapas() {
        // L1 (f = 50) en x = 0, L2 (f = 100) en x = 120, objeto en x = −100
        ElementoOptico l1 = ElementoOptico.crearLenteDelgada(0.0, 50.0, 20.0);
        ElementoOptico l2 = ElementoOptico.crearLenteDelgada(120.0, 100.0, 20.0);
        MatrizABCD sistema = MatrizABCD.delSistema(List.of(l2, l1)); // desordenado a propósito

        double m1 = MatrizABCD.lenteDelgada(50.0).aumentoLateral(100.0);  // s = 100 → s' = 100, m = −1
        double m2 = MatrizABCD.lenteDelgada(100.0).aumentoLateral(20.0);  // s = 20  → s' = −25, m = 1.25
        assertEquals(-1.0, m1, DELTA);
        assertEquals(1.25, m2, DELTA);

        double s = 100.0; // objeto en x = −100, primera lente en x = 0
        assertEquals(-25.0, sistema.distanciaImagen(s), DELTA); // imagen en x = 95 (25 mm delante de L2)
        assertEquals(m1 * m2, sistema.aumentoLateral(s), DELTA);
    }
}
