package edu.graficacion.optica.core;

/**
 * Operaciones matemáticas del trazado de rayos:
 * vectores, reflexión especular, ley de Snell vectorial, ángulo crítico y
 * estabilidad numérica para incidencias casi tangenciales.
 *
 * <p>Temas: 3.3 (vectores), 3.11 (verificaciones) · HU-1 · Sprint 1 · Tarea T1.4</p>
 */
public final class OpticaMatematica {

    /**
     * Umbral angular ε: incidencias casi tangenciales (cos(θi) &lt; ε) se tratan
     * como reflexión interna total para evitar inestabilidad numérica
     * (mitigación de riesgo de la propuesta).
     */
    public static final double EPSILON_TANGENCIAL = 1.0e-6;

    private OpticaMatematica() {
    }

    // ---------- Vectores (tema 3.3) ----------

    /** Producto punto de dos vectores 3D. */
    public static double punto(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    /** Producto cruz de dos vectores 3D. */
    public static double[] cruz(double[] a, double[] b) {
        return new double[]{
                a[1] * b[2] - a[2] * b[1],
                a[2] * b[0] - a[0] * b[2],
                a[0] * b[1] - a[1] * b[0]
        };
    }

    /** Vector normalizado (módulo 1). */
    public static double[] normalizar(double[] v) {
        double m = Math.sqrt(punto(v, v));
        if (m == 0.0) {
            throw new IllegalArgumentException("No se puede normalizar el vector nulo");
        }
        return new double[]{v[0] / m, v[1] / m, v[2] / m};
    }

    /** a − b. */
    public static double[] restar(double[] a, double[] b) {
        return new double[]{a[0] - b[0], a[1] - b[1], a[2] - b[2]};
    }

    /** v · escalar. */
    public static double[] escalar(double[] v, double s) {
        return new double[]{v[0] * s, v[1] * s, v[2] * s};
    }

    // ---------- Reflexión especular (tema 3.3) ----------

    /**
     * Reflexión especular: R = I − 2·(I·N)·N.
     * Precondición: I y N unitarios, N orientada contra el rayo incidente (I·N ≤ 0).
     */
    public static double[] reflejar(double[] incidente, double[] normal) {
        double cos = punto(incidente, normal);
        return new double[]{
                incidente[0] - 2.0 * cos * normal[0],
                incidente[1] - 2.0 * cos * normal[1],
                incidente[2] - 2.0 * cos * normal[2]
        };
    }

    // ---------- Refracción — ley de Snell vectorial (tema 3.3) ----------

    /**
     * Ley de Snell vectorial con η = n1/n2:
     * T = η·I + (η·cosθi − √(1 − η²·(1 − cos²θi)))·N
     * con cosθi = −(I·N) y N orientada contra el rayo incidente.
     *
     * @return dirección refractada unitaria, o {@code null} si ocurre reflexión
     *         interna total (radicando negativo) o incidencia casi tangencial (ε)
     */
    public static double[] refractar(double[] incidente, double[] normal, double n1, double n2) {
        double[] i = normalizar(incidente);
        double[] n = normalizar(normal);
        double eta = n1 / n2;
        double cosI = -punto(i, n);
        if (cosI < EPSILON_TANGENCIAL) {
            return null; // incidencia casi tangencial → fallback a reflexión interna total
        }
        double radicando = 1.0 - eta * eta * (1.0 - cosI * cosI);
        if (radicando < 0.0) {
            return null; // reflexión interna total (supera el ángulo crítico)
        }
        double k = Math.sqrt(radicando);
        double[] t = {
                eta * i[0] + (eta * cosI - k) * n[0],
                eta * i[1] + (eta * cosI - k) * n[1],
                eta * i[2] + (eta * cosI - k) * n[2]
        };
        return normalizar(t);
    }

    // ---------- Ángulo crítico y reflexión interna total (tema 3.11) ----------

    /**
     * Ángulo crítico θc = asin(n2/n1), definido solo si n1 > n2.
     *
     * @return θc en radianes, o {@code Double.NaN} si no existe
     */
    public static double anguloCritico(double n1, double n2) {
        if (n1 <= n2) {
            return Double.NaN;
        }
        return Math.asin(n2 / n1);
    }

    /** true si el ángulo de incidencia supera el ángulo crítico → ocurre reflexión interna total. */
    public static boolean superaAnguloCritico(double anguloIncidencia, double n1, double n2) {
        double thetaC = anguloCritico(n1, n2);
        return !Double.isNaN(thetaC) && anguloIncidencia > thetaC;
    }
}
