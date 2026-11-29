package edu.graficacion.optica.core;

/**
 * Superficie cuádrica general en coordenadas homogéneas:
 * Pᵀ Q P = 0, con P = (x, y, z, w)ᵀ y Q matriz simétrica 4×4.
 * La intersección con un rayo P(t) = O + t·D produce una ecuación de 2.º grado:
 * a·t² + b·t + c = 0, con a = DᵀQD, b = 2·OᵀQD, c = OᵀQO.
 *
 * <p>Temas: 3.5 (homogéneas), 3.11 (intersecciones) · HU-1 · Sprint 1 · Tareas T1.2, T1.3</p>
 */
public class Cuadrica {

    /** Matriz simétrica 4×4 de la cuádrica, en precisión doble. */
    public double[][] q = {
            {1.0, 0.0, 0.0, 0.0},
            {0.0, 1.0, 0.0, 0.0},
            {0.0, 0.0, 1.0, 0.0},
            {0.0, 0.0, 0.0, -1.0}
    };

    /**
     * Normal explícita para cuádricas degeneradas (planos), cuyo gradiente se
     * anula sobre la superficie. Apunta hacia el exterior (medio índiceExterno).
     */
    public double[] normalExplicita = null;

    /**
     * Término independiente del plano explícito (n·X = d0) para cuádricas
     * degeneradas creadas con {@link #plano}. Permite la intersección directa
     * y estable {@link #interseccionPlano} (el gradiente se anula en el plano).
     */
    public double planoD0 = Double.NaN;

    /** Evalúa la forma cuadrática Pᵀ Q P para un punto homogéneo. */
    public double evaluar(PuntoHomogeneo p) {
        double[] v = {p.x, p.y, p.z, p.w};
        return formaCuadratica(v, v);
    }

    /**
     * Coeficientes (a, b, c) de la intersección rayo-cuádrica (ec. de 2.º grado),
     * con el origen tratado como punto cartesiano (w = 1) y la dirección como
     * punto en el infinito (w = 0).
     */
    public double[] coeficientesInterseccion(double[] origen, double[] direccion) {
        double[] o = {origen[0], origen[1], origen[2], 1.0};
        double[] d = {direccion[0], direccion[1], direccion[2], 0.0};
        double a = formaCuadratica(d, d);
        double b = 2.0 * formaCuadratica(o, d);
        double c = formaCuadratica(o, o);
        return new double[]{a, b, c};
    }

    /**
     * Normal unitaria de la superficie en un punto cartesiano:
     * gradiente ∇(PᵀQP) = 2·Q·P (se normaliza, por lo que el factor 2 es irrelevante).
     * Para cuádricas degeneradas (planos) se usa la normal explícita, ya que el
     * gradiente se anula sobre la superficie.
     */
    public double[] normalEn(double[] puntoCartesiano) {
        double[] p = {puntoCartesiano[0], puntoCartesiano[1], puntoCartesiano[2], 1.0};
        double[] g = new double[3];
        for (int i = 0; i < 3; i++) {
            double s = 0.0;
            for (int j = 0; j < 4; j++) {
                s += q[i][j] * p[j];
            }
            g[i] = s;
        }
        double norma2 = g[0] * g[0] + g[1] * g[1] + g[2] * g[2];
        if (norma2 < 1.0e-24 && normalExplicita != null) {
            return OpticaMatematica.normalizar(normalExplicita);
        }
        return OpticaMatematica.normalizar(g);
    }

    /**
     * Intersección rayo-plano estable para cuádricas degeneradas (planos).
     * La cuádrica del plano es un trinomio cuadrado perfecto (discriminante 0),
     * por lo que la fórmula cuadrática general pierde precisión por cancelación
     * catastrófica; aquí se resuelve directamente n·(O + t·D) = d0.
     *
     * @return distancia t del impacto (puede ser ≤ 0), o {@code Double.NaN} si el
     *         rayo es paralelo al plano
     */
    public double interseccionPlano(double[] origen, double[] direccion) {
        if (normalExplicita == null || Double.isNaN(planoD0)) {
            return Double.NaN;
        }
        double[] n = normalExplicita;
        double denominador = n[0] * direccion[0] + n[1] * direccion[1] + n[2] * direccion[2];
        if (Math.abs(denominador) < 1.0e-12) {
            return Double.NaN; // paralelo al plano
        }
        double numerador = planoD0 - (n[0] * origen[0] + n[1] * origen[1] + n[2] * origen[2]);
        return numerador / denominador;
    }

    /**
     * Transformación homogénea 4×4 aplicada a la cuádrica: Q' = M⁻ᵀ · Q · M⁻¹.
     * Permite posicionar/rotar superficies (temas 3.4 y 3.6).
     */
    public Cuadrica transformar(Matriz4x4 m) {
        double[][] inv = m.inversa().m;
        double[][] invT = Matriz4x4.transpuesta(inv);
        Cuadrica resultado = new Cuadrica();
        resultado.q = Matriz4x4.multiplicar(Matriz4x4.multiplicar(invT, q), inv);
        if (normalExplicita != null && !Double.isNaN(planoD0)) {
            // El factor de rango 1 del plano, v = (n, −d0), se transforma con la
            // inversa-transpuesta; la normal se normaliza y d0 escala en consecuencia
            double[] v = {normalExplicita[0], normalExplicita[1], normalExplicita[2], -planoD0};
            double[] vt = new double[4];
            for (int i = 0; i < 4; i++) {
                vt[i] = invT[i][0] * v[0] + invT[i][1] * v[1] + invT[i][2] * v[2] + invT[i][3] * v[3];
            }
            double norma = Math.sqrt(vt[0] * vt[0] + vt[1] * vt[1] + vt[2] * vt[2]);
            resultado.normalExplicita = OpticaMatematica.normalizar(new double[]{vt[0], vt[1], vt[2]});
            resultado.planoD0 = -vt[3] / norma;
        }
        return resultado;
    }

    /**
     * Esfera de centro C y radio r:
     * (x−cx)² + (y−cy)² + (z−cz)² − r² = 0.
     */
    public static Cuadrica esfera(double cx, double cy, double cz, double radio) {
        Cuadrica s = new Cuadrica();
        s.q = new double[][]{
                {1.0, 0.0, 0.0, -cx},
                {0.0, 1.0, 0.0, -cy},
                {0.0, 0.0, 1.0, -cz},
                {-cx, -cy, -cz, cx * cx + cy * cy + cz * cz - radio * radio}
        };
        return s;
    }

    /**
     * Plano que pasa por P con normal N: (N·P − N·p)² = 0.
     * Se representa como cuádrica de rango 1: Q = v·vᵀ, con v = (N, −N·p).
     */
    public static Cuadrica plano(double px, double py, double pz, double nx, double ny, double nz) {
        double[] n = OpticaMatematica.normalizar(new double[]{nx, ny, nz});
        double[] v = {n[0], n[1], n[2], -(n[0] * px + n[1] * py + n[2] * pz)};
        Cuadrica s = new Cuadrica();
        s.q = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                s.q[i][j] = v[i] * v[j];
            }
        }
        s.normalExplicita = n; // cuádrica degenerada: el gradiente se anula sobre el plano
        s.planoD0 = n[0] * px + n[1] * py + n[2] * pz;
        return s;
    }

    /** Forma cuadrática uᵀ Q v. */
    private double formaCuadratica(double[] u, double[] v) {
        double s = 0.0;
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                s += u[i] * q[i][j] * v[j];
            }
        }
        return s;
    }
}
