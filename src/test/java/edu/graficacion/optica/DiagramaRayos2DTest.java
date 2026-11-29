package edu.graficacion.optica;

import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.graficacion.optica.optics.BancoOptico;
import edu.graficacion.optica.optics.SegmentoTrazado;
import edu.graficacion.optica.ui.DiagramaRayos2D;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas del diagrama de rayos 2D (T2.4): window-viewport aplicado, marcas de
 * elementos y distinción de rayos marginales y principales.
 */
class DiagramaRayos2DTest {

    @Test
    @DisplayName("El diagrama genera eje, marcas de elementos y rayos marginales y principales")
    void trazosDelDiagrama() {
        BancoOptico banco = BancoOptico.presetLenteDelgada();
        List<SegmentoTrazado> segmentos = banco.trazar();
        DiagramaRayos2D diagrama = new DiagramaRayos2D();

        List<DiagramaRayos2D.Trazo> trazos = diagrama.generar(segmentos, banco.elementos);
        Set<DiagramaRayos2D.TipoTrazo> tipos = EnumSet.noneOf(DiagramaRayos2D.TipoTrazo.class);
        for (DiagramaRayos2D.Trazo t : trazos) {
            tipos.add(t.tipo);
        }
        assertTrue(tipos.contains(DiagramaRayos2D.TipoTrazo.EJE), "hay eje óptico");
        assertTrue(tipos.contains(DiagramaRayos2D.TipoTrazo.ELEMENTO), "hay marcas de elementos");
        assertTrue(tipos.contains(DiagramaRayos2D.TipoTrazo.RAYO_MARGINAL), "hay rayos marginales");
        assertTrue(tipos.contains(DiagramaRayos2D.TipoTrazo.RAYO_PRINCIPAL), "hay rayos principales");
    }

    @Test
    @DisplayName("Los trazos se producen en coordenadas de píxeles (dentro del viewport)")
    void trazosEnPixeles() {
        BancoOptico banco = BancoOptico.presetLenteDelgada();
        DiagramaRayos2D diagrama = new DiagramaRayos2D();
        diagrama.transformacion.pixelMaxX = 900;
        diagrama.transformacion.pixelMaxY = 560;
        List<SegmentoTrazado> segmentos = banco.trazar();
        diagrama.ajustarVentana(segmentos, banco.elementos); // auto-ajuste del encuadre
        for (DiagramaRayos2D.Trazo t : diagrama.generar(segmentos, banco.elementos)) {
            assertTrue(t.x1 >= -1 && t.x1 <= 901, "x1 en el viewport");
            assertTrue(t.x2 >= -1 && t.x2 <= 901, "x2 en el viewport");
            assertTrue(t.y1 >= -1 && t.y1 <= 561, "y1 en el viewport");
        }
    }
}
