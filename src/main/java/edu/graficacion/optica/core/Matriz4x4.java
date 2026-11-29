package edu.graficacion.optica.core;

/**
 * Matriz de transformación homogénea 4×4 (traslación ∘ rotación ∘ escalado).
 * Se aplica a puntos homogéneos y a cuádricas (Q' = M⁻ᵀ·Q·M⁻¹).
 *
 * <p>Temas: 3.4 (transformaciones lineales), 3.6 (afines) · HU-1 · Sprint 1 · Tarea T1.6</p>
 */
public class Matriz4x4 {

    public double[][] m = identidadMatriz();

    /** Aplica la matriz a un punto homogéneo: p' = M · p. */
    public PuntoHomogeneo aplicar(PuntoHomogeneo p) {
        double[] v = {p.x, p.y, p.z, p.w};
        double[] r = new double[4];
        for (int i = 0; i < 4; i++) {
            double s = 0.0;
            for (int j = 0; j < 4; j++) {
                s += m[i][j] * v[j];
            }
            r[i] = s;
        }
        return new PuntoHomogeneo(r[0], r[1], r[2], r[3]);
    }

    /**
     * Composición de transformaciones: primero se aplica esta y luego {@code otra}.
     * Resultado: M = otra · esta.
     */
    public Matriz4x4 componer(Matriz4x4 otra) {
        Matriz4x4 r = new Matriz4x4();
        r.m = multiplicar(otra.m, this.m);
        return r;
    }

    /** Traslación pura. */
    public static Matriz4x4 traslacion(double tx, double ty, double tz) {
        Matriz4x4 r = new Matriz4x4();
        r.m[0][3] = tx;
        r.m[1][3] = ty;
        r.m[2][3] = tz;
        return r;
    }

    /** Rotación dada por un cuaternio (tema 3.8: sin gimbal lock). */
    public static Matriz4x4 rotacion(Cuaternio q0) {
        Cuaternio q = q0.normalizado();
        Matriz4x4 r = new Matriz4x4();
        double xx = q.x * q.x, yy = q.y * q.y, zz = q.z * q.z;
        double xy = q.x * q.y, xz = q.x * q.z, yz = q.y * q.z;
        double wx = q.w * q.x, wy = q.w * q.y, wz = q.w * q.z;
        r.m[0][0] = 1.0 - 2.0 * (yy + zz);
        r.m[0][1] = 2.0 * (xy - wz);
        r.m[0][2] = 2.0 * (xz + wy);
        r.m[1][0] = 2.0 * (xy + wz);
        r.m[1][1] = 1.0 - 2.0 * (xx + zz);
        r.m[1][2] = 2.0 * (yz - wx);
        r.m[2][0] = 2.0 * (xz - wy);
        r.m[2][1] = 2.0 * (yz + wx);
        r.m[2][2] = 1.0 - 2.0 * (xx + yy);
        return r;
    }

    /** Transpuesta de la matriz de esta transformación. */
    public Matriz4x4 transpuesta() {
        Matriz4x4 r = new Matriz4x4();
        r.m = transpuesta(this.m);
        return r;
    }

    /**
     * Inversa de la transformación (método del adjunto / cofactores).
     * Falla si la matriz es singular.
     */
    public Matriz4x4 inversa() {
        double[][] inv = inversa(this.m);
        Matriz4x4 r = new Matriz4x4();
        r.m = inv;
        return r;
    }

    // ---------- Utilidades estáticas sobre double[4][4] ----------

    /** Producto de matrices C = A · B. */
    public static double[][] multiplicar(double[][] a, double[][] b) {
        double[][] c = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                double s = 0.0;
                for (int k = 0; k < 4; k++) {
                    s += a[i][k] * b[k][j];
                }
                c[i][j] = s;
            }
        }
        return c;
    }

    /** Transpuesta de una matriz 4×4. */
    public static double[][] transpuesta(double[][] a) {
        double[][] t = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                t[i][j] = a[j][i];
            }
        }
        return t;
    }

    /** Inversa de una matriz 4×4 por cofactores. Falla si es singular. */
    public static double[][] inversa(double[][] a) {
        double[] det = new double[1];
        double[][] inv = inversaPorCofactores(a, det);
        if (Math.abs(det[0]) < 1.0e-12) {
            throw new ArithmeticException("Matriz singular: no tiene inversa");
        }
        return inv;
    }

    private static double[][] identidadMatriz() {
        double[][] i = new double[4][4];
        for (int k = 0; k < 4; k++) {
            i[k][k] = 1.0;
        }
        return i;
    }

    private static double[][] inversaPorCofactores(double[][] a, double[] detSalida) {
        double[][] r = new double[4][4];
        double det = 0.0;
        for (int i = 0; i < 4; i++) {
            det += a[0][i] * cofactor(a, 0, i);
        }
        detSalida[0] = det;
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                r[j][i] = cofactor(a, i, j) / det; // adjunta transpuesta
            }
        }
        return r;
    }

    private static double cofactor(double[][] a, int fila, int columna) {
        double[][] menor = new double[3][3];
        int f = 0;
        for (int i = 0; i < 4; i++) {
            if (i == fila) {
                continue;
            }
            int c = 0;
            for (int j = 0; j < 4; j++) {
                if (j == columna) {
                    continue;
                }
                menor[f][c] = a[i][j];
                c++;
            }
            f++;
        }
        double d = menor[0][0] * (menor[1][1] * menor[2][2] - menor[1][2] * menor[2][1])
                - menor[0][1] * (menor[1][0] * menor[2][2] - menor[1][2] * menor[2][0])
                + menor[0][2] * (menor[1][0] * menor[2][1] - menor[1][1] * menor[2][0]);
        return ((fila + columna) % 2 == 0) ? d : -d;
    }
}
