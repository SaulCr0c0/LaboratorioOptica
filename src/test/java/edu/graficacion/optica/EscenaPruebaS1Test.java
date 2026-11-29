package edu.graficacion.optica;

import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.graficacion.optica.optics.SegmentoTrazado;
import edu.graficacion.optica.ui.EscenaPruebaS1;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Prueba de la escena de prueba del Sprint 1 (T1.5): un haz paralelo sobre
 * una esfera de vidrio, un plano de vidrio inclinado y un espejo debe producir
 * haces incidentes, refractados y reflejados visibles.
 */
class EscenaPruebaS1Test {

    @Test
    @DisplayName("La escena de prueba genera los tres tipos de tramo (incidente, refractado y reflejado)")
    void escenaConLosTresTiposDeHaces() {
        List<SegmentoTrazado> segmentos = EscenaPruebaS1.trazar();
        assertTrue(segmentos.size() > 10, "el haz de 11 rayos debe producir varios tramos");

        Set<SegmentoTrazado.Tipo> tipos = EnumSet.noneOf(SegmentoTrazado.Tipo.class);
        for (SegmentoTrazado s : segmentos) {
            tipos.add(s.tipo);
            assertTrue(s.longitud > 0.0, "todo tramo tiene longitud positiva");
        }
        assertTrue(tipos.contains(SegmentoTrazado.Tipo.INCIDENTE), "hay tramos incidentes (rojo)");
        assertTrue(tipos.contains(SegmentoTrazado.Tipo.REFRACTADO), "hay tramos refractados (verde)");
        assertTrue(tipos.contains(SegmentoTrazado.Tipo.REFLEJADO), "hay tramos reflejados (azul)");
    }

    @Test
    @DisplayName("La fuente del haz paralelo emite 11 rayos")
    void fuenteDelHaz() {
        assertTrue(EscenaPruebaS1.construirFuente().numRayos == 11);
        assertTrue(EscenaPruebaS1.construirSistema().size() == 3);
    }
}
