package edu.graficacion.optica.ui;

import edu.graficacion.optica.optics.SegmentoTrazado;
import java.util.List;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Dibuja los segmentos trazados sobre un Canvas 2D con color por tipo de rayo:
 * <b>incidentes</b> = rojo, <b>refractados</b> = verde, <b>reflejados</b> = azul.
 * Incluye el eje óptico de referencia.
 *
 * <p>Temas: 3.10 (escalado mundo→píxeles) · HU-1, HU-3 · Sprint 1 · Tarea T1.5</p>
 */
public final class VisualizadorSegmentos {

    private VisualizadorSegmentos() {
    }

    /** Color estándar por tipo de tramo (criterio de aceptación de T1.5). */
    public static Color colorPara(SegmentoTrazado.Tipo tipo) {
        switch (tipo) {
            case INCIDENTE:
                return Color.RED;
            case REFRACTADO:
                return Color.GREEN;
            case REFLEJADO:
                return Color.BLUE;
            default:
                return Color.GRAY;
        }
    }

    /**
     * Dibuja la escena sobre el canvas. Escalado fijo de la escena de prueba:
     * mundo x ∈ [−70, 80] mm, y ∈ [−30, 30] mm → píxeles del canvas.
     */
    public static void dibujar(GraphicsContext gc, List<SegmentoTrazado> segmentos,
                               double ancho, double alto) {
        final double mundoMinX = -70.0, mundoMaxX = 80.0;
        final double mundoMinY = -30.0, mundoMaxY = 30.0;

        // Fondo y ejes
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, ancho, alto);
        gc.setStroke(Color.LIGHTGRAY);
        gc.setLineWidth(1.0);
        double[] ejeOptico = mundoAPixel(0, 0, mundoMinX, mundoMaxX, mundoMinY, mundoMaxY, ancho, alto);
        gc.strokeLine(0, ejeOptico[1], ancho, ejeOptico[1]); // eje óptico (y = 0)

        // Segmentos de rayos con color por tipo
        for (SegmentoTrazado s : segmentos) {
            double[] o = s.rayo.origen.aCartesiano();
            double[] f = s.fin();
            double[] p0 = mundoAPixel(o[0], o[1], mundoMinX, mundoMaxX, mundoMinY, mundoMaxY, ancho, alto);
            double[] p1 = mundoAPixel(f[0], f[1], mundoMinX, mundoMaxX, mundoMinY, mundoMaxY, ancho, alto);
            gc.setStroke(colorPara(s.tipo));
            gc.setLineWidth(1.4);
            gc.strokeLine(p0[0], p0[1], p1[0], p1[1]);
        }
    }

    private static double[] mundoAPixel(double mx, double my, double minX, double maxX,
                                        double minY, double maxY, double ancho, double alto) {
        double px = (mx - minX) / (maxX - minX) * ancho;
        double py = alto - (my - minY) / (maxY - minY) * alto; // eje Y del mundo hacia arriba
        return new double[]{px, py};
    }
}
