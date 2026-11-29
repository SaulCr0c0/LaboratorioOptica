package edu.graficacion.optica.optics;

import edu.graficacion.optica.core.Cuadrica;
import edu.graficacion.optica.core.RayoOptico;

/**
 * Superficie óptica geométrica con la que colisionan los rayos.
 * Cada superficie es la frontera entre dos medios con índices de refracción
 * distintos (índiceInterno hacia el lado convexo, índiceExterno fuera).
 *
 * <p>Temas: 3.5, 3.11 (intersecciones rayo-superficie) · HU-1 · Sprint 1 · Tarea T1.3</p>
 */
public class SuperficieOptica {

    /** Tipo de superficie óptica soportada por el motor de trazado. */
    public enum Tipo {
        ESFERA,   ///< Superficie esférica (lentes y espejos cóncavos/convexos)
        PLANO,    ///< Superficie plana (diafragmas, plano focal, espejos planos)
        CUADRICA  ///< Cuádrica general (asféricas, deformables, conos, cilindros)
    }

    public Tipo tipo = Tipo.ESFERA;

    /** Representación unificada como cuádrica en coordenadas homogéneas. */
    public Cuadrica geometria = new Cuadrica();

    /** Índice de refracción del medio interior (n2 al refractar hacia dentro). */
    public double indiceInterno = 1.5;

    /** Índice de refracción del medio exterior (n1 al incidir desde fuera). */
    public double indiceExterno = 1.0;

    /** Radio de apertura útil de la superficie (para clipping). */
    public double radioApertura = 10.0;

    /**
     * Intersección rayo-superficie: resuelve a·t² + b·t + c = 0 y devuelve
     * la raíz positiva más pequeña (t > ε).
     *
     * @return la distancia t del impacto, o {@code Double.NaN} si no hay impacto válido
     */
    public double intersectar(RayoOptico rayo) {
        // TODO(S1/T1.3)
        throw new UnsupportedOperationException("TODO(S1/T1.3)");
    }

    /** Normal unitaria en un punto de impacto (orientada hacia el rayo incidente). */
    public double[] normalEn(double[] puntoImpacto, double[] direccionIncidente) {
        // TODO(S1/T1.3)
        throw new UnsupportedOperationException("TODO(S1/T1.3)");
    }

    /** Verificación punto-en-círculo: ¿pertenece el impacto a la apertura útil? */
    public boolean puntoEnApertura(double[] puntoImpacto) {
        // TODO(S1/T1.3)
        throw new UnsupportedOperationException("TODO(S1/T1.3)");
    }
}
