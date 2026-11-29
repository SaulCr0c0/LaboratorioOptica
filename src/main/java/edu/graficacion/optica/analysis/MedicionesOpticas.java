package edu.graficacion.optica.analysis;

/**
 * Mediciones ópticas calculadas automáticamente para el sistema trazado.
 * Se calculan por dos vías que deben coincidir (verificación cruzada):
 * <ol>
 *   <li>Análisis paraxial con matrices ABCD (MatrizABCD)</li>
 *   <li>Resultado medido sobre los rayos realmente trazados (MotorTrazado)</li>
 * </ol>
 *
 * <p>Temas: 3.1, 3.2, 3.7 · HU-4 · Sprint 3 · Tarea T3.2</p>
 */
public class MedicionesOpticas {

    /** Distancia de la imagen respecto al último elemento (mm). Positiva si es real. */
    public double distanciaImagen = 0.0;

    /** Altura de la imagen sobre el eje óptico (mm). */
    public double alturaImagen = 0.0;

    /** Aumento lateral m = altura imagen / altura objeto. */
    public double aumentoLateral = 0.0;

    /** Distancia focal efectiva del sistema compuesto (mm). */
    public double distanciaFocalEfectiva = 0.0;

    /** true si la imagen es real (se forma sobre el sensor); false si es virtual. */
    public boolean imagenReal = true;

    /** Valor paraxial (teórico) de cada medición, para comparar con el modo real. */
    public double distanciaImagenParaxial = 0.0;
    public double aumentoLateralParaxial = 0.0;

    /** Diferencia relativa entre modo paraxial y real (indicador de aberración global). */
    public double errorRelativo() {
        // TODO(S3/T3.2)
        throw new UnsupportedOperationException("TODO(S3/T3.2)");
    }
}
