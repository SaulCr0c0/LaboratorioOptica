package edu.graficacion.optica.core;

/**
 * Rayo óptico: par (origen, dirección) con parámetros físicos del trazado.
 * La dirección se mantiene normalizada; el recorrido es P(t) = origen + t · dirección,
 * con t > 0 por delante del rayo.
 *
 * <p>Temas: 3.3 (vectores) · HU-1 · Sprint 1 · Tarea T1.2</p>
 */
public class RayoOptico {

    /** Origen en coordenadas homogéneas (permite haces paralelos: w = 0). */
    public PuntoHomogeneo origen = new PuntoHomogeneo();

    /** Dirección unitaria del rayo (x, y, z). */
    public double[] direccion = {1.0, 0.0, 0.0};

    /** Intensidad relativa del rayo (para la acumulación en el sensor). */
    public double intensidad = 1.0;

    /** Longitud de onda en nanómetros (550 nm = verde). Permite modelar dispersión cromática. */
    public double longitudOndaNm = 550.0;

    /** Número de encuentros (reflexiones/refracciones) acumulados. */
    public int rebotes = 0;

    /** false si el rayo fue recortado por un diafragma, culling o ángulo crítico. */
    public boolean vivo = true;

    /** Punto del rayo en el parámetro t: P(t) = origen + t · dirección. */
    public double[] puntoEn(double t) {
        // TODO(S1/T1.2): origen.cartesiano + t * direccion
        throw new UnsupportedOperationException("TODO(S1/T1.2)");
    }
}
