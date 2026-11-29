package edu.graficacion.optica.ui;

import edu.graficacion.optica.core.RayoOptico;
import edu.graficacion.optica.core.WindowViewport;
import java.util.List;

/**
 * Lógica de dibujo del diagrama de rayos 2D (eje óptico + rayos marginales y
 * principales), separada del componente visual JavaFX para poder probarla.
 * La transformación window-viewport escala el banco óptico (mm) a los píxeles
 * del Canvas y permite zoom sincronizado con la vista 3D.
 *
 * <p>Temas: 3.10 (window-viewport), 3.7 · HU-3 · Sprint 2 · Tarea T2.4</p>
 */
public class DiagramaRayos2D {

    /** Transformación window-viewport activa (mundo mm → píxeles). */
    public WindowViewport transformacion = new WindowViewport();

    /** Grosor del eje óptico en píxeles. */
    public double grosorEje = 2.0;

    /**
     * Segmentos del eje óptico y marcas de posición de los elementos.
     * Cada segmento es {x1, y1, x2, y2} en píxeles.
     */
    public List<double[]> dibujarEjeOptico() {
        // TODO(S2/T2.4)
        throw new UnsupportedOperationException("TODO(S2/T2.4)");
    }

    /** Convierte los segmentos de rayos trazados (3D, mm) a líneas 2D del diagrama. */
    public List<double[]> proyectarRayos(List<RayoOptico> segmentos) {
        // TODO(S2/T2.4)
        throw new UnsupportedOperationException("TODO(S2/T2.4)");
    }

    /** Rayos de referencia: marginales (borde de apertura) y principales (definen el aumento). */
    public List<double[]> dibujarRayosPrincipalesYMarginales(List<RayoOptico> rayos) {
        // TODO(S2/T2.4)
        throw new UnsupportedOperationException("TODO(S2/T2.4)");
    }
}
