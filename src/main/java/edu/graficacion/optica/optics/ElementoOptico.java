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
     * (criterio de aceptación de T2.1). El radio se calcula con la fórmula del
     * fabricante para lente gruesa simétrica (R1 = R, R2 = −R), de modo que la
     * lente real tenga exactamente la distancia focal pedida:
     * <pre>
     *   1/R = [n − √(n² − n·t/f)] / ((n−1)·t)      (límite t → 0: R = 2·(n−1)·f)
     * </pre>
     * que despejada sin cancelación numérica da R = (n−1)·(n + √(n² − n·t/f))·f / n.
     * Así el modo «real» solo se aparta del paraxial por aberraciones, no por
     * una diferencia de potencia.
     */
    public static ElementoOptico crearLente(double x, double distanciaFocal, double radioApertura,
                                            double indice, double grosor) {
        double radicando = indice * indice - indice * grosor / distanciaFocal;
        double r = radicando > 0.0
                ? (indice - 1.0) * (indice + Math.sqrt(radicando)) * distanciaFocal / indice
                : 2.0 * (indice - 1.0) * distanciaFocal; // fallback delgado si no hay solución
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

    // ---------- Modelo paraxial ideal vs. óptica real (T3.3) ----------

    /**
     * ¿Es una lente completa (par de superficies) y no una superficie óptica suelta?
     * Las lentes completas se aproximan como lente delgada en el modo «paraxial
     * ideal»; las superficies sueltas (esferas, semiespacios) siempre se trazan
     * por refracción real (ley de Snell).
     */
    public boolean esLenteCompleta() {
        return tipo == Tipo.LENTE
                && superficieDelantera != null && superficieTrasera != null
                && superficieDelantera != superficieTrasera;
    }

    /**
     * Plano medio de la lente (x = posición): superficie de apoyo del modelo
     * paraxial ideal, en el que la lente completa desvía cada rayo como lente
     * delgada de foco {@code distanciaFocal} en su plano central.
     */
    public SuperficieOptica superficiePlanoMedio() {
        SuperficieOptica s = new SuperficieOptica();
        s.tipo = SuperficieOptica.Tipo.PLANO;
        s.geometria = Cuadrica.plano(posicion[0], posicion[1], posicion[2], -1.0, 0.0, 0.0);
        s.indiceExterno = 1.0;
        s.indiceInterno = 1.0;
        s.radioApertura = superficieDelantera != null ? superficieDelantera.radioApertura : 10.0;
        s.centroApertura = posicion.clone();
        return s;
    }

    // ---------- Orientación con cuaternios (T3.6) ----------

    /**
     * Interpola la orientación del elemento hacia {@code destino} con slerp
     * (camino corto, sin gimbal lock): alfa = 0 conserva la orientación actual,
     * alfa = 1 alcanza {@code destino}.
     */
    public void interpolarOrientacion(Cuaternio destino, double alfa) {
        orientacion = Cuaternio.slerp(orientacion, destino, alfa);
    }

    /** Orienta el eje óptico local (+X) del elemento hacia una dirección (cuaternios). */
    public void orientarHacia(double dx, double dy, double dz) {
        orientacion = Cuaternio.orientarHacia(dx, dy, dz);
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
