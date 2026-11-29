package edu.graficacion.optica.core;

/**
 * Punto en coordenadas homogéneas (x, y, z, w).
 * <ul>
 *   <li>{@code w = 1} → punto finito: posición cartesiana (x/w, y/w, z/w)</li>
 *   <li>{@code w = 0} → punto en el infinito: dirección de un haz de rayos paralelos</li>
 * </ul>
 *
 * <p>Temas: 3.5 (coordenadas homogéneas) · HU-1 · Sprint 1 · Tarea T1.2</p>
 */
public class PuntoHomogeneo {

    public double x = 0.0;
    public double y = 0.0;
    public double z = 0.0;
    public double w = 1.0;

    public PuntoHomogeneo() {
    }

    public PuntoHomogeneo(double x, double y, double z, double w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
    }

    /** true si w == 0 (punto en el infinito: haz paralelo). */
    public boolean esPuntoEnElInfinito() {
        return w == 0.0;
    }

    /** Convierte a posición cartesiana (divide entre w). Falla si w == 0. */
    public double[] aCartesiano() {
        if (w == 0.0) {
            throw new IllegalStateException(
                    "Un punto en el infinito (w = 0) no tiene posición cartesiana; representa una dirección");
        }
        return new double[]{x / w, y / w, z / w};
    }

    /** Construye un punto homogéneo desde una posición cartesiana (w = 1). */
    public static PuntoHomogeneo desdeCartesiano(double px, double py, double pz) {
        return new PuntoHomogeneo(px, py, pz, 1.0);
    }

    /** Construye un punto homogéneo desde una posición cartesiana dada como vector. */
    public static PuntoHomogeneo desdeCartesiano(double[] p) {
        return desdeCartesiano(p[0], p[1], p[2]);
    }
}
