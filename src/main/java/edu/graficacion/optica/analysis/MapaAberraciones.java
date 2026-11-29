package edu.graficacion.optica.analysis;

/**
 * Aberraciones ópticas cuantificadas sobre el plano focal.
 * Se comparan los modos "paraxial ideal" vs. "real": la diferencia entre el
 * modelo ideal y la óptica real se cuantifica con estas métricas.
 *
 * <p>Temas: 3.1, 3.9 (generalización), 3.11 · HU-6 · Sprint 4 · Tarea T4.2</p>
 */
public class MapaAberraciones {

    /** Dispersión de Cauchy: n(λ) = A + B/λ² para modelar aberración cromática. */
    public static class DispersiónCauchy {
        public double a = 1.4580;
        public double b = 4200.0; // nm²

        /** Índice de refracción para una longitud de onda (nm). */
        public double indicePara(double longitudOndaNm) {
            // TODO(S4/T4.2)
            throw new UnsupportedOperationException("TODO(S4/T4.2)");
        }
    }

    /** Aberración esférica: desenfoque de rayos marginales respecto a los paraxiales (mm). */
    public double aberracionEsférica = 0.0;

    /** Aberración cromática: separación de focos para λ roja/verde/azul (mm). */
    public double aberracionCromatica = 0.0;

    /** Coma: asimetría del spot para puntos fuera del eje (mm). */
    public double coma = 0.0;

    /** Radio del círculo de confusión mínimo (spot diagram) en el plano focal (mm). */
    public double radioSpot = 0.0;

    /** Genera el mapa de falso color según la densidad de impactos en el sensor. */
    public int[][] generarMapaFalsoColor(SensorTensor sensor) {
        // TODO(S4/T4.2)
        throw new UnsupportedOperationException("TODO(S4/T4.2)");
    }
}
