package edu.graficacion.optica.optics;

/**
 * Matriz de transferencia de rayos 2×2 (ABCD) para el análisis paraxial.
 * Relaciona (altura respecto al eje óptico, ángulo) antes y después de cada elemento:
 * <pre>
 *   [y']   [A B] [y]
 *   [θ'] = [C D] [θ]
 * </pre>
 * Casos fundamentales:
 * <ul>
 *   <li>Traslación de distancia d: [1 d; 0 1]</li>
 *   <li>Refracción en superficie plana: [1 0; 0 n1/n2]</li>
 *   <li>Lente delgada de foco f: [1 0; −1/f 1]</li>
 *   <li>Espejo esférico de radio R: [1 0; −2/R 1]</li>
 * </ul>
 *
 * <p>Temas: 3.1, 3.2, 3.7 · HU-4 · Sprint 3 · Tareas T3.2, T3.3</p>
 */
public class MatrizABCD {

    public double a = 1.0, b = 0.0, c = 0.0, d = 1.0;

    /** Matriz identidad (sistema sin elementos). */
    public static MatrizABCD identidad() {
        // TODO(S3/T3.2)
        throw new UnsupportedOperationException("TODO(S3/T3.2)");
    }

    /** Composición de sistemas: M_total = M2 · M1 (el rayo pasa primero por M1). */
    public MatrizABCD componer(MatrizABCD siguiente) {
        // TODO(S3/T3.2)
        throw new UnsupportedOperationException("TODO(S3/T3.2)");
    }

    /** Aplica la matriz a un rayo (y, θ) devolviendo [y', θ']. */
    public double[] aplicar(double y, double theta) {
        // TODO(S3/T3.2)
        throw new UnsupportedOperationException("TODO(S3/T3.2)");
    }

    // ---------- Bloques fundamentales ----------

    public static MatrizABCD traslacion(double distancia) {
        // TODO(S3/T3.2)
        throw new UnsupportedOperationException("TODO(S3/T3.2)");
    }

    public static MatrizABCD lenteDelgada(double distanciaFocal) {
        // TODO(S3/T3.2)
        throw new UnsupportedOperationException("TODO(S3/T3.2)");
    }

    public static MatrizABCD superficieRefractante(double radioCurvatura, double n1, double n2) {
        // TODO(S3/T3.2)
        throw new UnsupportedOperationException("TODO(S3/T3.2)");
    }

    public static MatrizABCD espejoEsferico(double radioCurvatura) {
        // TODO(S3/T3.2)
        throw new UnsupportedOperationException("TODO(S3/T3.2)");
    }

    // ---------- Mediciones derivadas (HU-4) ----------

    /** Distancia de imagen para una distancia de objeto dada (mm). */
    public double distanciaImagen(double distanciaObjeto) {
        // TODO(S3/T3.2)
        throw new UnsupportedOperationException("TODO(S3/T3.2)");
    }

    /** Aumento lateral m = −s'/s (verificación: M_objetivo × M_ocular en el microscopio). */
    public double aumentoLateral(double distanciaObjeto) {
        // TODO(S3/T3.2)
        throw new UnsupportedOperationException("TODO(S3/T3.2)");
    }

    /** Distancia focal efectiva del sistema compuesto: f = −1/C. */
    public double distanciaFocalEfectiva() {
        // TODO(S3/T3.2)
        throw new UnsupportedOperationException("TODO(S3/T3.2)");
    }

    /** ¿La imagen es real (s' > 0) o virtual (s' < 0)? */
    public boolean esImagenReal(double distanciaObjeto) {
        // TODO(S3/T3.2)
        throw new UnsupportedOperationException("TODO(S3/T3.2)");
    }
}
