package edu.graficacion.optica.optics;

import edu.graficacion.optica.core.Cuaternio;
import edu.graficacion.optica.core.OpticaMatematica;
import edu.graficacion.optica.core.PuntoHomogeneo;
import edu.graficacion.optica.core.RayoOptico;
import edu.graficacion.optica.core.SuperficieApoyo;
import java.util.List;

/**
 * Motor de trazado de rayos geométrico.
 * Para cada rayo emitido por la fuente:
 * <ol>
 *   <li>Calcula la intersección exacta con cada superficie (ec. de 2.º grado)</li>
 *   <li>Aplica reflexión especular, ley de Snell vectorial ó lente delgada ideal</li>
 *   <li>Detecta reflexión interna total al superar el ángulo crítico</li>
 *   <li>Recorta el rayo contra diafragmas (punto-en-círculo) y por culling del frustum</li>
 *   <li>Registra cada tramo clasificado (incidente/refractado/reflejado) para la visualización</li>
 * </ol>
 *
 * <p>Temas: 3.3, 3.7, 3.11 · HU-1, HU-2 · Sprints 1-2 · Tareas T1.4, T1.5, T2.1, T2.3</p>
 */
public class MotorTrazado {

    /** Configuración del trazado (controla costo computacional y estabilidad numérica). */
    public static class ConfigTrazado {
        /** Máximo de encuentros (refracciones/reflexiones) por rayo. */
        public int maxRebotes = 16;
        /** Desplazamiento del origen del rayo tras un impacto, para evitar auto-impacto (mm).
         *  Debe superar el ruido de la intersección con la superficie recién abandonada. */
        public double epsilonDistancia = 1.0e-3;
        /** Ángulo límite (rad) bajo el cual la incidencia tangencial se trata como RIT. */
        public double epsilonTangencial = 1.0e-6;
        /** Modo paraxial ideal (las lentes completas se comportan como lente delgada
         *  en su plano medio) vs. óptica real (Snell en cada superficie, con aberraciones). */
        public boolean modoParaxialIdeal = true;
        /** Límite de rayos vivos simultáneos por haz (control de costo). */
        public int maxRayosPorHaz = 256;
        /** Longitud (mm) del tramo final de un rayo que sale hacia el infinito. */
        public double distanciaMaxima = 10000.0;
        /** Centro de la esfera que aproxima el frustum del sensor (clipping y culling). */
        public double[] sensorPosicion = {200.0, 0.0, 0.0};
        /** Radio del frustum del sensor (mm); 0 desactiva clipping/culling. */
        public double sensorRadio = 0.0;
    }

    public ConfigTrazado config = new ConfigTrazado();

    // ---------- Trazado ----------

    /**
     * Traza el haz emitido por una fuente contra el banco óptico.
     * Colas cada rayo como {@code MARGINAL} (borde de la apertura) o
     * {@code PRINCIPAL} (centro de la apertura) según corresponda.
     *
     * @param salida tramos clasificados de todos los rayos, para visualización
     */
    public void trazarHaz(ElementoOptico fuente, List<ElementoOptico> sistema, List<SegmentoTrazado> salida) {
        if (fuente.tipo != ElementoOptico.Tipo.FUENTE) {
            throw new IllegalArgumentException("El elemento emisor debe ser de tipo FUENTE");
        }
        Cuaternio q = fuente.orientacion.normalizado();
        double[] eje = q.rotar(new double[]{1.0, 0.0, 0.0});
        double[] perpendicular = q.rotar(new double[]{0.0, 1.0, 0.0});
        double[] base = fuente.posicion;
        double apertura = fuente.superficieDelantera.radioApertura;

        int num = Math.min(fuente.numRayos, config.maxRayosPorHaz);
        for (int i = 0; i < num; i++) {
            double h = (num == 1) ? 0.0 : -apertura + 2.0 * apertura * i / (num - 1);

            RayoOptico r = new RayoOptico();
            if (fuente.colimada) {
                // Haz paralelo: origen desplazado a la altura h, dirección = eje
                r.origen = PuntoHomogeneo.desdeCartesiano(
                        base[0] + h * perpendicular[0],
                        base[1] + h * perpendicular[1],
                        base[2] + h * perpendicular[2]);
                r.direccion = OpticaMatematica.normalizar(eje);
            } else {
                // Fuente puntual: abanico desde la posición hacia alturas h
                // a distancia {@code distanciaReferencia} (objeto de esa altura)
                r.origen = PuntoHomogeneo.desdeCartesiano(base);
                double[] destino = {
                        base[0] + fuente.distanciaReferencia * eje[0] + h * perpendicular[0],
                        base[1] + fuente.distanciaReferencia * eje[1] + h * perpendicular[1],
                        base[2] + fuente.distanciaReferencia * eje[2] + h * perpendicular[2]
                };
                r.direccion = OpticaMatematica.normalizar(OpticaMatematica.restar(destino, base));
            }

            // Clasificación del haz (rayos marginales y principales, HU-3)
            if (Math.abs(h) < 1.0e-12) {
                r.clase = RayoOptico.Clase.PRINCIPAL;
            } else if (i == 0 || i == num - 1) {
                r.clase = RayoOptico.Clase.MARGINAL;
            }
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
                // Sale del banco: tramo final abierto, recortado al frustum del sensor
                double longitud = config.distanciaMaxima;
                if (config.sensorRadio > 0.0) {
                    double tSensor = SuperficieApoyo.interseccionEsfera(
                            rayo, config.sensorPosicion, config.sensorRadio);
                    if (Double.isNaN(tSensor)) {
                        rayo.vivo = false; // culling: nunca contribuirá al sensor
                        break;
                    }
                    longitud = tSensor; // clipping al frustum del sensor (tema 3.11)
                }
                salida.add(new SegmentoTrazado(tipoTramo, rayo.copia(), longitud));
                rayo.vivo = false;
                break;
            }

            salida.add(new SegmentoTrazado(tipoTramo, rayo.copia(), impacto.t));
            double[] punto = rayo.puntoEn(impacto.t);

            if (impacto.elemento.tipo == ElementoOptico.Tipo.DIAFRAGMA) {
                if (impacto.elemento.rayoAtraviesaOrificio(punto)) {
                    rayo.origen = PuntoHomogeneo.desdeCartesiano(
                            punto[0] + rayo.direccion[0] * config.epsilonDistancia,
                            punto[1] + rayo.direccion[1] * config.epsilonDistancia,
                            punto[2] + rayo.direccion[2] * config.epsilonDistancia);
                    continue;
                }
                rayo.vivo = false; // recortado por el diafragma (punto-en-círculo)
                break;
            }

            if (impacto.elemento.tipo == ElementoOptico.Tipo.LENTE_DELGADA
                    || (config.modoParaxialIdeal && impacto.elemento.esLenteCompleta())) {
                // Lente ideal delgada (modo paraxial ideal): m' = m − y/f
                aplicarLenteDelgada(rayo, impacto.elemento, punto);
                tipoTramo = SegmentoTrazado.Tipo.REFRACTADO;
            } else {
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
                        aplicarReflexion(rayo, n); // reflexión interna total
                        tipoTramo = SegmentoTrazado.Tipo.REFLEJADO;
                    } else {
                        rayo.direccion = refractado;
                        tipoTramo = SegmentoTrazado.Tipo.REFRACTADO;
                    }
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

    /**
     * Lente delgada ideal (1/f = 1/s + 1/s'): mantiene dx y modifica las pendientes
     * transversales: dy' = dx·(m − y/f), de modo que el rayo principal (y = 0)
     * no se desvía y todos los rayos del objeto convergen en s'.
     */
    private void aplicarLenteDelgada(RayoOptico rayo, ElementoOptico lente, double[] punto) {
        double f = lente.distanciaFocal;
        double y = punto[1] - lente.posicion[1];
        double z = punto[2] - lente.posicion[2];
        double[] d = rayo.direccion;
        rayo.direccion = OpticaMatematica.normalizar(new double[]{
                d[0],
                d[1] - d[0] * y / f,
                d[2] - d[0] * z / f
        });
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

    /**
     * Culling temprano: descarta rayos que nunca contribuirán al sensor
     * (ninguna intersección de su semirrecta con el frustum del sensor).
     */
    public boolean esContribuyente(RayoOptico rayo, List<ElementoOptico> sistema) {
        if (!rayo.vivo) {
            return false;
        }
        if (config.sensorRadio <= 0.0) {
            return true; // sensor no configurado: todo rayo vivo es contribuyente
        }
        double t = SuperficieApoyo.interseccionEsfera(rayo, config.sensorPosicion, config.sensorRadio);
        return !Double.isNaN(t);
    }

    // ---------- Búsqueda del impacto más cercano ----------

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
                case LENTE_DELGADA:
                    mejor = evaluar(rayo, e, e.superficieDelantera, mejor);
                    break;
                case LENTE:
                    if (config.modoParaxialIdeal && e.esLenteCompleta()) {
                        // Modo paraxial ideal: la lente completa se aproxima por su
                        // plano medio (T3.3); el desvío se aplica como lente delgada
                        mejor = evaluar(rayo, e, e.superficiePlanoMedio(), mejor);
                    } else {
                        // Modo real: refracción de Snell en cada superficie esférica
                        mejor = evaluar(rayo, e, e.superficieDelantera, mejor);
                        mejor = evaluar(rayo, e, e.superficieTrasera, mejor);
                    }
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
        // Apertura útil (punto-en-círculo): la superficie está recortada a su
        // apertura física; fuera de ella no existe y el rayo la atraviesa
        if (!s.puntoEnApertura(rayo.puntoEn(t))) {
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
