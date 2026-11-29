package edu.graficacion.optica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.graficacion.optica.analysis.MapaAberraciones;
import edu.graficacion.optica.analysis.SensorTensor;
import edu.graficacion.optica.optics.BancoOptico;
import edu.graficacion.optica.optics.ElementoOptico;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas del mapa de aberraciones (T4.2) y del slider de apertura (T4.6):
 * dispersión de Cauchy, aberración esférica, cromática, coma, radio de la
 * mancha y mapa de falso color. El modo «paraxial ideal» no tiene mancha y el
 * modo «real» sí (criterio de aceptación de HU-6).
 */
class MapaAberracionesTest {

    private static final double DELTA = 1.0e-9;

    // ---------- Dispersión de Cauchy (aberración cromática) ----------

    @Test
    @DisplayName("Cauchy: n(λ) = A + B/λ² crece al bajar la longitud de onda")
    void cauchyDispersaElIndice() {
        MapaAberraciones.DispersiónCauchy c = new MapaAberraciones.DispersiónCauchy();
        double azul = c.indicePara(450.0);
        double verde = c.indicePara(550.0);
        double roja = c.indicePara(650.0);

        assertEquals(1.4580 + 4200.0 / (550.0 * 550.0), verde, DELTA);
        assertTrue(azul > verde, "el azul refracta más que el verde");
        assertTrue(verde > roja, "el verde refracta más que el rojo");
    }

    @Test
    @DisplayName("Cauchy normalizado: n(550 nm) devuelve exactamente el índice del vidrio")
    void cauchyNormalizadoAlIndiceDelVidrio() {
        MapaAberraciones.DispersiónCauchy c = new MapaAberraciones.DispersiónCauchy();
        assertEquals(1.5, c.indicePara(550.0, 1.5), DELTA);
        assertTrue(c.indicePara(450.0, 1.5) > 1.5, "el vidrio es más denso en azul");
    }

    // ---------- Cálculo de aberraciones (T4.2) ----------

    @Test
    @DisplayName("Modo paraxial ideal: sin aberración esférica, coma ni mancha")
    void idealNoTieneAberraciones() {
        BancoOptico banco = BancoOptico.presetMicroscopio();
        banco.motor.config.modoParaxialIdeal = true;
        MapaAberraciones m = MapaAberraciones.calcular(banco);

        assertEquals(0.0, m.aberracionEsférica, 1.0e-6);
        assertEquals(0.0, m.coma, 1.0e-6);
        assertEquals(0.0, m.radioSpot, 1.0e-6);
        assertTrue(m.aberracionCromatica > 0.0, "la dispersión existe aunque el modelo sea ideal");
    }

    @Test
    @DisplayName("Modo real: hay aberración esférica, coma y mancha (HU-6: más mancha que el ideal)")
    void realTieneAberraciones() {
        BancoOptico banco = BancoOptico.presetMicroscopio();
        banco.motor.config.modoParaxialIdeal = true;
        MapaAberraciones ideal = MapaAberraciones.calcular(banco);

        banco.motor.config.modoParaxialIdeal = false;
        MapaAberraciones real = MapaAberraciones.calcular(banco);

        assertTrue(Math.abs(real.aberracionEsférica) > 1.0e-4, "los marginales no enfocan con los paraxiales");
        assertTrue(real.radioSpot > ideal.radioSpot + 1.0e-3,
                "el modo real deja más mancha que el modo paraxial ideal");
    }

    @Test
    @DisplayName("La aberración cromática separa los focos del azul y el rojo")
    void aberracionCromaticaPositiva() {
        BancoOptico banco = new BancoOptico();
        banco.agregar(ElementoOptico.crearFuentePuntual(-200.0, 9, 4.0, 200.0));
        banco.agregar(ElementoOptico.crearLente(0.0, 100.0, 8.0, 1.5, 3.0));
        MapaAberraciones m = MapaAberraciones.calcular(banco);

        assertTrue(m.aberracionCromatica > 0.01, "los focos del azul y el rojo se separan (mm)");
    }

    @Test
    @DisplayName("Sin fuente o sin lentes no hay aberraciones que calcular")
    void noCalculableSinSistema() {
        assertThrows(IllegalArgumentException.class,
                () -> MapaAberraciones.calcular(new BancoOptico()));
    }

    // ---------- Mapa de falso color ----------

    @Test
    @DisplayName("El falso color va del negro (0) al rojo (1) pasando por azul, cian y amarillo")
    void escalaDeFalsoColor() {
        assertEquals(0x000000, MapaAberraciones.colorFalso(0.0));
        assertEquals(0x0000FF, MapaAberraciones.colorFalso(0.25));
        assertEquals(0x00FFFF, MapaAberraciones.colorFalso(0.5));
        assertEquals(0xFFFF00, MapaAberraciones.colorFalso(0.75));
        assertEquals(0xFF0000, MapaAberraciones.colorFalso(1.0));
    }

    @Test
    @DisplayName("El mapa de falso color del sensor tiene sus dimensiones y colorea por densidad")
    void mapaFalsoColorDelSensor() {
        SensorTensor sensor = new SensorTensor();
        sensor.alto = 8;
        sensor.ancho = 8;
        sensor.reiniciar();
        sensor.radiancia[4][4] = 1.0;

        MapaAberraciones m = new MapaAberraciones();
        int[][] mapa = m.generarMapaFalsoColor(sensor);

        assertEquals(8, mapa.length);
        assertEquals(8, mapa[0].length);
        assertEquals(0xFF0000, mapa[4][4], "el píxel caliente es rojo");
        assertEquals(0x000000, mapa[0][0], "el fondo es negro");
    }

    // ---------- T4.6: apertura y variación de aberraciones ----------

    @Test
    @DisplayName("El slider de apertura cambia la abertura del sistema (T4.6)")
    void ajustarAperturaCambiaElSistema() {
        BancoOptico banco = BancoOptico.presetMicroscopio();
        banco.ajustarApertura(1.0);
        for (ElementoOptico e : banco.elementos) {
            if (e.tipo == ElementoOptico.Tipo.LENTE || e.tipo == ElementoOptico.Tipo.LENTE_DELGADA
                    || e.tipo == ElementoOptico.Tipo.FUENTE) {
                assertEquals(1.0, e.superficieDelantera.radioApertura, DELTA);
            }
        }
    }

    @Test
    @DisplayName("Menos apertura ⇒ menos aberración: la mancha se reduce al cerrar el sistema")
    void menosAperturaMenosMancha() {
        BancoOptico banco = BancoOptico.presetMicroscopio();
        banco.motor.config.modoParaxialIdeal = false;

        banco.ajustarApertura(4.0);
        double manchaAbierta = MapaAberraciones.calcular(banco).radioSpot;
        banco.ajustarApertura(1.0);
        double manchaCerrada = MapaAberraciones.calcular(banco).radioSpot;

        assertTrue(manchaCerrada < manchaAbierta, "la mancha disminuye al cerrar la apertura");
    }
}
