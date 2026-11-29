package edu.graficacion.optica.optics;

import edu.graficacion.optica.core.Cuadrica;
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
        LENTE,         ///< Par de superficies esféricas separadas por un grosor (índice n)
        LENTE_DELGADA, ///< Lente ideal delgada de foco f (modo paraxial ideal, 1/f = 1/s + 1/s')
        ESPEJO,        ///< Superficie reflectante (reflexión especular)
        DIAFRAGMA,     ///< Disco con orificio circular central (recorte punto-en-círculo)
        FUENTE         ///< Emisor de haces (paralelos o puntuales, marginales y principales)
    }

    public Tipo tipo = Tipo.LENTE;

    /** Posición en el banco óptico (mm). El eje óptico del banco es +X. */
    public double[] posicion = {0.0, 0.0, 0.0};

    /** Orientación del elemento (cuaternio, tema 3.8). */
    public Cuaternio orientacion = new Cuaternio();

    /** Lente: superficies delantera y trasera. Espejo/diafragma/lente delgada: superficie única. */
    public SuperficieOptica superficieDelantera = new SuperficieOptica();
    public SuperficieOptica superficieTrasera = new SuperficieOptica();

    /** Lente: grosor entre vértices (mm). */
    public double grosor = 4.0;

    /** Lente/lente delgada: distancia focal (mm). */
    public double distanciaFocal = 100.0;

    /** Diafragma: radio del orificio central (mm). */
    public double radioOrificio = 5.0;

    /** Diafragma: radio exterior del disco (mm). */
    public double radioExterior = 15.0;

    /** Fuente: número de rayos del haz (p. ej. 16 marginales + 1 principal). */
    public int numRayos = 17;

    /** Fuente: true = haz paralelo (colimado); false = punto luminoso que abanica rayos. */
    public boolean colimada = true;

    /** Fuente puntual: distancia (mm) a la que el abanico cubre la apertura completa. */
    public double distanciaReferencia = 100.0;

    // ---------- Fábricas de elementos (T2.1) ----------

    /**
     * Lente biconvexa con las dos superficies esféricas + grosor + índice n
     * (criterio de aceptación de T2.1). Radios por la fórmula del fabricante de
     * lentes simplificada: R = 2·(n−1)·f.
     */
    public static ElementoOptico crearLente(double x, double distanciaFocal, double radioApertura,
                                            double indice, double grosor) {
        double r = 2.0 * (indice - 1.0) * distanciaFocal;
        ElementoOptico e = new ElementoOptico();
        e.tipo = Tipo.LENTE;
        e.posicion = new double[]{x, 0.0, 0.0};
        e.distanciaFocal = distanciaFocal;
        e.grosor = grosor;

        e.superficieDelantera = new SuperficieOptica();
        e.superficieDelantera.tipo = SuperficieOptica.Tipo.ESFERA;
        e.superficieDelantera.geometria = Cuadrica.esfera(x - grosor / 2.0 + r, 0.0, 0.0, r);
        e.superficieDelantera.indiceExterno = 1.0;
        e.superficieDelantera.indiceInterno = indice;
        e.superficieDelantera.radioApertura = radioApertura;
        e.superficieDelantera.centroApertura = new double[]{x, 0.0, 0.0};

        e.superficieTrasera = new SuperficieOptica();
        e.superficieTrasera.tipo = SuperficieOptica.Tipo.ESFERA;
        e.superficieTrasera.geometria = Cuadrica.esfera(x + grosor / 2.0 - r, 0.0, 0.0, r);
        e.superficieTrasera.indiceExterno = 1.0;
        e.superficieTrasera.indiceInterno = indice;
        e.superficieTrasera.radioApertura = radioApertura;
        e.superficieTrasera.centroApertura = new double[]{x, 0.0, 0.0};
        return e;
    }

    /**
     * Lente delgada ideal de foco f (modo paraxial ideal): desvía cada rayo según
     * 1/f = 1/s + 1/s' sin aberraciones. Es la base del preset «lente delgada + objeto».
     */
    public static ElementoOptico crearLenteDelgada(double x, double distanciaFocal, double radioApertura) {
        ElementoOptico e = new ElementoOptico();
        e.tipo = Tipo.LENTE_DELGADA;
        e.posicion = new double[]{x, 0.0, 0.0};
        e.distanciaFocal = distanciaFocal;
        e.superficieDelantera = new SuperficieOptica();
        e.superficieDelantera.tipo = SuperficieOptica.Tipo.PLANO;
        e.superficieDelantera.geometria = Cuadrica.plano(x, 0.0, 0.0, -1.0, 0.0, 0.0);
        e.superficieDelantera.radioApertura = radioApertura;
        e.superficieDelantera.centroApertura = new double[]{x, 0.0, 0.0};
        return e;
    }

    /** Espejo plano vertical (normal hacia −X) de apertura dada. */
    public static ElementoOptico crearEspejo(double x, double radioApertura) {
        ElementoOptico e = new ElementoOptico();
        e.tipo = Tipo.ESPEJO;
        e.posicion = new double[]{x, 0.0, 0.0};
        e.superficieDelantera = new SuperficieOptica();
        e.superficieDelantera.tipo = SuperficieOptica.Tipo.PLANO;
        e.superficieDelantera.geometria = Cuadrica.plano(x, 0.0, 0.0, -1.0, 0.0, 0.0);
        e.superficieDelantera.radioApertura = radioApertura;
        e.superficieDelantera.centroApertura = new double[]{x, 0.0, 0.0};
        return e;
    }

    /** Diafragma con orificio circular central (verificación punto-en-círculo). */
    public static ElementoOptico crearDiafragma(double x, double radioOrificio, double radioExterior) {
        ElementoOptico e = new ElementoOptico();
        e.tipo = Tipo.DIAFRAGMA;
        e.posicion = new double[]{x, 0.0, 0.0};
        e.radioOrificio = radioOrificio;
        e.radioExterior = radioExterior;
        e.superficieDelantera = new SuperficieOptica();
        e.superficieDelantera.tipo = SuperficieOptica.Tipo.PLANO;
        e.superficieDelantera.geometria = Cuadrica.plano(x, 0.0, 0.0, -1.0, 0.0, 0.0);
        e.superficieDelantera.radioApertura = radioExterior;
        e.superficieDelantera.centroApertura = new double[]{x, 0.0, 0.0};
        return e;
    }

    /** Fuente de haz paralelo (colimado) a lo largo de +X. */
    public static ElementoOptico crearFuente(double x, int numRayos, double radioApertura) {
        ElementoOptico e = new ElementoOptico();
        e.tipo = Tipo.FUENTE;
        e.posicion = new double[]{x, 0.0, 0.0};
        e.numRayos = numRayos;
        e.colimada = true;
        e.superficieDelantera.radioApertura = radioApertura;
        return e;
    }

    /**
     * Fuente puntual: un punto luminoso que abanica rayos hacia +X; con
     * {@code distanciaReferencia} = distancia al objeto y {@code radioApertura}
     * = altura del objeto, reproduce exactamente el abanico de un objeto de esa altura.
     */
    public static ElementoOptico crearFuentePuntual(double x, int numRayos, double radioApertura,
                                                    double distanciaReferencia) {
        ElementoOptico e = crearFuente(x, numRayos, radioApertura);
        e.colimada = false;
        e.distanciaReferencia = distanciaReferencia;
        return e;
    }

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
        // TODO(S2/T2.3): se refina con la apertura del elemento
        return rayo.vivo;
    }
}
