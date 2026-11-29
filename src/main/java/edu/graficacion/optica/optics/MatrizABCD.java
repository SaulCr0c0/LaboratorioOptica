package edu.graficacion.optica.optics;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Matriz de transferencia de rayos 2×2 (ABCD) para el análisis paraxial.
 * Relaciona (altura respecto al eje óptico, ángulo) antes y después de cada elemento:
 * <pre>
 *   [y']   [A B] [y]
 *   [θ'] = [C D] [θ]
 * </pre>
 * Casos fundamentales:
 * <ul>
 *   <li>Traslación de distancia d: [1 d; 0 1]</li>
 *   <li>Refracción en superficie plana: [1 0; 0 n1/n2]</li>
 *   <li>Refracción en superficie esférica de radio R: [1 0; −(n2−n1)/(R·n2) n1/n2]</li>
 *   <li>Lente delgada de foco f: [1 0; −1/f 1]</li>
 *   <li>Espejo esférico de radio R: [1 0; −2/R 1]</li>
 * </ul>
 * Convención de signos (sistemas centrados, luz hacia +X): la distancia de objeto
 * s &gt; 0 es real (delante de la primera superficie) y la distancia de imagen
 * s' &gt; 0 es real (detrás de la última superficie).
 *
 * <p>Temas: 3.1, 3.2, 3.7 · HU-4 · Sprint 3 · Tareas T3.2, T3.3</p>
 */
public class MatrizABCD {

    public double a = 1.0, b = 0.0, c = 0.0, d = 1.0;

    /** Matriz identidad (sistema sin elementos). */
    public static MatrizABCD identidad() {
        return new MatrizABCD();
    }

    /** Composición de sistemas: M_total = M2 · M1 (el rayo pasa primero por M1). */
    public MatrizABCD componer(MatrizABCD siguiente) {
        MatrizABCD r = new MatrizABCD();
        r.a = siguiente.a * a + siguiente.b * c;
        r.b = siguiente.a * b + siguiente.b * d;
        r.c = siguiente.c * a + siguiente.d * c;
        r.d = siguiente.c * b + siguiente.d * d;
        return r;
    }

    /** Aplica la matriz a un rayo (y, θ) devolviendo [y', θ']. */
    public double[] aplicar(double y, double theta) {
        return new double[]{a * y + b * theta, c * y + d * theta};
    }

    // ---------- Bloques fundamentales ----------

    public static MatrizABCD traslacion(double distancia) {
        MatrizABCD m = new MatrizABCD();
        m.b = distancia;
        return m;
    }

    public static MatrizABCD lenteDelgada(double distanciaFocal) {
        MatrizABCD m = new MatrizABCD();
        m.c = -1.0 / distanciaFocal;
        return m;
    }

    /**
     * Superficie esférica refractante de radio {@code radioCurvatura} (positivo si
     * el centro de curvatura está en el sentido de la luz) que separa los medios
     * n1 (lado del objeto) y n2 (lado de la imagen):
     * [1 0; −(n2−n1)/(R·n2), n1/n2].
     */
    public static MatrizABCD superficieRefractante(double radioCurvatura, double n1, double n2) {
        MatrizABCD m = new MatrizABCD();
        m.c = -(n2 - n1) / (radioCurvatura * n2);
        m.d = n1 / n2;
        return m;
    }

    /** Espejo esférico de radio R (positivo si es cóncavo hacia el objeto): [1 0; −2/R 1]. */
    public static MatrizABCD espejoEsferico(double radioCurvatura) {
        MatrizABCD m = new MatrizABCD();
        m.c = -2.0 / radioCurvatura;
        return m;
    }

    // ---------- Mediciones derivadas (HU-4) ----------

    /**
     * Distancia de imagen para una distancia de objeto dada (mm).
     * s' = −(A·s + B) / (C·s + D); s' &gt; 0 = imagen real.
     *
     * @return s' en mm, o ±∞ si la imagen se forma en el infinito (C·s + D = 0)
     */
    public double distanciaImagen(double distanciaObjeto) {
        double numerador = -(a * distanciaObjeto + b);
        double denominador = c * distanciaObjeto + d;
        if (Math.abs(denominador) < 1.0e-12) {
            // Imagen en el infinito: haz saliente colimado (sistema convergente → +∞)
            return c <= 0.0 ? Double.POSITIVE_INFINITY : Double.NEGATIVE_INFINITY;
        }
        return numerador / denominador;
    }

    /**
     * Aumento lateral m = altura imagen / altura objeto: m = A + C·s'
     * (para una lente delgada equivale a m = −s'/s).
     */
    public double aumentoLateral(double distanciaObjeto) {
        double s = distanciaImagen(distanciaObjeto);
        if (Double.isInfinite(s)) {
            return Math.abs(c) < 1.0e-12 ? a : a + c * s;
        }
        return a + c * s;
    }

    /** Distancia focal efectiva del sistema compuesto: f = −1/C (sistema en aire). */
    public double distanciaFocalEfectiva() {
        if (Math.abs(c) < 1.0e-12) {
            return Double.POSITIVE_INFINITY; // sistema afocal (p. ej. telescopio)
        }
        return -1.0 / c;
    }

    /** ¿La imagen es real (s' &gt; 0) o virtual (s' &lt; 0)? */
    public boolean esImagenReal(double distanciaObjeto) {
        return distanciaImagen(distanciaObjeto) > 0.0;
    }

    // ---------- Construcción desde el banco óptico ----------

    /**
     * Matriz paraxial del tren de lentes del banco (modelo de lente delgada en el
     * plano de cada elemento, que es el modelo del modo «paraxial ideal» del
     * trazado): traslaciones entre elementos + lente delgada de foco
     * {@link ElementoOptico#distanciaFocal} por cada lente, en orden de encuentro.
     *
     * <p>Los diafragmas no aportan potencia y los espejos se excluyen: este análisis
     * cubre sistemas centrados de lentes sin reflexión.</p>
     */
    public static MatrizABCD delSistema(List<ElementoOptico> elementos) {
        List<ElementoOptico> potencia = new ArrayList<>();
        for (ElementoOptico e : elementos) {
            if (e.tipo == ElementoOptico.Tipo.LENTE || e.tipo == ElementoOptico.Tipo.LENTE_DELGADA) {
                potencia.add(e);
            }
        }
        potencia.sort(Comparator.comparingDouble(e -> e.posicion[0]));

        MatrizABCD total = identidad();
        ElementoOptico anterior = null;
        for (ElementoOptico e : potencia) {
            if (anterior != null) {
                total = total.componer(traslacion(e.posicion[0] - anterior.posicion[0]));
            }
            total = total.componer(lenteDelgada(e.distanciaFocal));
            anterior = e;
        }
        return total;
    }
}
