package edu.graficacion.optica.analysis;

import edu.graficacion.optica.core.RayoOptico;

/**
 * Sensor virtual representado como tensor/matriz de radiancia de alto × ancho.
 * La imagen final se forma por acumulación algebraica: cada rayo que alcanza
 * el plano focal deposita intensidad mediante proyección perspectiva.
 * Precisión doble para evitar pérdida de precisión en distancias al eje óptico.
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
        // TODO(S4/T4.1)
        throw new UnsupportedOperationException("TODO(S4/T4.1)");
    }

    /**
     * Acumula un rayo en el sensor mediante intersección rayo-plano focal
     * y proyección perspectiva a coordenadas de píxel.
     *
     * @return true si el rayo impactó dentro del sensor
     */
    public boolean acumularRayo(RayoOptico rayo, double[] planoFocalPosicion, double[] planoFocalNormal) {
        // TODO(S4/T4.1)
        throw new UnsupportedOperationException("TODO(S4/T4.1)");
    }

    /** Intensidad normalizada [0, 1] en un píxel (para visualización). */
    public double radianciaNormalizada(int fila, int columna) {
        // TODO(S4/T4.1)
        throw new UnsupportedOperationException("TODO(S4/T4.1)");
    }
}
