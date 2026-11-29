package edu.graficacion.optica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.graficacion.optica.core.OpticaMatematica;
import edu.graficacion.optica.core.PuntoHomogeneo;
import edu.graficacion.optica.core.RayoOptico;
import edu.graficacion.optica.optics.BancoOptico;
import edu.graficacion.optica.optics.SegmentoTrazado;
import edu.graficacion.optica.ui.PlanoFocal2D;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas del viewport «plano focal» (T3.5): corte de los tramos con el plano
 * de imagen, sección (y, z), auto-encuadre y zoom. Complementa la
 * sincronización de los tres viewports (diagrama 2D · vista 3D · plano focal).
 */
class PlanoFocal2DTest {

    private static SegmentoTrazado tramo(double ox, double oy, double oz,
                                         double dx, double dy, double dz, double longitud) {
        RayoOptico r = new RayoOptico();
        r.origen = PuntoHomogeneo.desdeCartesiano(ox, oy, oz);
        r.direccion = OpticaMatematica.normalizar(new double[]{dx, dy, dz});
        return new SegmentoTrazado(SegmentoTrazado.Tipo.INCIDENTE, r, longitud);
    }

    // ---------- T3.5: corte con el plano de imagen ----------

    @Test
    @DisplayName("Dos rayos que convergen se cortan en el plano de imagen a la misma altura")
    void crucesConvergenEnElPlanoDeImagen() {
        // Rayos desde (0, 0) y (0, 4) que se cruzan exactamente en (50, 2)
        List<SegmentoTrazado> segmentos = List.of(
                tramo(0, 0, 0, 50, 2, 0, Math.hypot(50, 2)),
                tramo(0, 4, 0, 50, -2, 0, Math.hypot(50, 2)));
        PlanoFocal2D plano = new PlanoFocal2D();
        plano.planoX = 50.0;

        List<PlanoFocal2D.Cruce> cruces = plano.generar(segmentos);
        assertEquals(2, cruces.size());
        for (PlanoFocal2D.Cruce c : cruces) {
            assertEquals(2.0, c.y, 1.0e-9, "mancha puntual en el plano de enfoque");
            assertEquals(0.0, c.z, 1.0e-9);
        }

        // Lejos del enfoque los cruces se separan (círculo de confusión)
        plano.planoX = 25.0;
        List<PlanoFocal2D.Cruce> lejos = plano.generar(segmentos);
        assertEquals(2, lejos.size());
        assertTrue(Math.abs(lejos.get(0).y - lejos.get(1).y) > 1.0, "la mancha se ensancha fuera de foco");
    }

    @Test
    @DisplayName("Solo cruzan el plano los tramos que lo alcanzan (t ∈ [0, longitud])")
    void soloCruzanLosTramosQueAlcanzanElPlano() {
        List<SegmentoTrazado> segmentos = List.of(
                tramo(60, 0, 0, 1, 0, 0, 10.0),   // empieza detrás del plano: no lo cruza
                tramo(0, 1, 0, 0, 1, 0, 30.0),    // paralelo al plano: nunca lo cruza
                tramo(0, 0, 0, 1, 0, 0, 100.0));  // sí lo cruza en x = 50
        PlanoFocal2D plano = new PlanoFocal2D();
        plano.planoX = 50.0;

        List<PlanoFocal2D.Cruce> cruces = plano.generar(segmentos);
        assertEquals(1, cruces.size());
        assertEquals(0.0, cruces.get(0).y, 1.0e-9);
    }

    @Test
    @DisplayName("El auto-encuadre mantiene la mancha dentro del viewport y el zoom la amplía")
    void encuadreYZoomDeLaMancha() {
        List<SegmentoTrazado> segmentos = List.of(
                tramo(0, 0, 0, 50, 2, 0, Math.hypot(50, 2)),
                tramo(0, 4, 0, 50, -2, 0, Math.hypot(50, 2)));
        PlanoFocal2D plano = new PlanoFocal2D();
        plano.planoX = 25.0; // plano fuera de foco: cruces en y = 1 e y = 3
        List<PlanoFocal2D.Cruce> cruces = plano.generar(segmentos);

        plano.transformacion.pixelMaxX = 300.0;
        plano.transformacion.pixelMaxY = 300.0;
        plano.ajustarVentana(cruces);
        for (PlanoFocal2D.Cruce c : cruces) {
            double[] p = plano.cruceAPixel(c);
            assertTrue(p[0] >= 0.0 && p[0] <= 300.0, "x del cruce dentro del viewport");
            assertTrue(p[1] >= 0.0 && p[1] <= 300.0, "y del cruce dentro del viewport");
        }

        double anchoAntes = plano.transformacion.anchoMundo();
        plano.zoom(0.5);
        assertEquals(0.5 * anchoAntes, plano.transformacion.anchoMundo(), 1.0e-9);
    }

    @Test
    @DisplayName("El plano focal del microscopio ideal muestra una mancha puntual (sincronizado con las mediciones)")
    void manchaDelMicroscopioIdeal() {
        BancoOptico banco = BancoOptico.presetMicroscopio();
        List<SegmentoTrazado> segmentos = banco.trazar();
        double planoX = edu.graficacion.optica.analysis.MedicionesOpticas.calcular(banco).posicionImagen;

        PlanoFocal2D plano = new PlanoFocal2D();
        plano.planoX = planoX;
        List<PlanoFocal2D.Cruce> cruces = plano.generar(segmentos);

        assertEquals(17, cruces.size(), "cada rayo del hach atraviesa una vez el plano de imagen");
        double centroY = cruces.stream().mapToDouble(c -> c.y).average().orElse(0.0);
        for (PlanoFocal2D.Cruce c : cruces) {
            assertEquals(centroY, c.y, 1.0e-6, "en modo ideal todos los rayos convergen en el punto imagen");
        }
    }
}
