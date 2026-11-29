package edu.graficacion.optica.analysis;

import edu.graficacion.optica.optics.BancoOptico;
import edu.graficacion.optica.optics.ElementoOptico;
import edu.graficacion.optica.optics.MatrizABCD;
import edu.graficacion.optica.optics.SegmentoTrazado;
import java.util.List;

/**
 * Aberraciones ópticas cuantificadas sobre el plano focal.
 * Se comparan los modos "paraxial ideal" vs. "real": la diferencia entre el
 * modelo ideal y la óptica real se cuantifica con estas métricas:
 * <ul>
 *   <li><b>Esférica:</b> desenfoque longitudinal de los rayos marginales respecto
 *       al foco paraxial (mm)</li>
 *   <li><b>Cromática:</b> separación de focos paraxiales para λ azul (450 nm) y
 *       roja (650 nm) con dispersión de Cauchy (mm)</li>
 *   <li><b>Coma:</b> diferencia de altura entre los cruces superior e inferior de
 *       los rayos marginales de un punto fuera del eje (mm)</li>
 *   <li><b>Radio de la mancha:</b> radio del círculo de confusión (spot) en el
 *       plano de imagen (mm)</li>
 * </ul>
 *
 * <p>Temas: 3.1, 3.9 (generalización), 3.11 · HU-6 · Sprint 4 · Tarea T4.2</p>
 */
public class MapaAberraciones {

    /** Dispersión de Cauchy: n(λ) = A + B/λ² para modelar aberración cromática. */
    public static class DispersiónCauchy {
        public double a = 1.4580;
        public double b = 4200.0; // nm²

        /** Índice de refracción para una longitud de onda (nm). */
        public double indicePara(double longitudOndaNm) {
            return a + b / (longitudOndaNm * longitudOndaNm);
        }

        /**
         * Índice para una longitud de onda, normalizado para que el vidrio tenga
         * {@code indiceReferencia} a 550 nm (verde): n(λ) = n_ref · C(λ)/C(550).
         */
        public double indicePara(double longitudOndaNm, double indiceReferencia) {
            return indiceReferencia * indicePara(longitudOndaNm) / indicePara(550.0);
        }
    }

    /** Aberración esférica: desenfoque de rayos marginales respecto a los paraxiales (mm). */
    public double aberracionEsférica = 0.0;

    /** Aberración cromática: separación de focos para λ roja/verde/azul (mm). */
    public double aberracionCromatica = 0.0;

    /** Coma: asimetría del spot para puntos fuera del eje (mm). */
    public double coma = 0.0;

    /** Radio del círculo de confusión mínimo (spot diagram) en el plano focal (mm). */
    public double radioSpot = 0.0;

    /** Genera el mapa de falso color según la densidad de impactos en el sensor. */
    public int[][] generarMapaFalsoColor(SensorTensor sensor) {
        int[][] mapa = new int[sensor.alto][sensor.ancho];
        double maximo = sensor.radianciaMaxima();
        for (int f = 0; f < sensor.alto; f++) {
            for (int c = 0; c < sensor.ancho; c++) {
                double v = maximo > 0.0 ? sensor.radiancia[f][c] / maximo : 0.0;
                mapa[f][c] = colorFalso(Math.max(0.0, Math.min(1.0, v)));
            }
        }
        return mapa;
    }

    /** Escala de falso color negro → azul → cian → amarillo → rojo (0xRRGGBB). */
    public static int colorFalso(double v) {
        double[][] paradas = {
                {0.0, 0.0, 0.0},      // negro
                {0.0, 0.0, 255.0},    // azul
                {0.0, 255.0, 255.0},  // cian
                {255.0, 255.0, 0.0},  // amarillo
                {255.0, 0.0, 0.0}     // rojo
        };
        double x = Math.max(0.0, Math.min(1.0, v)) * (paradas.length - 1);
        int i = Math.min((int) x, paradas.length - 2);
        double fraccion = x - i;
        int r = (int) Math.round(paradas[i][0] + fraccion * (paradas[i + 1][0] - paradas[i][0]));
        int g = (int) Math.round(paradas[i][1] + fraccion * (paradas[i + 1][1] - paradas[i][1]));
        int b = (int) Math.round(paradas[i][2] + fraccion * (paradas[i + 1][2] - paradas[i][2]));
        return (r << 16) | (g << 8) | b;
    }

    // ---------- Cálculo sobre el sistema trazado ----------

    /**
     * Calcula las aberraciones del banco comparando el trazado real con el
     * modelo paraxial (matrices ABCD). Requiere fuente y al menos una lente.
     */
    public static MapaAberraciones calcular(BancoOptico banco) {
        ElementoOptico fuente = MedicionesOpticas.fuenteDe(banco);
        List<ElementoOptico> lentes = MedicionesOpticas.lentesDe(banco);
        if (fuente == null || lentes.isEmpty()) {
            throw new IllegalArgumentException("El banco necesita una fuente y al menos una lente para medir");
        }
        MapaAberraciones m = new MapaAberraciones();

        double xObjeto = fuente.posicion[0];
        double xPrimera = lentes.get(0).posicion[0];
        double xUltima = lentes.get(lentes.size() - 1).posicion[0];
        double semiApertura = lentes.get(0).superficieDelantera.radioApertura / 2.0;
        double s = xPrimera - xObjeto;
        MatrizABCD sistema = MatrizABCD.delSistema(lentes);
        double xImagenParaxial = xUltima + sistema.distanciaImagen(s);

        // ---------- Aberración esférica: foco marginal vs. foco paraxial ----------
        SegmentoTrazado margenAlto = MedicionesOpticas.trazarSonda(banco, xObjeto, 0.0, xPrimera, semiApertura);
        SegmentoTrazado margenBajo = MedicionesOpticas.trazarSonda(banco, xObjeto, 0.0, xPrimera, -semiApertura);
        double[] focoMarginal = MedicionesOpticas.cruceDeRayos(margenAlto, margenBajo);
        if (focoMarginal != null) {
            m.aberracionEsférica = focoMarginal[0] - xImagenParaxial;
        }

        // ---------- Radio de la mancha en el plano de imagen ----------
        double[][] alturas = {{-semiApertura, 0.0}, {-semiApertura / 2.0, 0.0}, {0.0, 0.0},
                {semiApertura / 2.0, 0.0}, {semiApertura, 0.0}};
        m.radioSpot = radioSpotEn(banco, xObjeto, 0.0, xPrimera, xImagenParaxial, alturas);

        // ---------- Coma: asimetría del spot para un punto fuera del eje ----------
        double aumento = sistema.aumentoLateral(s);
        double alturaObjeto = Math.abs(aumento) > 1.0e-9
                ? Math.min(0.5, lentes.get(lentes.size() - 1).superficieDelantera.radioApertura / (2.0 * Math.abs(aumento)))
                : 0.5;
        SegmentoTrazado comaAlto = MedicionesOpticas.trazarSonda(banco, xObjeto, alturaObjeto, xPrimera, semiApertura);
        SegmentoTrazado comaCentro = MedicionesOpticas.trazarSonda(banco, xObjeto, alturaObjeto, xPrimera, 0.0);
        SegmentoTrazado comaBajo = MedicionesOpticas.trazarSonda(banco, xObjeto, alturaObjeto, xPrimera, -semiApertura);
        double[] cruceAlto = MedicionesOpticas.cruceDeRayos(comaAlto, comaCentro);
        double[] cruceBajo = MedicionesOpticas.cruceDeRayos(comaCentro, comaBajo);
        if (cruceAlto != null && cruceBajo != null) {
            m.coma = Math.abs(cruceAlto[1] - cruceBajo[1]);
        }

        // ---------- Aberración cromática: focos paraxiales con n(λ) de Cauchy ----------
        double imagenAzul = distanciaImagenConDispersion(lentes, s, 450.0);
        double imagenRoja = distanciaImagenConDispersion(lentes, s, 650.0);
        m.aberracionCromatica = Math.abs(imagenAzul - imagenRoja);
        return m;
    }

    // ---------- Internos ----------

    /** Radio máximo de la mancha formada por las sondas indicadas en el plano de imagen. */
    private static double radioSpotEn(BancoOptico banco, double xObjeto, double yObjeto,
                                      double xPrimera, double xImagen, double[][] alturasPunteria) {
        double[] ys = new double[alturasPunteria.length];
        double centro = 0.0;
        int n = 0;
        for (double[] altura : alturasPunteria) {
            SegmentoTrazado salida = MedicionesOpticas.trazarSonda(banco, xObjeto, yObjeto, xPrimera, altura[0]);
            if (salida == null) {
                continue;
            }
            double[] o = salida.rayo.origen.aCartesiano();
            double[] d = salida.rayo.direccion;
            if (Math.abs(d[0]) < 1.0e-12) {
                continue;
            }
            double t = (xImagen - o[0]) / d[0];
            ys[n] = o[1] + t * d[1];
            centro += ys[n];
            n++;
        }
        if (n == 0) {
            return 0.0;
        }
        centro /= n;
        double radio = 0.0;
        for (int i = 0; i < n; i++) {
            radio = Math.max(radio, Math.abs(ys[i] - centro));
        }
        return radio;
    }

    /**
     * Distancia de imagen paraxial con la dispersión de Cauchy: cada lente cambia
     * su foco con el índice n(λ) → f(λ) = f·(n−1)/(n(λ)−1) (modelo de lente delgada).
     */
    private static double distanciaImagenConDispersion(List<ElementoOptico> lentes, double s, double lambda) {
        DispersiónCauchy cauchy = new DispersiónCauchy();
        MatrizABCD total = MatrizABCD.identidad();
        ElementoOptico anterior = null;
        for (ElementoOptico e : lentes) {
            if (anterior != null) {
                total = total.componer(MatrizABCD.traslacion(e.posicion[0] - anterior.posicion[0]));
            }
            double indice = e.superficieDelantera.indiceInterno;
            double indiceLambda = cauchy.indicePara(lambda, indice);
            double focoLambda = e.distanciaFocal * (indice - 1.0) / (indiceLambda - 1.0);
            total = total.componer(MatrizABCD.lenteDelgada(focoLambda));
            anterior = e;
        }
        return total.distanciaImagen(s);
    }
}
