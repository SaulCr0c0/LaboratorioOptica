package edu.graficacion.optica.core;

/**
 * Operaciones matemáticas del trazado de rayos:
 * reflexión especular, ley de Snell vectorial, ángulo crítico y
 * estabilidad numérica para incidencias casi tangenciales.
 *
 * <p>Temas: 3.3 (vectores), 3.11 (verificaciones) · HU-1 · Sprint 1 · Tarea T1.4</p>
 */
public final class OpticaMatematica {

    /** Umbral angular ε por debajo del cual la refracción tangencial se trata como RIT. */
    public static final double EPSILON_TANGENCIAL = 1.0e-6;

    private OpticaMatematica() {
    }

    /** Reflexión especular: R = I − 2·(I·N)·N, con I incidente unitario y N normal unitaria. */
    public static double[] reflejar(double[] incidente, double[] normal) {
        // TODO(S1/T1.4)
        throw new UnsupportedOperationException("TODO(S1/T1.4)");
    }

    /**
     * Ley de Snell vectorial con η = n1/n2:
     * T = η·(I − N·(I·N)) − N·√(1 − η²·(1 − (I·N)²)).
     * Devuelve {@code null} si la raíz es negativa: reflexión interna total (RIT).
     */
    public static double[] refractar(double[] incidente, double[] normal, double n1, double n2) {
        // TODO(S1/T1.4)
        throw new UnsupportedOperationException("TODO(S1/T1.4)");
    }

    /**
     * Ángulo crítico θc = asin(n2/n1), definido solo si n1 > n2.
     * Devuelve NaN si no existe.
     */
    public static double anguloCritico(double n1, double n2) {
        // TODO(S1/T1.4)
        throw new UnsupportedOperationException("TODO(S1/T1.4)");
    }

    /** true si el ángulo de incidencia supera el ángulo crítico → ocurre RIT. */
    public static boolean superaAnguloCritico(double anguloIncidencia, double n1, double n2) {
        // TODO(S1/T1.4)
        throw new UnsupportedOperationException("TODO(S1/T1.4)");
    }

    /** Producto punto de dos vectores 3D. */
    public static double punto(double[] a, double[] b) {
        // TODO(S1/T1.4)
        throw new UnsupportedOperationException("TODO(S1/T1.4)");
    }

    /** Producto cruz de dos vectores 3D. */
    public static double[] cruz(double[] a, double[] b) {
        // TODO(S1/T1.4)
        throw new UnsupportedOperationException("TODO(S1/T1.4)");
    }
}
