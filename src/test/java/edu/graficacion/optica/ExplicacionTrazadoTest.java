package edu.graficacion.optica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.graficacion.optica.analysis.MapaAberraciones;
import edu.graficacion.optica.analysis.MedicionesOpticas;
import edu.graficacion.optica.optics.BancoOptico;
import edu.graficacion.optica.ui.ExplicacionTrazado;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas del panel de explicación paso a paso (T4.4): cada paso muestra su
 * fórmula (intersección cuadrática, Snell, lente delgada, matrices ABCD) con
 * los números reales del sistema.
 */
class ExplicacionTrazadoTest {

    @Test
    @DisplayName("La explicación recorre la matemática del trazado con sus fórmulas (T4.4)")
    void explicacionConFormulasYNumeros() {
        BancoOptico banco = BancoOptico.presetMicroscopio();
        MedicionesOpticas med = MedicionesOpticas.calcular(banco);
        MapaAberraciones map = MapaAberraciones.calcular(banco);

        List<ExplicacionTrazado.Paso> pasos = ExplicacionTrazado.generar(banco, med, map);
        assertEquals(8, pasos.size(), "ocho pasos: intersección, Snell, lente, ABCD, imagen, aumento, focal, aberraciones");
        for (ExplicacionTrazado.Paso p : pasos) {
            assertTrue(!p.formula.isBlank(), "cada paso tiene fórmula: " + p.titulo);
            assertTrue(!p.detalle.isBlank(), "cada paso tiene detalle numérico: " + p.titulo);
        }

        String texto = ExplicacionTrazado.comoTexto(pasos);
        assertTrue(texto.contains("2.º grado"), "intersección cuadrática explicada");
        assertTrue(texto.contains("Snell"), "ley de Snell explicada");
        assertTrue(texto.contains("ABCD"), "matrices ABCD explicadas");
        assertTrue(texto.contains("1/s + 1/s' = 1/f"), "ecuación de las lentes delgadas");
        assertTrue(texto.contains("87.500"), "distancia de imagen real en la explicación");
        assertTrue(texto.contains("Cauchy"), "dispersión cromática explicada");
    }

    @Test
    @DisplayName("Sin sistema medible la explicación no se puede generar")
    void sinSistemaNoHayExplicacion() {
        assertThrows(IllegalArgumentException.class,
                () -> ExplicacionTrazado.generar(new BancoOptico(), null, null));
    }
}
