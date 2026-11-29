package edu.graficacion.optica.ui;

import edu.graficacion.optica.optics.BancoOptico;
import edu.graficacion.optica.optics.ElementoOptico;
import edu.graficacion.optica.optics.SegmentoTrazado;
import java.util.List;

/**
 * Escena de prueba del Sprint 1 (HU-1, T1.5): un haz paralelo ilumina una
 * esfera de vidrio (n = 1.5), un plano de vidrio inclinado y un espejo plano,
 * produciendo haces <b>incidentes</b> (rojo), <b>refractados</b> (verde) y
 * <b>reflejados</b> (azul), incluida reflexión interna total.
 *
 * <p>Envoltura de compatibilidad: la escena se construye en
 * {@link BancoOptico#escenaPruebaS1()} (modelo del Sprint 2).</p>
 */
public final class EscenaPruebaS1 {

    private EscenaPruebaS1() {
    }

    /** Elementos ópticos de la escena (esfera de vidrio, plano inclinado y espejo). */
    public static List<ElementoOptico> construirSistema() {
        return BancoOptico.escenaPruebaS1().elementos.stream()
                .filter(e -> e.tipo != ElementoOptico.Tipo.FUENTE)
                .toList();
    }

    /** Fuente del haz paralelo: 11 rayos a lo largo de +X, alturas de −10 a +10 mm. */
    public static ElementoOptico construirFuente() {
        return BancoOptico.escenaPruebaS1().elementos.stream()
                .filter(e -> e.tipo == ElementoOptico.Tipo.FUENTE)
                .findFirst()
                .orElseThrow();
    }

    /** Traza la escena completa y devuelve los segmentos clasificados por tipo. */
    public static List<SegmentoTrazado> trazar() {
        return BancoOptico.escenaPruebaS1().trazar();
    }
}
