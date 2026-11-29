package edu.graficacion.optica.optics;

import edu.graficacion.optica.core.Cuaternio;
import edu.graficacion.optica.core.RayoOptico;

/**
 * Descriptor de un elemento óptico sobre el banco.
 * Posicionamiento mediante transformación afín (traslación + rotación por cuaternio),
 * de modo que se puedan crear sistemas deliberadamente desalineados (coma, astigmatismo).
 *
 * <p>Temas: 3.4, 3.6, 3.11 · HU-2 · Sprint 2 · Tareas T2.1, T2.3</p>
 */
public class ElementoOptico {

    /** Tipo de elemento que el usuario puede colocar sobre el banco óptico. */
    public enum Tipo {
        LENTE,     ///< Par de superficies esféricas separadas por un grosor (índice n)
        ESPEJO,    ///< Superficie reflectante (reflexión especular)
        DIAFRAGMA, ///< Disco con orificio circular central (recorte punto-en-círculo)
        FUENTE     ///< Emisor de haces (puntuales, paralelos, marginales y principales)
    }

    public Tipo tipo = Tipo.LENTE;

    /** Posición en el banco óptico (mm). El eje óptico del banco es +X. */
    public double[] posicion = {0.0, 0.0, 0.0};

    /** Orientación del elemento (cuaternio, tema 3.8). */
    public Cuaternio orientacion = new Cuaternio();

    /** Lente: superficies delantera y trasera. Espejo/diafragma: superficie única. */
    public SuperficieOptica superficieDelantera = new SuperficieOptica();
    public SuperficieOptica superficieTrasera = new SuperficieOptica();

    /** Lente: grosor entre vértices (mm). */
    public double grosor = 4.0;

    /** Lente: distancia focal nominal (mm). */
    public double distanciaFocal = 100.0;

    /** Diafragma: radio del orificio central (mm). */
    public double radioOrificio = 5.0;

    /** Diafragma: radio exterior del disco (mm). */
    public double radioExterior = 15.0;

    /** Fuente: número de rayos del haz (p. ej. 16 marginales + 1 principal). */
    public int numRayos = 17;

    // ---------- Verificaciones geométricas (tema 3.11) ----------

    /**
     * Punto-en-círculo para diafragmas: ¿atraviesa el rayo el orificio?
     * El impacto debe estar a menos de {@code radioOrificio} del centro del diafragma.
     */
    public boolean rayoAtraviesaOrificio(double[] puntoImpacto) {
        double dx = puntoImpacto[0] - posicion[0];
        double dy = puntoImpacto[1] - posicion[1];
        double dz = puntoImpacto[2] - posicion[2];
        return Math.sqrt(dx * dx + dy * dy + dz * dz) <= radioOrificio;
    }

    /** Clipping: ¿puede contribuir este rayo al sensor o al elemento? */
    public boolean rayoContribuye(RayoOptico rayo) {
        // TODO(S2/T2.3)
        throw new UnsupportedOperationException("TODO(S2/T2.3)");
    }
}
