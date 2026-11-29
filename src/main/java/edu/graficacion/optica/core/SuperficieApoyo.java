package edu.graficacion.optica.core;

/**
 * Utilidades geométricas de apoyo para el motor de trazado
 * (verificaciones geométricas, tema 3.11).
 */
public final class SuperficieApoyo {

    /** Umbral t mínimo para considerar válida una intersección. */
    private static final double EPSILON_T = 1.0e-9;

    private SuperficieApoyo() {
    }

    /**
     * Intersección rayo-esfera (ecuación de 2.º grado): devuelve la menor raíz
     * positiva t &gt; ε, o {@code Double.NaN} si la semirrecta no alcanza la esfera.
     * Se usa para el clipping y el culling del frustum del sensor (T2.3).
     */
    public static double interseccionEsfera(RayoOptico rayo, double[] centro, double radio) {
        double[] o = rayo.origen.aCartesiano();
        double[] d = rayo.direccion;
        double[] oc = OpticaMatematica.restar(o, centro);
        double a = OpticaMatematica.punto(d, d);
        double b = 2.0 * OpticaMatematica.punto(oc, d);
        double c = OpticaMatematica.punto(oc, oc) - radio * radio;
        double disc = b * b - 4.0 * a * c;
        if (disc < 0.0) {
            return Double.NaN;
        }
        double raiz = Math.sqrt(disc);
        double t1 = (-b - raiz) / (2.0 * a);
        double t2 = (-b + raiz) / (2.0 * a);
        if (t1 > EPSILON_T) {
            return t1;
        }
        if (t2 > EPSILON_T) {
            return t2;
        }
        return Double.NaN;
    }
}
