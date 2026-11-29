package edu.graficacion.optica.core;

/**
 * Cuaternio (w, x, y, z) para orientación 3D sin gimbal lock.
 * Se usa para orientar elementos ópticos y para la órbita de la cámara.
 *
 * <p>Temas: 3.8 (orientación 3D) · HU-1, HU-5 · Sprint 1 · Tarea T1.6</p>
 */
public class Cuaternio {

    public double w = 1.0;
    public double x = 0.0;
    public double y = 0.0;
    public double z = 0.0;

    public Cuaternio() {
    }

    public Cuaternio(double w, double x, double y, double z) {
        this.w = w;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    /** Producto de cuaternios (composición de rotaciones). */
    public Cuaternio multiplicar(Cuaternio otro) {
        // TODO(S1/T1.6)
        throw new UnsupportedOperationException("TODO(S1/T1.6)");
    }

    /** Rota un vector (x, y, z) por este cuaternio. */
    public double[] rotar(double[] v) {
        // TODO(S1/T1.6)
        throw new UnsupportedOperationException("TODO(S1/T1.6)");
    }

    /** Cuaternio normalizado (módulo 1). */
    public Cuaternio normalizado() {
        // TODO(S1/T1.6)
        throw new UnsupportedOperationException("TODO(S1/T1.6)");
    }

    /** Cuaternio que rota el eje +X (eje óptico local) hacia la dirección indicada. */
    public static Cuaternio orientarHacia(double dx, double dy, double dz) {
        // TODO(S1/T1.6)
        throw new UnsupportedOperationException("TODO(S1/T1.6)");
    }

    /** Interpolación esférica (slerp) entre dos orientaciones. */
    public static Cuaternio slerp(Cuaternio a, Cuaternio b, double alfa) {
        // TODO(S3/T3.6)
        throw new UnsupportedOperationException("TODO(S3/T3.6)");
    }
}
