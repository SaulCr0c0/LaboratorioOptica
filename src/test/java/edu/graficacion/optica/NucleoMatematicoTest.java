package edu.graficacion.optica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.graficacion.optica.core.PuntoHomogeneo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas del núcleo matemático (se amplían durante el Sprint 1 con las
 * verificaciones de intersecciones, Snell y ángulo crítico).
 * Ejecutar con: {@code mvn test}
 */
class NucleoMatematicoTest {

    @Test
    @DisplayName("Coordenadas homogéneas: w=0 identifica puntos en el infinito (tema 3.5)")
    void puntoEnElInfinito() {
        PuntoHomogeneo infinito = new PuntoHomogeneo(1.0, 0.0, 0.0, 0.0);
        PuntoHomogeneo finito = PuntoHomogeneo.desdeCartesiano(3.0, 4.0, 5.0);

        assertTrue(infinito.esPuntoEnElInfinito());
        assertFalse(finito.esPuntoEnElInfinito());
        assertEquals(1.0, finito.w);
    }
}
