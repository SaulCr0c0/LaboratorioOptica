package edu.graficacion.optica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.graficacion.optica.core.Cuadrica;
import edu.graficacion.optica.core.PuntoHomogeneo;
import edu.graficacion.optica.core.RayoOptico;
import edu.graficacion.optica.optics.ElementoOptico;
import edu.graficacion.optica.optics.MotorTrazado;
import edu.graficacion.optica.optics.SegmentoTrazado;
import edu.graficacion.optica.optics.SuperficieOptica;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas del motor de trazado (T1.4 y T1.5): segmentos clasificados
 * (incidente/refractado/reflejado), reflexión interna total, espejos y
 * recorte por diafragmas (punto-en-círculo).
 */
class MotorTrazadoTest {

    private static RayoOptico rayo(double ox, double oy, double oz, double dx, double dy, double dz) {
        RayoOptico r = new RayoOptico();
        r.origen = PuntoHomogeneo.desdeCartesiano(ox, oy, oz);
        r.direccion = new double[]{dx, dy, dz};
        return r;
    }

    private static ElementoOptico esferaDeVidrio(double cx, double cy, double cz, double radio) {
        ElementoOptico e = new ElementoOptico();
        e.tipo = ElementoOptico.Tipo.LENTE;
        e.posicion = new double[]{cx, cy, cz};
        e.superficieDelantera = new SuperficieOptica();
        e.superficieDelantera.tipo = SuperficieOptica.Tipo.ESFERA;
        e.superficieDelantera.geometria = Cuadrica.esfera(cx, cy, cz, radio);
        e.superficieDelantera.indiceExterno = 1.0;
        e.superficieDelantera.indiceInterno = 1.5;
        e.superficieTrasera = e.superficieDelantera;
        return e;
    }

    /** Semiespacio de vidrio (n = 1.5) para x ≥ px, con normal exterior (-1, 0, 0). */
    private static ElementoOptico semiespacioDeVidrio(double px) {
        ElementoOptico e = new ElementoOptico();
        e.tipo = ElementoOptico.Tipo.LENTE;
        e.posicion = new double[]{px, 0, 0};
        e.superficieDelantera = new SuperficieOptica();
        e.superficieDelantera.tipo = SuperficieOptica.Tipo.PLANO;
        e.superficieDelantera.geometria = Cuadrica.plano(px, 0, 0, -1, 0, 0);
        e.superficieDelantera.indiceExterno = 1.0;
        e.superficieDelantera.indiceInterno = 1.5;
        e.superficieTrasera = e.superficieDelantera;
        return e;
    }

    private static ElementoOptico espejoEn(double px) {
        ElementoOptico e = new ElementoOptico();
        e.tipo = ElementoOptico.Tipo.ESPEJO;
        e.posicion = new double[]{px, 0, 0};
        e.superficieDelantera = new SuperficieOptica();
        e.superficieDelantera.tipo = SuperficieOptica.Tipo.PLANO;
        e.superficieDelantera.geometria = Cuadrica.plano(px, 0, 0, -1, 0, 0);
        return e;
    }

    private static ElementoOptico diafragmaEn(double px, double radioOrificio) {
        ElementoOptico e = new ElementoOptico();
        e.tipo = ElementoOptico.Tipo.DIAFRAGMA;
        e.posicion = new double[]{px, 0, 0};
        e.radioOrificio = radioOrificio;
        e.superficieDelantera = new SuperficieOptica();
        e.superficieDelantera.tipo = SuperficieOptica.Tipo.PLANO;
        e.superficieDelantera.geometria = Cuadrica.plano(px, 0, 0, -1, 0, 0);
        return e;
    }

    @Test
    @DisplayName("Un rayo sobre esfera de vidrio produce tramos incidente y refractados")
    void tramoIncidenteYRefractado() {
        List<ElementoOptico> sistema = List.of(esferaDeVidrio(0, 0, 0, 2));
        List<SegmentoTrazado> salida = new ArrayList<>();
        new MotorTrazado().trazarRayo(rayo(-5, 0, 0, 1, 0, 0), sistema, salida);

        assertTrue(salida.size() >= 2);
        assertEquals(SegmentoTrazado.Tipo.INCIDENTE, salida.get(0).tipo);
        assertEquals(3.0, salida.get(0).longitud, 1.0e-6); // impacto en x = −2
        assertEquals(SegmentoTrazado.Tipo.REFRACTADO, salida.get(1).tipo);
    }

    @Test
    @DisplayName("Un espejo devuelve un tramo reflejado con la dirección correcta")
    void espejoRefleja() {
        List<ElementoOptico> sistema = List.of(espejoEn(0));
        List<SegmentoTrazado> salida = new ArrayList<>();
        new MotorTrazado().trazarRayo(rayo(-5, 0, 0, 1, 0, 0), sistema, salida);

        assertEquals(2, salida.size());
        assertEquals(SegmentoTrazado.Tipo.REFLEJADO, salida.get(1).tipo);
        assertEquals(-1.0, salida.get(1).rayo.direccion[0], 1.0e-9); // vuelve hacia −X
    }

    @Test
    @DisplayName("Superado el ángulo crítico dentro del vidrio: tramo reflejado (RIT)")
    void reflexionInternaTotalEnTrazado() {
        // Rayo dentro del vidrio (x ≥ 0) que viaja hacia la frontera x = 0
        // con incidencia ≈ 73° (> θc ≈ 41.8° para n = 1.5 → aire)
        List<ElementoOptico> sistema = List.of(semiespacioDeVidrio(0));
        double m = Math.sqrt(0.3 * 0.3 + 1.0);
        List<SegmentoTrazado> salida = new ArrayList<>();
        new MotorTrazado().trazarRayo(rayo(2, -2, 0, -0.3 / m, 1.0 / m, 0), sistema, salida);

        assertTrue(salida.size() >= 2);
        assertEquals(SegmentoTrazado.Tipo.INCIDENTE, salida.get(0).tipo);
        assertEquals(SegmentoTrazado.Tipo.REFLEJADO, salida.get(1).tipo);
    }

    @Test
    @DisplayName("El diafragma recorta los rayos que no pasan por el orificio (punto-en-círculo)")
    void diafragmaRecorta() {
        List<ElementoOptico> sistema = List.of(diafragmaEn(0, 1.0));
        List<SegmentoTrazado> salida = new ArrayList<>();
        new MotorTrazado().trazarRayo(rayo(-5, 5, 0, 1, 0, 0), sistema, salida);

        assertEquals(1, salida.size()); // muere justo en el plano del diafragma
        assertEquals(SegmentoTrazado.Tipo.INCIDENTE, salida.get(0).tipo);
    }

    @Test
    @DisplayName("El diafragma deja pasar los rayos que atraviesan el orificio")
    void diafragmaDejaPasar() {
        List<ElementoOptico> sistema = List.of(diafragmaEn(0, 1.0));
        List<SegmentoTrazado> salida = new ArrayList<>();
        new MotorTrazado().trazarRayo(rayo(-5, 0.5, 0, 1, 0, 0), sistema, salida);

        assertEquals(2, salida.size()); // tramo hasta el diafragma + tramo final abierto
    }

    @Test
    @DisplayName("El rayo que muere queda marcado como no vivo (recortado)")
    void rayoRecortadoQuedaMuerto() {
        RayoOptico r = rayo(-5, 5, 0, 1, 0, 0);
        MotorTrazado motor = new MotorTrazado();
        motor.recortarPorDiafragma(r, diafragmaEn(0, 1.0));
        assertFalse(r.vivo);
    }

    @Test
    @DisplayName("El trazado respeta el máximo de rebotes configurado")
    void maximoDeRebotes() {
        MotorTrazado motor = new MotorTrazado();
        motor.config.maxRebotes = 1;
        List<ElementoOptico> sistema = List.of(esferaDeVidrio(0, 0, 0, 2));
        List<SegmentoTrazado> salida = new ArrayList<>();
        motor.trazarRayo(rayo(-5, 1, 0, 1, 0, 0), sistema, salida);
        // Entrada + salida de la esfera = 2 encuentros → con maxRebotes = 1 el tramo
        // final se corta después del primer rebote registrado
        assertTrue(salida.size() <= 3);
    }
}
