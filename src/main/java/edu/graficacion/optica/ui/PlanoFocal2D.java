package edu.graficacion.optica.ui;

import edu.graficacion.optica.core.RayoOptico;
import edu.graficacion.optica.core.WindowViewport;
import edu.graficacion.optica.optics.SegmentoTrazado;
import java.util.ArrayList;
import java.util.List;

/**
 * Lógica de dibujo del viewport «plano focal» (sección y–z sobre el plano de
 * imagen): corta cada tramo de rayo con el plano x = {@link #planoX} y dibuja
 * los cruces como la mancha (spot) que se forma en el sensor. Complementa al
 * diagrama 2D y a la vista 3D en el multi-viewport sincronizado (T3.5).
 *
 * <p>Lógica pura sin JavaFX (testeable con JUnit); la transformación
 * window-viewport escala la sección (mm) a píxeles, con y como eje horizontal
 * y z como eje vertical del viewport.</p>
 *
 * <p>Temas: 3.10 (window-viewport) · HU-5 · Sprint 3 · Tarea T3.5</p>
 */
public class PlanoFocal2D {

    /** Cruce de un rayo con el plano focal: posición en la sección (y, z) y clase del rayo. */
    public static class Cruce {
        public final double y, z;
        public final RayoOptico.Clase clase;

        public Cruce(double y, double z, RayoOptico.Clase clase) {
            this.y = y;
            this.z = z;
            this.clase = clase;
        }
    }

    /** Posición del plano de corte sobre el eje +X del banco (mm). */
    public double planoX = 0.0;

    /** Transformación window-viewport de la sección (y, z) → píxeles. */
    public WindowViewport transformacion = new WindowViewport();

    /**
     * Genera los cruces de todos los tramos con el plano focal (solo los tramos
     * que realmente atraviesan el plano: t ∈ [0, longitud]).
     */
    public List<Cruce> generar(List<SegmentoTrazado> segmentos) {
        List<Cruce> cruces = new ArrayList<>();
        for (SegmentoTrazado s : segmentos) {
            double[] o = s.rayo.origen.aCartesiano();
            double[] d = s.rayo.direccion;
            if (Math.abs(d[0]) < 1.0e-12) {
                continue; // tramo paralelo al plano: nunca lo cruza
            }
            double t = (planoX - o[0]) / d[0];
            if (t < 0.0 || t > s.longitud) {
                continue;
            }
            double y = o[1] + t * d[1];
            double z = o[2] + t * d[2];
            if (!Double.isFinite(y) || !Double.isFinite(z)) {
                continue;
            }
            cruces.add(new Cruce(y, z, s.rayo.clase));
        }
        return cruces;
    }

    /** Píxel del viewport para un cruce de la sección (y, z). */
    public double[] cruceAPixel(Cruce c) {
        return transformacion.mundoAPixel(c.y, c.z);
    }

    /**
     * Ajusta la ventana para encuadrar la mancha de cruces con margen mínimo,
     * manteniendo la proporción real de la sección (tema 3.10).
     */
    public void ajustarVentana(List<Cruce> cruces) {
        double minY = Double.POSITIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
        double minZ = Double.POSITIVE_INFINITY, maxZ = Double.NEGATIVE_INFINITY;
        for (Cruce c : cruces) {
            minY = Math.min(minY, c.y);
            maxY = Math.max(maxY, c.y);
            minZ = Math.min(minZ, c.z);
            maxZ = Math.max(maxZ, c.z);
        }
        if (!Double.isFinite(minY)) {
            return; // sin cruces: se conserva la ventana actual
        }
        double margen = Math.max(0.5, Math.max(maxY - minY, maxZ - minZ) * 0.25);
        transformacion.mundoMinX = minY - margen;
        transformacion.mundoMaxX = maxY + margen;
        transformacion.mundoMinY = minZ - margen;
        transformacion.mundoMaxY = maxZ + margen;
    }

    /** Zoom centrado en la mancha actual (sincronización entre viewports, tema 3.10). */
    public void zoom(double factor) {
        double cx = (transformacion.mundoMinX + transformacion.mundoMaxX) / 2.0;
        double cy = (transformacion.mundoMinY + transformacion.mundoMaxY) / 2.0;
        transformacion.zoom(factor, cx, cy);
    }
}
