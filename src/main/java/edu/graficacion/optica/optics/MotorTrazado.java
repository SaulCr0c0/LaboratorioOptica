package edu.graficacion.optica.optics;

import edu.graficacion.optica.core.Cuaternio;
import edu.graficacion.optica.core.OpticaMatematica;
import edu.graficacion.optica.core.PuntoHomogeneo;
import edu.graficacion.optica.core.RayoOptico;
import java.util.List;

/**
 * Motor de trazado de rayos geométrico.
 * Para cada rayo emitido por la fuente:
 * <ol>
 *   <li>Calcula la intersección exacta con cada superficie (ec. de 2.º grado)</li>
 *   <li>Aplica reflexión especular ó ley de Snell vectorial en el punto de impacto</li>
 *   <li>Detecta reflexión interna total al superar el ángulo crítico</li>
 *   <li>Recorta el rayo contra diafragmas (punto-en-círculo) y por culling</li>
 *   <li>Registra cada tramo clasificado (incidente/refractado/reflejado) para la visualización</li>
 * </ol>
 *
 * <p>Temas: 3.3, 3.7, 3.11 · HU-1 · Sprint 1 · Tareas T1.4, T1.5</p>
 */
public class MotorTrazado {

    /** Configuración del trazado (controla costo computacional y estabilidad numérica). */
    public static class ConfigTrazado {
        /** Máximo de encuentros (refracciones/reflexiones) por rayo. */
        public int maxRebotes = 16;
        /** Umbral t mínimo para considerar válida una intersección (evita auto-impacto). */
        public double epsilonDistancia = 1.0e-6;
        /** Ángulo límite (rad) bajo el cual la incidencia tangencial se trata como RIT. */
        public double epsilonTangencial = 1.0e-6;
        /** Modo paraxial ideal vs. óptica real con aberraciones. */
        public boolean modoParaxialIdeal = true;
        /** Límite de rayos vivos simultáneos por haz (control de costo). */
        public int maxRayosPorHaz = 256;
        /** Longitud (mm) del tramo final de un rayo que sale hacia el infinito. */
        public double distanciaMaxima = 10000.0;
    }

    public ConfigTrazado config = new ConfigTrazado();

    // ---------- Trazado ----------

    /**
     * Traza un haz de rayos paralelos emitidos por una fuente contra el banco óptico.
     *
     * @param salida tramos clasificados de todos los rayos, para visualización
     */
    public void trazarHaz(ElementoOptico fuente, List<ElementoOptico> sistema, List<SegmentoTrazado> salida) {
        if (fuente.tipo != ElementoOptico.Tipo.FUENTE) {
            throw new IllegalArgumentException("El elemento emisor debe ser de tipo FUENTE");
        }
        // Eje del haz: +X local de la fuente (orientado por su cuaternio, tema 3.8)
        Cuaternio q = fuente.orientacion.normalizado();
        double[] eje = q.rotar(new double[]{1.0, 0.0, 0.0});
        double[] perpendicular = q.rotar(new double[]{0.0, 1.0, 0.0});
        double[] base = fuente.posicion;

        int num = Math.min(fuente.numRayos, config.maxRayosPorHaz);
        double apertura = fuente.superficieDelantera.radioApertura;
        for (int i = 0; i < num; i++) {
            // Distribución simétrica de alturas sobre la apertura (marginales incluidas)
            double h = (num == 1) ? 0.0
                    : -apertura + 2.0 * apertura * i / (num - 1);
            RayoOptico r = new RayoOptico();
            r.origen = PuntoHomogeneo.desdeCartesiano(
                    base[0] + h * perpendicular[0],
                    base[1] + h * perpendicular[1],
                    base[2] + h * perpendicular[2]);
            r.direccion = OpticaMatematica.normalizar(eje);
            trazarRayo(r, sistema, salida);
        }
    }

    /**
     * Traza un rayo individual hasta que muere o alcanza el máximo de rebotes,
     * registrando cada tramo clasificado en {@code salida}.
     */
    public void trazarRayo(RayoOptico rayoInicial, List<ElementoOptico> sistema, List<SegmentoTrazado> salida) {
        RayoOptico rayo = rayoInicial.copia();
        SegmentoTrazado.Tipo tipoTramo = SegmentoTrazado.Tipo.INCIDENTE;

        while (rayo.vivo) {
            Impacto impacto = encontrarImpacto(rayo, sistema);
            if (impacto == null) {
                // Sale hacia el infinito: tramo final abierto
                salida.add(new SegmentoTrazado(tipoTramo, rayo.copia(), config.distanciaMaxima));
                rayo.vivo = false;
                break;
            }

            // Tramo desde el origen del rayo hasta el impacto
            salida.add(new SegmentoTrazado(tipoTramo, rayo.copia(), impacto.t));
            double[] punto = rayo.puntoEn(impacto.t);

            if (impacto.elemento.tipo == ElementoOptico.Tipo.DIAFRAGMA) {
                if (impacto.elemento.rayoAtraviesaOrificio(punto)) {
                    // El rayo atraviesa el orificio sin desviarse
                    rayo.origen = PuntoHomogeneo.desdeCartesiano(
                            punto[0] + rayo.direccion[0] * config.epsilonDistancia,
                            punto[1] + rayo.direccion[1] * config.epsilonDistancia,
                            punto[2] + rayo.direccion[2] * config.epsilonDistancia);
                    continue;
                }
                rayo.vivo = false; // recortado por el diafragma (punto-en-círculo)
                break;
            }

            // Encuentro óptico sobre superficie refractante o reflectante
            double[] n = impacto.superficie.normalEn(punto, rayo.direccion);
            boolean entra = OpticaMatematica.punto(rayo.direccion,
                    impacto.superficie.geometria.normalEn(punto)) < 0.0;
            double n1 = entra ? impacto.superficie.indiceExterno : impacto.superficie.indiceInterno;
            double n2 = entra ? impacto.superficie.indiceInterno : impacto.superficie.indiceExterno;

            if (impacto.elemento.tipo == ElementoOptico.Tipo.ESPEJO) {
                aplicarReflexion(rayo, n);
                tipoTramo = SegmentoTrazado.Tipo.REFLEJADO;
            } else {
                double[] refractado = OpticaMatematica.refractar(rayo.direccion, n, n1, n2);
                if (refractado == null) {
                    // Reflexión interna total (supera el ángulo crítico) o incidencia tangencial
                    aplicarReflexion(rayo, n);
                    tipoTramo = SegmentoTrazado.Tipo.REFLEJADO;
                } else {
                    rayo.direccion = refractado;
                    tipoTramo = SegmentoTrazado.Tipo.REFRACTADO;
                }
            }

            rayo.rebotes++;
            rayo.origen = PuntoHomogeneo.desdeCartesiano(
                    punto[0] + rayo.direccion[0] * config.epsilonDistancia,
                    punto[1] + rayo.direccion[1] * config.epsilonDistancia,
                    punto[2] + rayo.direccion[2] * config.epsilonDistancia);
            if (rayo.rebotes >= config.maxRebotes) {
                rayo.vivo = false;
            }
        }
    }

    /** Reflexión especular sobre un espejo (actualiza dirección; R = I − 2(I·N)N). */
    public void aplicarReflexion(RayoOptico rayo, double[] normal) {
        rayo.direccion = OpticaMatematica.normalizar(
                OpticaMatematica.reflejar(rayo.direccion, normal));
    }

    /** Refracción según la ley de Snell vectorial; si ocurre RIT aplica reflexión interna. */
    public void aplicarRefraccion(RayoOptico rayo, double[] normal, double n1, double n2) {
        double[] t = OpticaMatematica.refractar(rayo.direccion, normal, n1, n2);
        if (t == null) {
            aplicarReflexion(rayo, normal);
        } else {
            rayo.direccion = t;
        }
    }

    /** Recorta rayos contra diafragmas (punto-en-círculo). Marca vivo = false si no atraviesa. */
    public void recortarPorDiafragma(RayoOptico rayo, ElementoOptico diafragma) {
        if (diafragma.tipo != ElementoOptico.Tipo.DIAFRAGMA) {
            throw new IllegalArgumentException("El elemento debe ser de tipo DIAFRAGMA");
        }
        double[] n = diafragma.superficieDelantera.normalEn(
                diafragma.posicion, new double[]{1.0, 0.0, 0.0});
        double[] o = rayo.origen.aCartesiano();
        double[] d = rayo.direccion;
        double denom = OpticaMatematica.punto(d, n);
        if (Math.abs(denom) < 1.0e-12) {
            return; // paralelo al plano del diafragma: no lo cruza
        }
        double[] v = OpticaMatematica.restar(diafragma.posicion, o);
        double t = OpticaMatematica.punto(v, n) / denom;
        if (t > SuperficieOptica.EPSILON_T) {
            double[] p = rayo.puntoEn(t);
            if (!diafragma.rayoAtraviesaOrificio(p)) {
                rayo.vivo = false;
            }
        }
    }

    /** Culling temprano: descarta rayos que nunca contribuirán al sensor. */
    public boolean esContribuyente(RayoOptico rayo, List<ElementoOptico> sistema) {
        // TODO(S2/T2.3): se refina con el frustum del sensor
        return rayo.vivo;
    }

    // ---------- Búsqueda del impacto más cercano ----------

    /** Impacto más cercano de un rayo sobre el banco óptico (o null si no hay). */
    private static class Impacto {
        ElementoOptico elemento;
        SuperficieOptica superficie;
        double t;
    }

    private Impacto encontrarImpacto(RayoOptico rayo, List<ElementoOptico> sistema) {
        Impacto mejor = null;
        for (ElementoOptico e : sistema) {
            switch (e.tipo) {
                case FUENTE:
                    break;
                case DIAFRAGMA:
                case ESPEJO:
                    mejor = evaluar(rayo, e, e.superficieDelantera, mejor);
                    break;
                case LENTE:
                    mejor = evaluar(rayo, e, e.superficieDelantera, mejor);
                    mejor = evaluar(rayo, e, e.superficieTrasera, mejor);
                    break;
                default:
                    break;
            }
        }
        return mejor;
    }

    private Impacto evaluar(RayoOptico rayo, ElementoOptico e, SuperficieOptica s, Impacto mejor) {
        double t = s.intersectar(rayo);
        if (Double.isNaN(t)) {
            return mejor;
        }
        if (mejor == null || t < mejor.t) {
            Impacto i = new Impacto();
            i.elemento = e;
            i.superficie = s;
            i.t = t;
            return i;
        }
        return mejor;
    }
}
