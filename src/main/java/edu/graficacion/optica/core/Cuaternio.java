package edu.graficacion.optica.core;

/**
 * Cuaternio (w, x, y, z) para orientación 3D sin gimbal lock.
 * Se usa para orientar elementos ópticos y para la órbita de la cámara.
 *
 * <p>Temas: 3.8 (orientación 3D) · HU-1, HU-5 · Sprint 1 · Tareas T1.6, T3.6</p>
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

    /** Producto de cuaternios: composición de rotaciones (primero {@code otro}, luego este). */
    public Cuaternio multiplicar(Cuaternio otro) {
        return new Cuaternio(
                w * otro.w - x * otro.x - y * otro.y - z * otro.z,
                w * otro.x + x * otro.w + y * otro.z - z * otro.y,
                w * otro.y - x * otro.z + y * otro.w + z * otro.x,
                w * otro.z + x * otro.y - y * otro.x + z * otro.w
        );
    }

    /**
     * Rota un vector (x, y, z) por este cuaternio:
     * v' = v + 2·w·(q⃗ × v) + 2·(q⃗ × (q⃗ × v)).
     */
    public double[] rotar(double[] v) {
        double[] q = {x, y, z};
        double[] qv = OpticaMatematica.cruz(q, v);
        double[] qqv = OpticaMatematica.cruz(q, qv);
        return new double[]{
                v[0] + 2.0 * w * qv[0] + 2.0 * qqv[0],
                v[1] + 2.0 * w * qv[1] + 2.0 * qqv[1],
                v[2] + 2.0 * w * qv[2] + 2.0 * qqv[2]
        };
    }

    /** Cuaternio normalizado (módulo 1). */
    public Cuaternio normalizado() {
        double m = Math.sqrt(w * w + x * x + y * y + z * z);
        if (m == 0.0) {
            throw new IllegalArgumentException("No se puede normalizar el cuaternio nulo");
        }
        return new Cuaternio(w / m, x / m, y / m, z / m);
    }

    /**
     * Cuaternio de rotación de {@code angulo} radianes alrededor de un eje unitario
     * (representación eje-ángulo → cuaternio, sin gimbal lock).
     */
    public static Cuaternio rotacionEje(double[] eje, double angulo) {
        double[] e = OpticaMatematica.normalizar(eje);
        double s = Math.sin(angulo / 2.0);
        return new Cuaternio(Math.cos(angulo / 2.0), e[0] * s, e[1] * s, e[2] * s);
    }

    /**
     * Cuaternio que rota el eje +X (eje óptico local) hacia la dirección indicada.
     * Sin gimbal lock: los casos paralelo y antiparalelo se resuelven explícitamente.
     */
    public static Cuaternio orientarHacia(double dx, double dy, double dz) {
        double[] d = OpticaMatematica.normalizar(new double[]{dx, dy, dz});
        double cos = d[0]; // coseno del ángulo entre +X y d
        if (cos > 1.0 - 1.0e-12) {
            return new Cuaternio(); // identidad: ya apunta a +X
        }
        if (cos < -1.0 + 1.0e-12) {
            return new Cuaternio(0.0, 0.0, 1.0, 0.0); // rotación de π alrededor de +Y
        }
        double[] eje = OpticaMatematica.normalizar(
                OpticaMatematica.cruz(new double[]{1.0, 0.0, 0.0}, d));
        double angulo = Math.acos(Math.max(-1.0, Math.min(1.0, cos)));
        double s = Math.sin(angulo / 2.0);
        return new Cuaternio(Math.cos(angulo / 2.0), eje[0] * s, eje[1] * s, eje[2] * s);
    }

    /**
     * Interpolación esférica (slerp) entre dos orientaciones: resultado para
     * alfa = 0 → a, alfa = 1 → b. Se usa para animar orientaciones de elementos (T3.6).
     */
    public static Cuaternio slerp(Cuaternio a, Cuaternio b, double alfa) {
        Cuaternio qa = a.normalizado();
        Cuaternio qb = b.normalizado();
        double dot = qa.w * qb.w + qa.x * qb.x + qa.y * qb.y + qa.z * qb.z;
        if (dot < 0.0) { // camino más corto
            qb = new Cuaternio(-qb.w, -qb.x, -qb.y, -qb.z);
            dot = -dot;
        }
        if (dot > 0.9995) { // casi paralelos → interpolación lineal + normalización
            return new Cuaternio(
                    qa.w + alfa * (qb.w - qa.w),
                    qa.x + alfa * (qb.x - qa.x),
                    qa.y + alfa * (qb.y - qa.y),
                    qa.z + alfa * (qb.z - qa.z)
            ).normalizado();
        }
        double theta0 = Math.acos(Math.max(-1.0, Math.min(1.0, dot)));
        double sinTheta0 = Math.sin(theta0);
        double s0 = Math.sin((1.0 - alfa) * theta0) / sinTheta0;
        double s1 = Math.sin(alfa * theta0) / sinTheta0;
        return new Cuaternio(
                s0 * qa.w + s1 * qb.w,
                s0 * qa.x + s1 * qb.x,
                s0 * qa.y + s1 * qb.y,
                s0 * qa.z + s1 * qb.z
        ).normalizado();
    }
}
