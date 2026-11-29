package edu.graficacion.optica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.graficacion.optica.analysis.MedicionesOpticas;
import edu.graficacion.optica.core.Cuadrica;
import edu.graficacion.optica.core.PuntoHomogeneo;
import edu.graficacion.optica.core.RayoOptico;
import edu.graficacion.optica.optics.BancoOptico;
import edu.graficacion.optica.optics.ElementoOptico;
import edu.graficacion.optica.optics.MotorTrazado;
import edu.graficacion.optica.optics.SegmentoTrazado;
import edu.graficacion.optica.optics.SuperficieOptica;
import edu.graficacion.optica.ui.PlanoFocal2D;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de los modos conmutables «paraxial ideal» vs. «real» (T3.3):
 * en el modo ideal las lentes completas se comportan como lente delgada en su
 * plano medio (coinciden con las matrices ABCD); en el modo real la refracción
 * de Snell en las superficies esféricas produce aberración (mayor mancha y
 * error relativo respecto al modelo paraxial).
 */
class ModosParaxialTest {

    /** Lente gruesa (completa) de f = 100 mm con objeto a s = 200 mm. */
    private static BancoOptico bancoLenteGruesa() {
        BancoOptico banco = new BancoOptico();
        banco.agregar(ElementoOptico.crearFuentePuntual(-200.0, 17, 4.0, 200.0));
        banco.agregar(ElementoOptico.crearLente(0.0, 100.0, 12.0, 1.5, 4.0));
        return banco;
    }

    private static double radioMancha(BancoOptico banco) {
        List<SegmentoTrazado> segmentos = banco.trazar();
        MedicionesOpticas med = MedicionesOpticas.calcular(banco);
        PlanoFocal2D plano = new PlanoFocal2D();
        plano.planoX = med.posicionImagen;
        List<PlanoFocal2D.Cruce> cruces = plano.generar(segmentos);
        double centroY = 0.0, centroZ = 0.0;
        for (PlanoFocal2D.Cruce c : cruces) {
            centroY += c.y;
            centroZ += c.z;
        }
        centroY /= cruces.size();
        centroZ /= cruces.size();
        double radio = 0.0;
        for (PlanoFocal2D.Cruce c : cruces) {
            radio = Math.max(radio, Math.hypot(c.y - centroY, c.z - centroZ));
        }
        return radio;
    }

    // ---------- T3.3: paraxial ideal ----------

    @Test
    @DisplayName("Modo paraxial ideal: el trazado de la lente completa coincide con las matrices ABCD")
    void idealCoincideConABCD() {
        BancoOptico banco = bancoLenteGruesa();
        banco.motor.config.modoParaxialIdeal = true;
        MedicionesOpticas med = MedicionesOpticas.calcular(banco);

        assertEquals(200.0, med.distanciaImagenParaxial, 1.0e-6); // 1/s + 1/s' = 1/f con s = 200, f = 100
        assertEquals(200.0, med.distanciaImagen, 1.0e-6);
        assertEquals(-1.0, med.aumentoLateral, 1.0e-6);
        assertEquals(0.0, med.errorRelativo(), 1.0e-9);
    }

    // ---------- T3.3: óptica real ----------

    @Test
    @DisplayName("Modo real: la aberración esférica separa el trazado del modelo paraxial")
    void realPresentaAberracion() {
        BancoOptico banco = bancoLenteGruesa();
        banco.motor.config.modoParaxialIdeal = false;
        MedicionesOpticas med = MedicionesOpticas.calcular(banco);

        assertTrue(Double.isFinite(med.distanciaImagen), "el trazado real no produce NaN");
        assertTrue(med.errorRelativo() > 1.0e-5,
                "la distancia medida se aparta del valor paraxial (aberración esférica)");
        assertEquals(200.0, med.distanciaImagenParaxial, 1.0e-6); // el valor paraxial no cambia
    }

    @Test
    @DisplayName("El modo real deja más mancha en el plano focal que el modo paraxial ideal")
    void realDejaMasManchaQueIdeal() {
        BancoOptico banco = BancoOptico.presetMicroscopio();
        banco.motor.config.modoParaxialIdeal = true;
        double manchaIdeal = radioMancha(banco);

        banco.motor.config.modoParaxialIdeal = false;
        double manchaReal = radioMancha(banco);

        assertTrue(manchaIdeal < 1.0e-6, "en modo ideal los rayos de un punto convergen exactamente");
        assertTrue(manchaReal > manchaIdeal + 1.0e-3,
                "el modo real muestra más mancha (aberraciones) que el paraxial ideal");
    }

    // ---------- Regresión: las superficies sueltas no se aproximan como lente ----------

    @Test
    @DisplayName("Una superficie suelta (esfera de vidrio) se traza por Snell incluso en modo ideal")
    void superficieSueltaSiempreRefracta() {
        ElementoOptico esfera = new ElementoOptico();
        esfera.tipo = ElementoOptico.Tipo.LENTE;
        esfera.posicion = new double[]{0.0, 0.0, 0.0};
        esfera.superficieDelantera = new SuperficieOptica();
        esfera.superficieDelantera.tipo = SuperficieOptica.Tipo.ESFERA;
        esfera.superficieDelantera.geometria = Cuadrica.esfera(0.0, 0.0, 0.0, 2.0);
        esfera.superficieDelantera.indiceExterno = 1.0;
        esfera.superficieDelantera.indiceInterno = 1.5;
        esfera.superficieTrasera = esfera.superficieDelantera;
        assertFalse(esfera.esLenteCompleta(), "una sola superficie no es una lente completa");

        MotorTrazado motor = new MotorTrazado(); // modoParaxialIdeal = true por defecto
        RayoOptico r = new RayoOptico();
        r.origen = PuntoHomogeneo.desdeCartesiano(-5.0, 0.0, 0.0);
        r.direccion = new double[]{1.0, 0.0, 0.0};
        List<SegmentoTrazado> salida = new ArrayList<>();
        motor.trazarRayo(r, List.of(esfera), salida);

        assertEquals(3.0, salida.get(0).longitud, 1.0e-6); // impacto en la superficie esférica (x = −2)
        assertEquals(SegmentoTrazado.Tipo.REFRACTADO, salida.get(1).tipo);
    }

    @Test
    @DisplayName("Una lente completa (dos superficies) sí se aproxima como delgada en modo ideal")
    void lenteCompletaSeAproximaComoDelgada() {
        ElementoOptico lente = ElementoOptico.crearLente(0.0, 100.0, 12.0, 1.5, 4.0);
        assertTrue(lente.esLenteCompleta());

        // En modo ideal el rayo se desvía en el plano medio (x = 0), no en las superficies
        MotorTrazado motor = new MotorTrazado();
        RayoOptico r = new RayoOptico();
        r.origen = PuntoHomogeneo.desdeCartesiano(-5.0, 2.0, 0.0);
        r.direccion = new double[]{1.0, 0.0, 0.0};
        List<SegmentoTrazado> salida = new ArrayList<>();
        motor.trazarRayo(r, List.of(lente), salida);

        assertEquals(5.0, salida.get(0).longitud, 1.0e-6); // llega al plano medio de la lente
        double pendiente = salida.get(1).rayo.direccion[1] / salida.get(1).rayo.direccion[0];
        assertEquals(-2.0 / 100.0, pendiente, 1.0e-9); // m' = m − y/f = 0 − 2/100
    }
}
