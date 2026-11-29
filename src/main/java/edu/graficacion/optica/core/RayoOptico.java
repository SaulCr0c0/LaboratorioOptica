package edu.graficacion.optica.core;

/**
 * Rayo óptico: par (origen, dirección) con parámetros físicos del trazado.
 * Recorrido paramétrico: P(t) = origen + t · dirección, con t > 0 por delante del rayo.
 *
 * <p>Temas: 3.3 (vectores) · HU-1 · Sprint 1 · Tarea T1.2</p>
 */
public class RayoOptico {

    /** Origen en coordenadas homogéneas (w = 0 representa un haz paralelo; para trazar se requiere w ≠ 0). */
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

    /** Clasificación del rayo dentro del haz (diagrama: marginales y principales). */
    public enum Clase {
        ORDINARIO, ///< rayo cualquiera del haz
        MARGINAL,  ///< rayo que raspa el borde de la apertura (define el cono)
        PRINCIPAL  ///< rayo que pasa por el centro de la apertura (define el aumento)
    }

    public Clase clase = Clase.ORDINARIO;

    /** Punto del rayo en el parámetro t: P(t) = origen + t · dirección. */
    public double[] puntoEn(double t) {
        double[] o = origen.aCartesiano();
        return new double[]{
                o[0] + t * direccion[0],
                o[1] + t * direccion[1],
                o[2] + t * direccion[2]
        };
    }

    /** Copia independiente del rayo (el trazado modifica la copia, no el original). */
    public RayoOptico copia() {
        RayoOptico r = new RayoOptico();
        r.origen = new PuntoHomogeneo(origen.x, origen.y, origen.z, origen.w);
        r.direccion = direccion.clone();
        r.intensidad = intensidad;
        r.longitudOndaNm = longitudOndaNm;
        r.rebotes = rebotes;
        r.vivo = vivo;
        r.clase = clase;
        return r;
    }
}
