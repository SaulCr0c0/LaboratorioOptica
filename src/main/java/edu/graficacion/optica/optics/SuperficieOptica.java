package edu.graficacion.optica.optics;

import edu.graficacion.optica.core.Cuadrica;
import edu.graficacion.optica.core.OpticaMatematica;
import edu.graficacion.optica.core.RayoOptico;

/**
 * Superficie óptica geométrica con la que colisionan los rayos.
 * Cada superficie es la frontera entre dos medios con índices de refracción
 * distintos (índiceInterno hacia el lado convexo, índiceExterno fuera).
 *
 * <p>Temas: 3.5, 3.11 (intersecciones rayo-superficie) · HU-1 · Sprint 1 · Tarea T1.3</p>
 */
public class SuperficieOptica {

    /** Tipo de superficie óptica soportada por el motor de trazado. */
    public enum Tipo {
        ESFERA,   ///< Superficie esférica (lentes y espejos cóncavos/convexos)
        PLANO,    ///< Superficie plana (diafragmas, plano focal, espejos planos)
        CUADRICA  ///< Cuádrica general (asféricas, deformables, conos, cilindros)
    }

    /** Umbral t mínimo para considerar válida una intersección (evita auto-impacto). */
    public static final double EPSILON_T = 1.0e-9;

    public Tipo tipo = Tipo.ESFERA;

    /** Representación unificada como cuádrica en coordenadas homogéneas. */
    public Cuadrica geometria = Cuadrica.esfera(0.0, 0.0, 0.0, 1.0);

    /** Índice de refracción del medio interior (n2 al refractar hacia dentro). */
    public double indiceInterno = 1.5;

    /** Índice de refracción del medio exterior (n1 al incidir desde fuera). */
    public double indiceExterno = 1.0;

    /** Radio de apertura útil de la superficie (para clipping). */
    public double radioApertura = 10.0;

    /** Centro del círculo de apertura (punto-en-círculo, tema 3.11). */
    public double[] centroApertura = {0.0, 0.0, 0.0};

    /** Eje óptico del círculo de apertura; la distancia útil es radial a este eje. */
    public double[] ejeApertura = {1.0, 0.0, 0.0};

    /**
     * Intersección rayo-superficie: resuelve a·t² + b·t + c = 0 (ecuación de
     * 2.º grado) y devuelve la raíz positiva más pequeña (t &gt; ε). Se descartan
     * las raíces negativas (impactos detrás del rayo).
     *
     * @return la distancia t del impacto, o {@code Double.NaN} si no hay impacto válido
     */
    public double intersectar(RayoOptico rayo) {
        double[] o = rayo.origen.aCartesiano();
        double[] d = rayo.direccion;

        if (geometria.normalExplicita != null) {
            // Plano (cuádrica degenerada): intersección directa y estable. La
            // fórmula cuadrática general cancela catastróficamente aquí porque el
            // discriminante es exactamente cero (estabilidad numérica, tema 3.11)
            double t = geometria.interseccionPlano(o, d);
            return t > EPSILON_T ? t : Double.NaN;
        }

        double[] abc = geometria.coeficientesInterseccion(o, d);
        double a = abc[0];
        double b = abc[1];
        double c = abc[2];

        if (Math.abs(a) < 1.0e-12) {
            // Caso degenerado (p. ej. rayo paralelo a un plano): ecuación lineal b·t + c = 0
            if (Math.abs(b) < 1.0e-12) {
                return Double.NaN;
            }
            double t = -c / b;
            return t > EPSILON_T ? t : Double.NaN;
        }

        double discriminante = b * b - 4.0 * a * c;
        if (discriminante < 0.0) {
            return Double.NaN; // 0 intersecciones
        }
        double raiz = Math.sqrt(discriminante);
        double t1 = (-b - raiz) / (2.0 * a);
        double t2 = (-b + raiz) / (2.0 * a);
        if (t1 > t2) {
            double tmp = t1;
            t1 = t2;
            t2 = tmp;
        }
        if (t1 > EPSILON_T) {
            return t1; // 2 intersecciones: la más cercana por delante
        }
        if (t2 > EPSILON_T) {
            return t2; // el origen está dentro de la superficie: sale por t2
        }
        return Double.NaN; // ambas raíces negativas o nulas
    }

    /**
     * Normal unitaria en un punto de impacto, orientada contra el rayo incidente
     * (I·N ≤ 0), lista para aplicar reflexión y Snell vectorial.
     */
    public double[] normalEn(double[] puntoImpacto, double[] direccionIncidente) {
        double[] n = geometria.normalEn(puntoImpacto);
        if (OpticaMatematica.punto(n, direccionIncidente) > 0.0) {
            n = OpticaMatematica.escalar(n, -1.0);
        }
        return n;
    }

    /**
     * Verificación punto-en-círculo: ¿pertenece el impacto a la apertura útil?
     * La distancia es <b>radial al eje óptico</b> de la apertura (no la distancia
     * 3D al centro): las superficies curvas se separan del plano medio por el
     * sagital y esa componente axial no debe consumir la apertura.
     */
    public boolean puntoEnApertura(double[] puntoImpacto) {
        double[] v = OpticaMatematica.restar(puntoImpacto, centroApertura);
        double[] eje = OpticaMatematica.normalizar(ejeApertura);
        double axial = OpticaMatematica.punto(v, eje);
        double radial2 = OpticaMatematica.punto(v, v) - axial * axial;
        return Math.sqrt(Math.max(0.0, radial2)) <= radioApertura;
    }
}
