package edu.graficacion.optica.optics;

import edu.graficacion.optica.core.Cuadrica;
import edu.graficacion.optica.core.Cuaternio;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelo del banco óptico virtual: mantiene los elementos colocados por el
 * usuario, permite alta/baja/selección y recalcula el trazado en tiempo real.
 * La UI (JavaFX) solo invoca este modelo; toda la lógica vive aquí y es
 * verificable con JUnit.
 *
 * <p>HU-2 · Sprint 2 · Tareas T2.1, T2.2, T2.5</p>
 */
public class BancoOptico {

    /** Elementos colocados sobre el banco. */
    public List<ElementoOptico> elementos = new ArrayList<>();

    /** Elemento seleccionado para edición (gizmos y panel de propiedades). */
    public ElementoOptico seleccionado = null;

    /** Motor de trazado compartido (configuración del sistema). */
    public MotorTrazado motor = new MotorTrazado();

    // ---------- Alta y baja de elementos (criterio T2.2) ----------

    public void agregar(ElementoOptico e) {
        elementos.add(e);
        seleccionado = e;
    }

    public void eliminar(ElementoOptico e) {
        elementos.remove(e);
        if (seleccionado == e) {
            seleccionado = null;
        }
    }

    public void seleccionar(ElementoOptico e) {
        seleccionado = e;
    }

    // ---------- Trazado en tiempo real ----------

    /** Recalcula el trazado completo de todas las fuentes del banco. */
    public List<SegmentoTrazado> trazar() {
        List<SegmentoTrazado> salida = new ArrayList<>();
        for (ElementoOptico e : elementos) {
            if (e.tipo == ElementoOptico.Tipo.FUENTE) {
                motor.trazarHaz(e, elementos, salida);
            }
        }
        return salida;
    }

    /**
     * Ajusta la apertura del sistema (fuente y lentes) para observar la
     * variación de las aberraciones con la abertura (T4.6): menos apertura
     * ⇒ menos rayos marginales ⇒ mancha más pequeña.
     */
    public void ajustarApertura(double radioApertura) {
        for (ElementoOptico e : elementos) {
            if (e.tipo == ElementoOptico.Tipo.FUENTE
                    || e.tipo == ElementoOptico.Tipo.LENTE
                    || e.tipo == ElementoOptico.Tipo.LENTE_DELGADA) {
                e.superficieDelantera.radioApertura = radioApertura;
                if (e.superficieTrasera != null && e.superficieTrasera != e.superficieDelantera) {
                    e.superficieTrasera.radioApertura = radioApertura;
                }
            }
        }
    }

    // ---------- Presets (T2.5) ----------

    /**
     * Preset «lente delgada + objeto» (T2.5): objeto de 5 mm de altura a s = 150 mm
     * de una lente delgada de f = 100 mm. Verificación: 1/f = 1/s + 1/s' → s' = 300 mm.
     */
    public static BancoOptico presetLenteDelgada() {
        BancoOptico banco = new BancoOptico();
        banco.agregar(ElementoOptico.crearFuentePuntual(-150.0, 9, 5.0, 150.0));
        banco.agregar(ElementoOptico.crearLenteDelgada(0.0, 100.0, 20.0));
        return banco;
    }

    /**
     * Preset «microscopio compuesto de 3 lentes» (T3.1): objetivo + lente
     * intermedia + ocular sobre el eje óptico. Verificación paraxial
     * (1/s + 1/s' = 1/f por etapa, objeto en x = 0):
     * <pre>
     *   Objetivo   f = 10 mm en x =  14  → s = 14, s' = 35.0, m = −2.5  (imagen en x =  49)
     *   Intermedia f = 20 mm en x =  77  → s = 28, s' = 70.0, m = −2.5  (imagen en x = 147)
     *   Ocular     f = 25 mm en x = 182  → s = 35, s' = 87.5, m = −2.5  (imagen en x = 269.5)
     * </pre>
     * Aumento total m = (−2.5)³ = <b>−15.625×</b> (imagen final real e invertida
     * a 87.5 mm del ocular). El aumento total coincide con
     * M_objetivo × M_ocular (grupo lente intermedia + ocular).
     */
    public static BancoOptico presetMicroscopio() {
        BancoOptico banco = new BancoOptico();
        // Objeto: punto luminoso en x = 0 cuyo cono cubre la apertura del objetivo (±2 mm en x = 14)
        banco.agregar(ElementoOptico.crearFuentePuntual(0.0, 17, 2.0, 14.0));
        banco.agregar(ElementoOptico.crearLente(14.0, 10.0, 3.0, 1.5, 3.0));   // objetivo
        banco.agregar(ElementoOptico.crearLente(77.0, 20.0, 4.0, 1.5, 3.0));   // lente intermedia
        banco.agregar(ElementoOptico.crearLente(182.0, 25.0, 5.0, 1.5, 4.0));  // ocular
        return banco;
    }

    /** Escena de prueba del Sprint 1 (esfera de vidrio + plano inclinado + espejo). */
    public static BancoOptico escenaPruebaS1() {
        BancoOptico banco = new BancoOptico();

        // 1) Esfera de vidrio: centro (0,0,0), radio 12 mm, n = 1.5
        ElementoOptico esfera = new ElementoOptico();
        esfera.tipo = ElementoOptico.Tipo.LENTE;
        esfera.posicion = new double[]{0.0, 0.0, 0.0};
        esfera.orientacion = new Cuaternio();
        esfera.superficieDelantera = new SuperficieOptica();
        esfera.superficieDelantera.tipo = SuperficieOptica.Tipo.ESFERA;
        esfera.superficieDelantera.geometria = Cuadrica.esfera(0.0, 0.0, 0.0, 12.0);
        esfera.superficieDelantera.indiceExterno = 1.0;
        esfera.superficieDelantera.indiceInterno = 1.5;
        esfera.superficieDelantera.radioApertura = 12.0;
        esfera.superficieTrasera = esfera.superficieDelantera;
        banco.elementos.add(esfera);

        // 2) Plano de vidrio inclinado en x = 35 (normal exterior (-1, 0.5, 0))
        ElementoOptico plano = new ElementoOptico();
        plano.tipo = ElementoOptico.Tipo.LENTE;
        plano.posicion = new double[]{35.0, 0.0, 0.0};
        plano.superficieDelantera = new SuperficieOptica();
        plano.superficieDelantera.tipo = SuperficieOptica.Tipo.PLANO;
        plano.superficieDelantera.geometria = Cuadrica.plano(35.0, 0.0, 0.0, -1.0, 0.5, 0.0);
        plano.superficieDelantera.indiceExterno = 1.0;
        plano.superficieDelantera.indiceInterno = 1.5;
        plano.superficieDelantera.radioApertura = 40.0;
        plano.superficieDelantera.centroApertura = new double[]{35.0, 0.0, 0.0};
        plano.superficieTrasera = plano.superficieDelantera;
        banco.elementos.add(plano);

        // 3) Espejo plano vertical en x = 60 (normal exterior (-1, 0, 0))
        ElementoOptico espejo = ElementoOptico.crearEspejo(60.0, 40.0);
        banco.elementos.add(espejo);

        // 4) Fuente: haz paralelo de 11 rayos, alturas de −10 a +10 mm
        banco.elementos.add(ElementoOptico.crearFuente(-60.0, 11, 10.0));
        return banco;
    }
}
