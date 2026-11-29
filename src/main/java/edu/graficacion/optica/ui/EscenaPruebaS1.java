package edu.graficacion.optica.ui;

import edu.graficacion.optica.core.Cuadrica;
import edu.graficacion.optica.core.Cuaternio;
import edu.graficacion.optica.optics.ElementoOptico;
import edu.graficacion.optica.optics.MotorTrazado;
import edu.graficacion.optica.optics.SegmentoTrazado;
import edu.graficacion.optica.optics.SuperficieOptica;
import java.util.ArrayList;
import java.util.List;

/**
 * Escena de prueba del Sprint 1 (HU-1, T1.5): un haz paralelo ilumina una
 * esfera de vidrio (n = 1.5), un plano de vidrio inclinado y un espejo plano.
 * Se ven haces <b>incidentes</b> (rojo), <b>refractados</b> (verde) y
 * <b>reflejados</b> (azul), incluida reflexión interna total en la esfera.
 *
 * <p>La escena es 100 % Java (sin UI), por lo que es verificable con JUnit.</p>
 */
public final class EscenaPruebaS1 {

    private EscenaPruebaS1() {
    }

    /** Banco óptico de la escena de prueba: esfera de vidrio, plano de vidrio y espejo. */
    public static List<ElementoOptico> construirSistema() {
        List<ElementoOptico> sistema = new ArrayList<>();

        // 1) Esfera de vidrio: centro (0,0,0), radio 12 mm, n = 1.5
        //    (las dos superficies de la "lente" son la misma esfera: el motor
        //     distingue entrada/salida por la orientación de la normal)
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
        sistema.add(esfera);

        // 2) Plano de vidrio inclinado en x = 35 (normal exterior (-1, 0.5, 0)),
        //    vidrio (n = 1.5) en el lado interior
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
        sistema.add(plano);

        // 3) Espejo plano vertical en x = 60 (normal exterior (-1, 0, 0))
        ElementoOptico espejo = new ElementoOptico();
        espejo.tipo = ElementoOptico.Tipo.ESPEJO;
        espejo.posicion = new double[]{60.0, 0.0, 0.0};
        espejo.superficieDelantera = new SuperficieOptica();
        espejo.superficieDelantera.tipo = SuperficieOptica.Tipo.PLANO;
        espejo.superficieDelantera.geometria = Cuadrica.plano(60.0, 0.0, 0.0, -1.0, 0.0, 0.0);
        espejo.superficieDelantera.radioApertura = 40.0;
        espejo.superficieDelantera.centroApertura = new double[]{60.0, 0.0, 0.0};
        sistema.add(espejo);

        return sistema;
    }

    /** Fuente del haz paralelo: 11 rayos a lo largo de +X, alturas de −10 a +10 mm. */
    public static ElementoOptico construirFuente() {
        ElementoOptico fuente = new ElementoOptico();
        fuente.tipo = ElementoOptico.Tipo.FUENTE;
        fuente.posicion = new double[]{-60.0, 0.0, 0.0};
        fuente.orientacion = new Cuaternio();
        fuente.numRayos = 11;
        fuente.superficieDelantera.radioApertura = 10.0;
        return fuente;
    }

    /** Traza la escena completa y devuelve los segmentos clasificados por tipo. */
    public static List<SegmentoTrazado> trazar() {
        MotorTrazado motor = new MotorTrazado();
        List<SegmentoTrazado> salida = new ArrayList<>();
        motor.trazarHaz(construirFuente(), construirSistema(), salida);
        return salida;
    }
}
