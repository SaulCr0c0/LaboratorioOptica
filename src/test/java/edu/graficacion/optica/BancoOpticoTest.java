package edu.graficacion.optica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.graficacion.optica.core.RayoOptico;
import edu.graficacion.optica.core.PuntoHomogeneo;
import edu.graficacion.optica.optics.BancoOptico;
import edu.graficacion.optica.optics.ElementoOptico;
import edu.graficacion.optica.optics.MotorTrazado;
import edu.graficacion.optica.optics.SegmentoTrazado;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas del banco óptico interactivo (T2.1, T2.2, T2.5) y de las
 * verificaciones del frustum del sensor (T2.3): CRUD de elementos, preset
 * «lente delgada + objeto» con verificación de 1/f = 1/s + 1/s', rayos
 * principales, culling y clipping.
 */
class BancoOpticoTest {

    private static final double DELTA = 1.0e-3;

    // ---------- T2.1/T2.2: alta y baja de elementos ----------

    @Test
    @DisplayName("Se pueden crear los 4 tipos de elemento y darlos de baja")
    void altaYBajaDeElementos() {
        BancoOptico banco = new BancoOptico();
        banco.agregar(ElementoOptico.crearLente(0, 100, 15, 1.5, 4));
        banco.agregar(ElementoOptico.crearEspejo(50, 20));
        banco.agregar(ElementoOptico.crearDiafragma(25, 5, 15));
        banco.agregar(ElementoOptico.crearFuente(-50, 17, 10));
        assertEquals(4, banco.elementos.size());
        assertNotNull(banco.seleccionado);

        banco.eliminar(banco.seleccionado);
        assertEquals(3, banco.elementos.size());
    }

    @Test
    @DisplayName("La lente se modela como par de superficies esféricas + grosor + índice n (criterio T2.1)")
    void lenteConDosSuperficies() {
        ElementoOptico lente = ElementoOptico.crearLente(0, 100, 15, 1.5, 4);
        assertEquals(ElementoOptico.Tipo.LENTE, lente.tipo);
        assertEquals(1.5, lente.superficieDelantera.indiceInterno, 1.0e-9);
        assertEquals(1.5, lente.superficieTrasera.indiceInterno, 1.0e-9);
        assertEquals(4.0, lente.grosor, 1.0e-9);
        // Las superficies esféricas pasan por sus vértices
        assertEquals(0.0, lente.superficieDelantera.geometria.evaluar(
                new PuntoHomogeneo(-2.0, 0, 0, 1)), 1.0e-6); // vértice delantero en x = −grosor/2
    }

    // ---------- T2.5: preset «lente delgada + objeto» ----------

    @Test
    @DisplayName("El preset «lente delgada + objeto» cumple 1/f = 1/s + 1/s' con s' = 300 mm")
    void presetLenteDelgadaCumpleLaEcuacionDeLaLente() {
        BancoOptico banco = BancoOptico.presetLenteDelgada();
        List<SegmentoTrazado> segmentos = banco.trazar();

        // Dos rayos refractados de alturas distintas deben cruzar el eje en s' = 300
        List<SegmentoTrazado> refractados = segmentos.stream()
                .filter(s -> s.tipo == SegmentoTrazado.Tipo.REFRACTADO)
                .filter(s -> Math.abs(s.rayo.origen.aCartesiano()[1]) > 1.0e-6) // evita el principal
                .toList();
        assertTrue(refractados.size() >= 2, "hay rayos refractados de alturas distintas");

        for (SegmentoTrazado s : refractados) {
            double[] o = s.rayo.origen.aCartesiano();
            double[] d = s.rayo.direccion;
            double xCruce = o[0] - o[1] * (d[0] / d[1]); // cruce con y = 0
            assertEquals(300.0, xCruce, DELTA, "1/f = 1/s + 1/s' con f=100, s=150 → s'=300");
        }
    }

    @Test
    @DisplayName("El rayo principal atraviesa el centro de la lente sin desviarse (criterio T2.4)")
    void rayoPrincipalSinDesviarse() {
        BancoOptico banco = BancoOptico.presetLenteDelgada();
        List<SegmentoTrazado> segmentos = banco.trazar();

        SegmentoTrazado incidente = null, refractado = null;
        for (SegmentoTrazado s : segmentos) {
            if (s.rayo.clase != RayoOptico.Clase.PRINCIPAL) {
                continue;
            }
            if (s.tipo == SegmentoTrazado.Tipo.INCIDENTE) {
                incidente = s;
            } else if (s.tipo == SegmentoTrazado.Tipo.REFRACTADO) {
                refractado = s;
            }
        }
        assertNotNull(incidente, "existe tramo principal incidente");
        assertNotNull(refractado, "existe tramo principal refractado");
        assertEquals(incidente.rayo.direccion[1], refractado.rayo.direccion[1], 1.0e-9);
    }

    @Test
    @DisplayName("El haz incluye rayos marginales (borde de la apertura)")
    void rayosMarginales() {
        List<SegmentoTrazado> segmentos = BancoOptico.presetLenteDelgada().trazar();
        boolean marginal = segmentos.stream()
                .anyMatch(s -> s.rayo.clase == RayoOptico.Clase.MARGINAL);
        assertTrue(marginal);
    }

    // ---------- T2.3: culling y clipping por el frustum del sensor ----------

    @Test
    @DisplayName("Culling: un rayo que no alcanza el frustum del sensor no es contribuyente")
    void cullingDeRayosNoContribuyentes() {
        MotorTrazado motor = new MotorTrazado();
        motor.config.sensorPosicion = new double[]{200, 0, 0};
        motor.config.sensorRadio = 20;

        RayoOptico haciaSensor = new RayoOptico();
        haciaSensor.origen = PuntoHomogeneo.desdeCartesiano(0, 0, 0);
        haciaSensor.direccion = new double[]{1, 0, 0};
        assertTrue(motor.esContribuyente(haciaSensor, List.of()));

        RayoOptico enOtraDireccion = new RayoOptico();
        enOtraDireccion.origen = PuntoHomogeneo.desdeCartesiano(0, 0, 0);
        enOtraDireccion.direccion = new double[]{-1, 0, 0};
        assertFalse(motor.esContribuyente(enOtraDireccion, List.of()));
    }

    @Test
    @DisplayName("Clipping: el tramo abierto termina exactamente en el frustum del sensor")
    void clippingAlFrustumDelSensor() {
        MotorTrazado motor = new MotorTrazado();
        motor.config.sensorPosicion = new double[]{200, 0, 0};
        motor.config.sensorRadio = 20;

        RayoOptico r = new RayoOptico();
        r.origen = PuntoHomogeneo.desdeCartesiano(0, 0, 0);
        r.direccion = new double[]{1, 0, 0};
        List<SegmentoTrazado> salida = new ArrayList<>();
        motor.trazarRayo(r, List.of(), salida);

        assertEquals(1, salida.size());
        assertEquals(180.0, salida.get(0).longitud, DELTA); // 200 − 20 = superficie de la esfera
    }

    @Test
    @DisplayName("Un rayo que se aleja del sensor se descarta (sin tramos)")
    void rayoDescartadoPorCulling() {
        MotorTrazado motor = new MotorTrazado();
        motor.config.sensorPosicion = new double[]{200, 0, 0};
        motor.config.sensorRadio = 20;

        RayoOptico r = new RayoOptico();
        r.origen = PuntoHomogeneo.desdeCartesiano(0, 0, 0);
        r.direccion = new double[]{-1, 0, 0};
        List<SegmentoTrazado> salida = new ArrayList<>();
        motor.trazarRayo(r, List.of(), salida);
        assertTrue(salida.isEmpty());
    }
}
