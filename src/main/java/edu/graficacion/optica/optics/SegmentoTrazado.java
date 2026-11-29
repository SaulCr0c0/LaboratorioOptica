package edu.graficacion.optica.optics;

import edu.graficacion.optica.core.RayoOptico;

/**
 * Tramo de un rayo producido por el motor de trazado, clasificado por el tipo
 * de encuentro óptico que lo originó (permite colorear el diagrama de rayos:
 * incidentes, refractados y reflejados — criterio de aceptación de T1.5).
 *
 * <p>HU-1 · Sprint 1 · Tareas T1.4, T1.5</p>
 */
public class SegmentoTrazado {

    /** Tipo de encuentro óptico que originó el tramo. */
    public enum Tipo {
        INCIDENTE, ///< desde la fuente (o tras atravesar un diafragma)
        REFRACTADO, ///< tras una refracción (ley de Snell)
        REFLEJADO  ///< tras una reflexión especular o reflexión interna total
    }

    public Tipo tipo;

    /** Rayo que describe el tramo: parte de {@code rayo.origen} y se extiende {@code longitud} mm. */
    public RayoOptico rayo;

    /** Extensión del tramo en mm (hacia el punto final o hasta el impacto siguiente). */
    public double longitud;

    public SegmentoTrazado(Tipo tipo, RayoOptico rayo, double longitud) {
        this.tipo = tipo;
        this.rayo = rayo;
        this.longitud = longitud;
    }

    /** Punto final del tramo: origen + longitud · dirección. */
    public double[] fin() {
        double[] o = rayo.origen.aCartesiano();
        return new double[]{
                o[0] + longitud * rayo.direccion[0],
                o[1] + longitud * rayo.direccion[1],
                o[2] + longitud * rayo.direccion[2]
        };
    }
}
