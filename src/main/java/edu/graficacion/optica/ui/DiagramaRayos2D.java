package edu.graficacion.optica.ui;

import edu.graficacion.optica.core.RayoOptico;
import edu.graficacion.optica.core.WindowViewport;
import edu.graficacion.optica.optics.ElementoOptico;
import edu.graficacion.optica.optics.SegmentoTrazado;
import java.util.ArrayList;
import java.util.List;

/**
 * Lógica de dibujo del diagrama de rayos 2D (eje óptico + elementos + rayos
 * marginales y principales), separada del componente visual JavaFX para poder
 * probarla. Usa la transformación window-viewport para escalar el banco óptico
 * (mm) a los píxeles del Canvas (tema 3.10).
 *
 * <p>HU-3 · Sprint 2 · Tareas T2.4, T2.6</p>
 */
public class DiagramaRayos2D {

    /** Tipo de trazo dibujado en el diagrama (define estilo y color). */
    public enum TipoTrazo {
        EJE,            ///< eje óptico del banco
        ELEMENTO,       ///< marca de posición de un elemento óptico
        RAYO_ORDINARIO, ///< rayo cualquiera del haz
        RAYO_MARGINAL,  ///< rayo que raspa el borde de la apertura
        RAYO_PRINCIPAL  ///< rayo por el centro de la apertura (define el aumento)
    }

    /** Trazo listo para dibujar: segmento en coordenadas de píxeles. */
    public static class Trazo {
        public final double x1, y1, x2, y2;
        public final TipoTrazo tipo;

        public Trazo(double x1, double y1, double x2, double y2, TipoTrazo tipo) {
            this.x1 = x1;
            this.y1 = y1;
            this.x2 = x2;
            this.y2 = y2;
            this.tipo = tipo;
        }
    }

    /** Transformación window-viewport activa (mundo mm → píxeles). */
    public WindowViewport transformacion = new WindowViewport();

    /** Longitud (mm) de la marca de cada elemento sobre el eje. */
    public double alturaMarcaElemento = 12.0;

    /**
     * Genera todos los trazos del diagrama: eje óptico, marcas de elementos y
     * rayos clasificados (marginales y principales diferenciados — criterio T2.4).
     */
    public List<Trazo> generar(List<SegmentoTrazado> segmentos, List<ElementoOptico> elementos) {
        List<Trazo> trazos = new ArrayList<>();

        // Eje óptico (y = 0) recorriendo todo el ancho visible
        double[] e0 = transformacion.mundoAPixel(transformacion.mundoMinX, 0.0);
        double[] e1 = transformacion.mundoAPixel(transformacion.mundoMaxX, 0.0);
        trazos.add(new Trazo(e0[0], e0[1], e1[0], e1[1], TipoTrazo.EJE));

        // Marcas de posición de los elementos (criterio T2.4)
        for (ElementoOptico e : elementos) {
            double x = e.posicion[0];
            double[] m0 = transformacion.mundoAPixel(x, -alturaMarcaElemento);
            double[] m1 = transformacion.mundoAPixel(x, alturaMarcaElemento);
            trazos.add(new Trazo(m0[0], m0[1], m1[0], m1[1], TipoTrazo.ELEMENTO));
        }

        // Rayos clasificados por tipo (marginales/principales/ordinarios)
        for (SegmentoTrazado s : segmentos) {
            double[] o = s.rayo.origen.aCartesiano();
            double[] f = s.fin();
            double[] p0 = transformacion.mundoAPixel(o[0], o[1]);
            double[] p1 = transformacion.mundoAPixel(f[0], f[1]);
            trazos.add(new Trazo(p0[0], p0[1], p1[0], p1[1], tipoTrazoPara(s.rayo)));
        }
        return trazos;
    }

    /** Clasificación visual del rayo (criterio T2.4: marginales y principales). */
    public static TipoTrazo tipoTrazoPara(RayoOptico rayo) {
        switch (rayo.clase) {
            case MARGINAL:
                return TipoTrazo.RAYO_MARGINAL;
            case PRINCIPAL:
                return TipoTrazo.RAYO_PRINCIPAL;
            default:
                return TipoTrazo.RAYO_ORDINARIO;
        }
    }

    /**
     * Ajusta la ventana del mundo para encuadrar todo el contenido (segmentos y
     * elementos) con un margen. Se usa al cargar presets o al cambiar la
     * estructura del banco, nunca durante el zoom o el arrastre.
     */
    public void ajustarVentana(List<SegmentoTrazado> segmentos, List<ElementoOptico> elementos) {
        double minX = Double.POSITIVE_INFINITY, maxX = Double.NEGATIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
        for (SegmentoTrazado s : segmentos) {
            double[] o = s.rayo.origen.aCartesiano();
            double[] f = s.fin();
            minX = Math.min(minX, Math.min(o[0], f[0]));
            maxX = Math.max(maxX, Math.max(o[0], f[0]));
            minY = Math.min(minY, Math.min(o[1], f[1]));
            maxY = Math.max(maxY, Math.max(o[1], f[1]));
        }
        for (ElementoOptico e : elementos) {
            minX = Math.min(minX, e.posicion[0] - alturaMarcaElemento);
            maxX = Math.max(maxX, e.posicion[0] + alturaMarcaElemento);
            minY = Math.min(minY, e.posicion[1] - alturaMarcaElemento);
            maxY = Math.max(maxY, e.posicion[1] + alturaMarcaElemento);
        }
        if (!Double.isFinite(minX)) {
            return; // contenido vacío: se conserva la ventana actual
        }
        double margenX = Math.max(10.0, (maxX - minX) * 0.05);
        double margenY = Math.max(10.0, (maxY - minY) * 0.25);
        transformacion.mundoMinX = minX - margenX;
        transformacion.mundoMaxX = maxX + margenX;
        transformacion.mundoMinY = minY - margenY;
        transformacion.mundoMaxY = maxY + margenY;
    }
}
