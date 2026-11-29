package edu.graficacion.optica.analysis;

import edu.graficacion.optica.core.OpticaMatematica;
import edu.graficacion.optica.core.RayoOptico;

/**
 * Sensor virtual representado como tensor/matriz de radiancia de alto × ancho.
 * La imagen final se forma por acumulación algebraica: cada rayo que alcanza
 * el plano focal deposita intensidad mediante proyección perspectiva (el peso
 * se modula por el coseno de oblicuidad |D·N|) con splat bilineal entre los
 * 4 píxeles vecinos. Precisión doble para evitar pérdida de precisión en
 * distancias al eje óptico.
 *
 * <p>Temas: 3.1 (tensores/imágenes), 3.7 (proyecciones) · HU-6 · Sprint 4 · Tarea T4.1</p>
 */
public class SensorTensor {

    /** Dimensiones del sensor en píxeles (alto × ancho). */
    public int alto = 256;
    public int ancho = 256;

    /** Tamaño físico del sensor (mm). */
    public double altoFisico = 10.0;
    public double anchoFisico = 10.0;

    /** Tensor de radiancia acumulada [fila][columna], precisión doble. */
    public double[][] radiancia = new double[alto][ancho];

    /** Reinicia el tensor a cero (nueva exposición). */
    public void reiniciar() {
        radiancia = new double[alto][ancho];
    }

    /**
     * Acumula un rayo en el sensor mediante intersección rayo-plano focal
     * y proyección perspectiva a coordenadas de píxel.
     *
     * <p>Convención: el plano del sensor tiene normal ±X; la columna crece con
     * +Y del mundo y la fila 0 corresponde a +Z (arriba). El tramo del rayo solo
     * deposita si cruza el plano dentro de su longitud ({@code 0 ≤ t ≤ longitudTramo}).</p>
     *
     * @param rayo rayo que se proyecta sobre el sensor
     * @param longitudTramo extensión real del tramo (mm) para no depositar rayos
     *                      que mueren antes de alcanzar el plano focal
     * @param planoFocalPosicion centro del sensor sobre el plano focal (mm)
     * @param planoFocalNormal normal del plano focal (±X en el banco)
     * @return true si el rayo impactó dentro del sensor
     */
    public boolean acumularRayo(RayoOptico rayo, double longitudTramo,
                                double[] planoFocalPosicion, double[] planoFocalNormal) {
        double[] n = OpticaMatematica.normalizar(planoFocalNormal);
        double[] o = rayo.origen.aCartesiano();
        double[] d = rayo.direccion;
        double denominador = OpticaMatematica.punto(d, n);
        if (Math.abs(denominador) < 1.0e-12) {
            return false; // rayo paralelo al sensor: nunca lo cruza
        }
        double[] v = OpticaMatematica.restar(planoFocalPosicion, o);
        double t = OpticaMatematica.punto(v, n) / denominador;
        if (t < 0.0 || t > longitudTramo) {
            return false; // el tramo muere antes de alcanzar el plano focal
        }
        double[] p = rayo.puntoEn(t);

        // Ejes del plano del sensor: columna = +Y, fila = +Z (para n = ±X)
        double[] ejeColumna = ejeOrtonormal(n);
        double[] ejeFila = OpticaMatematica.cruz(n, ejeColumna);
        double[] rel = OpticaMatematica.restar(p, planoFocalPosicion);
        double u = OpticaMatematica.punto(rel, ejeColumna);
        double w = OpticaMatematica.punto(rel, ejeFila);

        double columna = (u + anchoFisico / 2.0) / anchoFisico * ancho - 0.5;
        double fila = (altoFisico / 2.0 - w) / altoFisico * alto - 0.5;
        if (columna < -1.0 || columna > ancho - 0.0 || fila < -1.0 || fila > alto - 0.0) {
            return false; // fuera del área sensible
        }

        // Acumulación bilineal con factor de oblicuidad (proyección perspectiva)
        double peso = rayo.intensidad * Math.abs(denominador);
        int f0 = (int) Math.floor(fila);
        int c0 = (int) Math.floor(columna);
        double df = fila - f0;
        double dc = columna - c0;
        for (int f = f0; f <= f0 + 1; f++) {
            for (int c = c0; c <= c0 + 1; c++) {
                double wPeso = ((f == f0) ? 1.0 - df : df) * ((c == c0) ? 1.0 - dc : dc);
                if (wPeso <= 0.0 || f < 0 || f >= alto || c < 0 || c >= ancho) {
                    continue;
                }
                radiancia[f][c] += peso * wPeso;
            }
        }
        return true;
    }

    /** Intensidad normalizada [0, 1] en un píxel (para visualización). */
    public double radianciaNormalizada(int fila, int columna) {
        double maximo = 0.0;
        for (double[] renglon : radiancia) {
            for (double valor : renglon) {
                maximo = Math.max(maximo, valor);
            }
        }
        if (maximo <= 0.0) {
            return 0.0;
        }
        return radiancia[fila][columna] / maximo;
    }

    /** Máximo de radiancia acumulada del sensor (0 si está vacío). */
    public double radianciaMaxima() {
        double maximo = 0.0;
        for (double[] renglon : radiancia) {
            for (double valor : renglon) {
                maximo = Math.max(maximo, valor);
            }
        }
        return maximo;
    }

    /** Eje unitario del plano ortogonal a la normal (columna = +Y para n = ±X). */
    private static double[] ejeOrtonormal(double[] n) {
        double[] eje = OpticaMatematica.cruz(new double[]{0.0, 0.0, 1.0}, n);
        if (OpticaMatematica.punto(eje, eje) < 1.0e-24) {
            eje = OpticaMatematica.cruz(new double[]{0.0, 1.0, 0.0}, n);
        }
        return OpticaMatematica.normalizar(eje);
    }
}
