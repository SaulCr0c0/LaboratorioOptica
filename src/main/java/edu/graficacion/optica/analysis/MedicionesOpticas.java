package edu.graficacion.optica.analysis;

import edu.graficacion.optica.core.OpticaMatematica;
import edu.graficacion.optica.core.PuntoHomogeneo;
import edu.graficacion.optica.core.RayoOptico;
import edu.graficacion.optica.optics.BancoOptico;
import edu.graficacion.optica.optics.ElementoOptico;
import edu.graficacion.optica.optics.MatrizABCD;
import edu.graficacion.optica.optics.SegmentoTrazado;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Mediciones ópticas calculadas automáticamente para el sistema trazado.
 * Se calculan por dos vías que deben coincidir (verificación cruzada):
 * <ol>
 *   <li>Análisis paraxial con matrices ABCD (MatrizABCD)</li>
 *   <li>Resultado medido sobre los rayos realmente trazados (MotorTrazado)</li>
 * </ol>
 * En el modo «paraxial ideal» ambas vías coinciden; en el modo «real» la
 * diferencia (errorRelativo) cuantifica la aberración del sistema.
 *
 * <p>Temas: 3.1, 3.2, 3.7 · HU-4 · Sprint 3 · Tarea T3.2</p>
 */
public class MedicionesOpticas {

    /** Distancia de la imagen respecto al último elemento (mm). Positiva si es real. */
    public double distanciaImagen = 0.0;

    /** Altura de la imagen sobre el eje óptico (mm). */
    public double alturaImagen = 0.0;

    /** Aumento lateral m = altura imagen / altura objeto. */
    public double aumentoLateral = 0.0;

    /** Distancia focal efectiva del sistema compuesto (mm). */
    public double distanciaFocalEfectiva = 0.0;

    /** true si la imagen es real (se forma sobre el sensor); false si es virtual. */
    public boolean imagenReal = true;

    /** Valor paraxial (teórico) de cada medición, para comparar con el modo real. */
    public double distanciaImagenParaxial = 0.0;
    public double aumentoLateralParaxial = 0.0;

    /** Posición absoluta del plano de imagen sobre el banco (mm, eje +X). */
    public double posicionImagen = 0.0;

    /** true si la medición proviene del cruce de rayos trazados; false si se
     *  usaron los valores paraxiales porque el trazado no definió un cruce. */
    public boolean medidoPorTrazado = false;

    /** Diferencia relativa entre modo paraxial y real (indicador de aberración global). */
    public double errorRelativo() {
        double diferencia = Math.abs(distanciaImagen - distanciaImagenParaxial);
        double base = Math.abs(distanciaImagenParaxial);
        if (base < 1.0e-12) {
            return diferencia < 1.0e-12 ? 0.0 : Double.POSITIVE_INFINITY;
        }
        return diferencia / base;
    }

    // ---------- Cálculo (verificación cruzada paraxial vs. trazado) ----------

    /** ¿Hay fuente y al menos una lente para medir? */
    public static boolean esMedible(BancoOptico banco) {
        return !lentesDe(banco).isEmpty() && fuenteDe(banco) != null;
    }

    /**
     * Calcula las mediciones del banco con una sonda de objeto dentro del campo
     * del sistema: la altura se limita para que la imagen de la sonda quepa en
     * la apertura de la última lente (máximo 1 mm).
     */
    public static MedicionesOpticas calcular(BancoOptico banco) {
        ElementoOptico fuente = fuenteDe(banco);
        List<ElementoOptico> lentes = lentesDe(banco);
        if (fuente == null || lentes.isEmpty()) {
            throw new IllegalArgumentException("El banco necesita una fuente y al menos una lente para medir");
        }
        double s = lentes.get(0).posicion[0] - fuente.posicion[0];
        double m = MatrizABCD.delSistema(lentes).aumentoLateral(s);
        double altura = 1.0;
        if (Math.abs(m) > 1.0e-9) {
            double aperturaUltima = lentes.get(lentes.size() - 1).superficieDelantera.radioApertura;
            altura = Math.min(1.0, aperturaUltima / (2.0 * Math.abs(m)));
        }
        return calcular(banco, altura);
    }

    /**
     * Calcula las mediciones del banco para un objeto de altura {@code alturaObjeto}
     * colocado en el plano de la primera fuente.
     *
     * <p>Vía 1 (paraxial): matrices ABCD del tren de lentes. Vía 2 (trazado):
     * dos rayos marginales desde el objeto fuera del eje; su cruce define la
     * imagen medida (real si queda delante del último elemento, virtual si el
     * cruce es la prolongación de los haces salientes).</p>
     */
    public static MedicionesOpticas calcular(BancoOptico banco, double alturaObjeto) {
        ElementoOptico fuente = fuenteDe(banco);
        List<ElementoOptico> lentes = lentesDe(banco);
        if (fuente == null || lentes.isEmpty()) {
            throw new IllegalArgumentException("El banco necesita una fuente y al menos una lente para medir");
        }
        MedicionesOpticas m = new MedicionesOpticas();

        double xObjeto = fuente.posicion[0];
        double xPrimera = lentes.get(0).posicion[0];
        double xUltima = lentes.get(lentes.size() - 1).posicion[0];

        // ---------- Vía 1: análisis paraxial (matrices ABCD) ----------
        MatrizABCD sistema = MatrizABCD.delSistema(lentes);
        double s = xPrimera - xObjeto;
        m.distanciaImagenParaxial = sistema.distanciaImagen(s);
        m.aumentoLateralParaxial = sistema.aumentoLateral(s);
        m.distanciaFocalEfectiva = sistema.distanciaFocalEfectiva();
        boolean realParaxial = sistema.esImagenReal(s);

        // ---------- Vía 2: verificación por trazado de rayos ----------
        double alturaPunteria = lentes.get(0).superficieDelantera.radioApertura / 2.0;
        double yLente = lentes.get(0).posicion[1];
        SegmentoTrazado salidaAlta = trazarSonda(banco, xObjeto, alturaObjeto, xPrimera, yLente + alturaPunteria);
        SegmentoTrazado salidaBaja = trazarSonda(banco, xObjeto, alturaObjeto, xPrimera, yLente - alturaPunteria);
        double[] imagen = cruceDeRayos(salidaAlta, salidaBaja);

        if (imagen == null) {
            // Trazado sin cruce definido: se reportan los valores paraxiales
            m.distanciaImagen = m.distanciaImagenParaxial;
            m.aumentoLateral = m.aumentoLateralParaxial;
            m.alturaImagen = m.aumentoLateralParaxial * alturaObjeto;
            m.imagenReal = realParaxial;
        } else {
            m.distanciaImagen = imagen[0] - xUltima;
            m.alturaImagen = imagen[1];
            m.aumentoLateral = alturaObjeto == 0.0 ? Double.NaN : imagen[1] / alturaObjeto;
            m.imagenReal = m.distanciaImagen > 0.0;
            m.medidoPorTrazado = true;
        }
        m.posicionImagen = xUltima + m.distanciaImagen;
        return m;
    }

    // ---------- Internos (utilidades de sonda reutilizables) ----------

    /** Primera fuente del banco (el objeto), o {@code null} si no hay. */
    public static ElementoOptico fuenteDe(BancoOptico banco) {
        for (ElementoOptico e : banco.elementos) {
            if (e.tipo == ElementoOptico.Tipo.FUENTE) {
                return e;
            }
        }
        return null;
    }

    /** Lentes del banco en orden de encuentro. */
    public static List<ElementoOptico> lentesDe(BancoOptico banco) {
        List<ElementoOptico> lentes = new ArrayList<>();
        for (ElementoOptico e : banco.elementos) {
            if (e.tipo == ElementoOptico.Tipo.LENTE || e.tipo == ElementoOptico.Tipo.LENTE_DELGADA) {
                lentes.add(e);
            }
        }
        lentes.sort(Comparator.comparingDouble(e -> e.posicion[0]));
        return lentes;
    }

    /** Traza un rayo sonda desde el objeto hasta una altura de puntería en el plano de la primera lente. */
    public static SegmentoTrazado trazarSonda(BancoOptico banco, double xObjeto, double yObjeto,
                                              double xPlano, double yPunteria) {
        RayoOptico r = new RayoOptico();
        r.origen = PuntoHomogeneo.desdeCartesiano(xObjeto, yObjeto, 0.0);
        r.direccion = OpticaMatematica.normalizar(
                new double[]{xPlano - xObjeto, yPunteria - yObjeto, 0.0});
        List<SegmentoTrazado> tramos = new ArrayList<>();
        banco.motor.trazarRayo(r, banco.elementos, tramos);
        return tramos.isEmpty() ? null : tramos.get(tramos.size() - 1);
    }

    /**
     * Cruce de las rectas soporte de los dos tramos salientes, calculado en el
     * plano XY del banco. Funciona también para imágenes virtuales: el cruce de
     * las prolongaciones indica de dónde parecen divergir los haces.
     *
     * @return punto de cruce (x, y) o {@code null} si los haces son paralelos
     */
    public static double[] cruceDeRayos(SegmentoTrazado a, SegmentoTrazado b) {
        if (a == null || b == null) {
            return null;
        }
        double[] o1 = a.rayo.origen.aCartesiano();
        double[] o2 = b.rayo.origen.aCartesiano();
        double[] d1 = a.rayo.direccion;
        double[] d2 = b.rayo.direccion;
        double denominador = d1[0] * d2[1] - d1[1] * d2[0];
        if (Math.abs(denominador) < 1.0e-12) {
            return null; // haces paralelos: imagen en el infinito
        }
        double t = ((o2[0] - o1[0]) * d2[1] - (o2[1] - o1[1]) * d2[0]) / denominador;
        return new double[]{o1[0] + t * d1[0], o1[1] + t * d1[1]};
    }
}
