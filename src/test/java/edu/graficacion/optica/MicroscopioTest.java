package edu.graficacion.optica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.graficacion.optica.analysis.MedicionesOpticas;
import edu.graficacion.optica.optics.BancoOptico;
import edu.graficacion.optica.optics.ElementoOptico;
import edu.graficacion.optica.optics.MatrizABCD;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas del microscopio compuesto de 3 lentes (T3.1) y de las mediciones
 * (T3.2): imagen real/virtual y su distancia, aumento lateral total =
 * M_objetivo × M_ocular, focal efectiva y verificación cruzada entre el
 * análisis paraxial (matrices ABCD) y los rayos realmente trazados.
 */
class MicroscopioTest {

    private static final double DELTA = 1.0e-6;

    /** Lentes del banco en orden de encuentro (objetivo, intermedia, ocular). */
    private static List<ElementoOptico> lentes(BancoOptico banco) {
        List<ElementoOptico> lentes = new ArrayList<>();
        for (ElementoOptico e : banco.elementos) {
            if (e.tipo == ElementoOptico.Tipo.LENTE || e.tipo == ElementoOptico.Tipo.LENTE_DELGADA) {
                lentes.add(e);
            }
        }
        lentes.sort(java.util.Comparator.comparingDouble(e -> e.posicion[0]));
        return lentes;
    }

    // ---------- T3.1: preset del microscopio ----------

    @Test
    @DisplayName("El preset del microscopio tiene objetivo + lente intermedia + ocular y su fuente (T3.1)")
    void presetConTresLentes() {
        BancoOptico banco = BancoOptico.presetMicroscopio();
        assertEquals(4, banco.elementos.size());
        assertEquals(ElementoOptico.Tipo.FUENTE, banco.elementos.get(0).tipo);
        List<ElementoOptico> lentes = lentes(banco);
        assertEquals(3, lentes.size());
        assertEquals(10.0, lentes.get(0).distanciaFocal, DELTA);  // objetivo
        assertEquals(20.0, lentes.get(1).distanciaFocal, DELTA); // lente intermedia
        assertEquals(25.0, lentes.get(2).distanciaFocal, DELTA); // ocular
    }

    @Test
    @DisplayName("El microscopio forma imagen del objeto: real, invertida y con aumento −15.625×")
    void elMicroscopioFormaImagen() {
        BancoOptico banco = BancoOptico.presetMicroscopio();
        MedicionesOpticas med = MedicionesOpticas.calcular(banco, 0.3); // sonda de 0.3 mm (dentro del campo)

        assertTrue(med.imagenReal, "la imagen final es real (se forma sobre el sensor)");
        assertTrue(med.medidoPorTrazado, "la medición proviene del cruce de rayos trazados");
        assertEquals(87.5, med.distanciaImagen, 0.05);     // s' del ocular (mm)
        assertEquals(269.5, med.posicionImagen, 0.05);     // plano de imagen sobre el banco
        assertEquals(-15.625, med.aumentoLateral, 0.05);   // imagen invertida y ampliada
        assertEquals(-4.6875, med.alturaImagen, 0.05);     // 0.3 mm · (−15.625×)
    }

    @Test
    @DisplayName("La sonda por defecto queda dentro del campo del sistema (mide por trazado)")
    void sondaPorDefectoDentroDelCampo() {
        BancoOptico banco = BancoOptico.presetMicroscopio();
        MedicionesOpticas med = MedicionesOpticas.calcular(banco);
        assertTrue(med.medidoPorTrazado, "la sonda por defecto cruza todo el sistema");
        assertEquals(-15.625, med.aumentoLateral, 0.05);
    }

    // ---------- T3.2: mediciones y verificación cruzada ----------

    @Test
    @DisplayName("Verificación cruzada: el trazado paraxial coincide con las matrices ABCD")
    void verificacionCruzadaParaxialVsTrazado() {
        BancoOptico banco = BancoOptico.presetMicroscopio();
        MedicionesOpticas med = MedicionesOpticas.calcular(banco, 0.3);

        assertTrue(med.medidoPorTrazado, "la medición proviene del cruce de rayos trazados");
        assertEquals(med.distanciaImagenParaxial, med.distanciaImagen, DELTA);
        assertEquals(med.aumentoLateralParaxial, med.aumentoLateral, DELTA);
        assertEquals(0.0, med.errorRelativo(), DELTA);
    }

    @Test
    @DisplayName("El aumento total coincide con M_objetivo × M_ocular (grupo intermedia + ocular)")
    void aumentoTotalEsMObjetivoPorMOcular() {
        BancoOptico banco = BancoOptico.presetMicroscopio();
        MedicionesOpticas med = MedicionesOpticas.calcular(banco);

        // M_objetivo: s = 14 mm (objeto en x = 0, objetivo en x = 14)
        double mObjetivo = MatrizABCD.lenteDelgada(10.0).aumentoLateral(14.0);
        // M_ocular: grupo (lente intermedia + ocular) con objeto = imagen intermedia
        // en x = 49 → s = 77 − 49 = 28 mm para la lente intermedia
        List<ElementoOptico> lentes = lentes(banco);
        double mOcular = MatrizABCD.delSistema(List.of(lentes.get(1), lentes.get(2))).aumentoLateral(28.0);

        assertEquals(-2.5, mObjetivo, DELTA);
        assertEquals(6.25, mOcular, DELTA);
        assertEquals(-15.625, mObjetivo * mOcular, DELTA);
        assertEquals(mObjetivo * mOcular, med.aumentoLateralParaxial, DELTA);

        // Producto etapa por etapa (objetivo × intermedia × ocular)
        double m1 = mObjetivo;
        double m2 = MatrizABCD.lenteDelgada(20.0).aumentoLateral(28.0);
        double m3 = MatrizABCD.lenteDelgada(25.0).aumentoLateral(35.0);
        assertEquals(-2.5, m2, DELTA);
        assertEquals(-2.5, m3, DELTA);
        assertEquals(m1 * m2 * m3, med.aumentoLateralParaxial, DELTA);
    }

    @Test
    @DisplayName("La distancia focal efectiva del microscopio es la del sistema compuesto")
    void focalEfectivaDelMicroscopio() {
        BancoOptico banco = BancoOptico.presetMicroscopio();
        MedicionesOpticas med = MedicionesOpticas.calcular(banco);
        MatrizABCD sistema = MatrizABCD.delSistema(lentes(banco));
        assertEquals(sistema.distanciaFocalEfectiva(), med.distanciaFocalEfectiva, DELTA);
        assertTrue(med.distanciaFocalEfectiva > 0.0, "sistema convergente");
    }

    @Test
    @DisplayName("El sistema indica imagen virtual y su distancia cuando el objeto está dentro del foco")
    void indicaImagenVirtual() {
        BancoOptico banco = new BancoOptico();
        banco.agregar(ElementoOptico.crearFuentePuntual(-5.0, 9, 3.0, 5.0));
        banco.agregar(ElementoOptico.crearLenteDelgada(0.0, 100.0, 20.0));
        MedicionesOpticas med = MedicionesOpticas.calcular(banco);

        assertFalse(med.imagenReal);
        assertEquals(-5.2631, med.distanciaImagen, 0.01); // s' = s·f/(s−f) con s = 5, f = 100
        assertTrue(med.aumentoLateral > 1.0, "la lupa amplifica");
    }

    @Test
    @DisplayName("Sin fuente o sin lentes no hay mediciones posibles")
    void noMedibleSinFuenteOLentes() {
        BancoOptico vacio = new BancoOptico();
        assertFalse(MedicionesOpticas.esMedible(vacio));
        assertThrows(IllegalArgumentException.class, () -> MedicionesOpticas.calcular(vacio));

        BancoOptico sinLente = new BancoOptico();
        sinLente.agregar(ElementoOptico.crearFuente(-50.0, 9, 5.0));
        assertFalse(MedicionesOpticas.esMedible(sinLente));
    }
}
