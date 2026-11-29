package edu.graficacion.optica.ui;

import edu.graficacion.optica.analysis.MapaAberraciones;
import edu.graficacion.optica.analysis.MedicionesOpticas;
import edu.graficacion.optica.core.OpticaMatematica;
import edu.graficacion.optica.core.PuntoHomogeneo;
import edu.graficacion.optica.core.RayoOptico;
import edu.graficacion.optica.optics.BancoOptico;
import edu.graficacion.optica.optics.ElementoOptico;
import edu.graficacion.optica.optics.MatrizABCD;
import edu.graficacion.optica.optics.SuperficieOptica;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Explicación paso a paso de la matemática aplicada al sistema (HU-7): cada
 * paso muestra su fórmula y los números reales del banco — intersección
 * cuadrática rayo-cuádrica, ley de Snell vectorial, modelo de lente delgada,
 * matrices ABCD, imagen paraxial, aumento y aberraciones.
 *
 * <p>Lógica pura sin JavaFX (testeable con JUnit); la aplicación solo muestra
 * los pasos generados.</p>
 *
 * <p>Temas: 3.2, 3.3, 3.5, 3.7 · HU-7 · Sprint 4 · Tarea T4.4</p>
 */
public class ExplicacionTrazado {

    /** Un paso de la explicación: título, fórmula y detalle con los números del sistema. */
    public static class Paso {
        public final String titulo;
        public final String formula;
        public final String detalle;

        public Paso(String titulo, String formula, String detalle) {
            this.titulo = titulo;
            this.formula = formula;
            this.detalle = detalle;
        }
    }

    /** Genera la explicación completa del sistema (requiere fuente y al menos una lente). */
    public static List<Paso> generar(BancoOptico banco, MedicionesOpticas med, MapaAberraciones mapa) {
        ElementoOptico fuente = MedicionesOpticas.fuenteDe(banco);
        List<ElementoOptico> lentes = MedicionesOpticas.lentesDe(banco);
        if (fuente == null || lentes.isEmpty()) {
            throw new IllegalArgumentException("El banco necesita una fuente y al menos una lente para explicar");
        }
        List<Paso> pasos = new ArrayList<>();

        // ---------- 1-2 · Intersección cuadrática y Snell con un rayo de ejemplo ----------
        double xObjeto = fuente.posicion[0];
        double xPrimera = lentes.get(0).posicion[0];
        double alturaEjemplo = lentes.get(0).superficieDelantera.radioApertura / 4.0;
        RayoOptico ejemplo = new RayoOptico();
        ejemplo.origen = PuntoHomogeneo.desdeCartesiano(xObjeto, 0.0, 0.0);
        ejemplo.direccion = OpticaMatematica.normalizar(
                new double[]{xPrimera - xObjeto, alturaEjemplo, 0.0});
        SuperficieOptica superficie = lentes.get(0).superficieDelantera;

        double[] o = ejemplo.origen.aCartesiano();
        double[] d = ejemplo.direccion;
        double[] abc = superficie.geometria.coeficientesInterseccion(o, d);
        double t = superficie.intersectar(ejemplo);
        pasos.add(new Paso(
                "1 · Intersección rayo – superficie (ecuación de 2.º grado)",
                "a·t² + b·t + c = 0, con a = DᵀQD, b = 2·OᵀQD, c = OᵀQO → t = (−b − √(b² − 4ac)) / (2a)",
                String.format(Locale.US, "Superficie del objetivo (%s): a = %.6f, b = %.6f, c = %.6f → t = %.4f mm",
                        superficie.tipo, abc[0], abc[1], abc[2], t)));

        double[] punto = ejemplo.puntoEn(t);
        double[] normal = superficie.normalEn(punto, d);
        double cosInc = Math.max(-1.0, Math.min(1.0, -OpticaMatematica.punto(d, normal)));
        double thetaInc = Math.toDegrees(Math.acos(cosInc));
        double n1 = superficie.indiceExterno;
        double n2 = superficie.indiceInterno;
        double[] refractado = OpticaMatematica.refractar(d, normal, n1, n2);
        String detalleSnell;
        if (refractado == null) {
            detalleSnell = String.format(Locale.US,
                    "n1 = %.3f, n2 = %.3f, θi = %.2f° → reflexión interna total (sin refracción)", n1, n2, thetaInc);
        } else {
            double thetaRefr = Math.toDegrees(Math.acos(
                    Math.max(-1.0, Math.min(1.0, -OpticaMatematica.punto(refractado, normal)))));
            detalleSnell = String.format(Locale.US,
                    "n1 = %.3f, n2 = %.3f, θi = %.2f° → θr = %.2f° (verifica n1·sen θi = n2·sen θr)",
                    n1, n2, thetaInc, thetaRefr);
        }
        pasos.add(new Paso(
                "2 · Refracción – ley de Snell vectorial",
                "T = η·I + (η·cos θi − √(1 − η²·(1 − cos² θi)))·N, con η = n1/n2 y N contra el rayo",
                detalleSnell));

        // ---------- 3 · Lente delgada (modo paraxial ideal) ----------
        StringBuilder focales = new StringBuilder();
        for (ElementoOptico e : lentes) {
            focales.append(String.format(Locale.US, "f = %.2f mm en x = %.1f; ", e.distanciaFocal, e.posicion[0]));
        }
        pasos.add(new Paso(
                "3 · Lente delgada (modelo paraxial ideal)",
                "m' = m − y/f   y   1/s + 1/s' = 1/f",
                "Cada lente completa se aproxima por su plano medio: " + focales));

        // ---------- 4 · Matrices ABCD ----------
        MatrizABCD sistema = MatrizABCD.delSistema(lentes);
        pasos.add(new Paso(
                "4 · Matrices de transferencia ABCD",
                "[y'; θ'] = [A B; C D]·[y; θ];  traslación [1 d; 0 1] · lente delgada [1 0; −1/f 1]",
                String.format(Locale.US,
                        "M = [A B; C D] = [%.6f %.4f; %.6f %.6f] (composición en el orden del recorrido)",
                        sistema.a, sistema.b, sistema.c, sistema.d)));

        // ---------- 5 · Imagen paraxial ----------
        double s = xPrimera - xObjeto;
        pasos.add(new Paso(
                "5 · Distancia de imagen",
                "s' = −(A·s + B) / (C·s + D)   (equivalente a 1/s + 1/s' = 1/f en una lente)",
                String.format(Locale.US,
                        "s = %.2f mm → s' = %.3f mm desde el último elemento (imagen %s a x = %.2f mm)",
                        s, med.distanciaImagen, med.imagenReal ? "real" : "virtual", med.posicionImagen)));

        // ---------- 6 · Aumento lateral ----------
        pasos.add(new Paso(
                "6 · Aumento lateral",
                "m = A + C·s' = M_objetivo × M_ocular (producto de los aumentos de cada etapa)",
                String.format(Locale.US, "m = %.4f× → altura de imagen = %.4f mm",
                        med.aumentoLateral, med.alturaImagen)));

        // ---------- 7 · Focal efectiva ----------
        pasos.add(new Paso(
                "7 · Distancia focal efectiva del sistema compuesto",
                "f = −1/C  (potencia Φ = −C para un sistema en aire)",
                String.format(Locale.US, "f = %.4f mm", med.distanciaFocalEfectiva)));

        // ---------- 8 · Aberraciones ----------
        if (mapa != null) {
            pasos.add(new Paso(
                    "8 · Aberraciones (comparación modo paraxial vs. real)",
                    "Esférica: ΔL = s'_marginal − s'_paraxial · Cromática: |s'(λ_azul) − s'(λ_roja)|, n(λ) = A + B/λ² (Cauchy)",
                    String.format(Locale.US,
                            "Esférica = %.4f mm · Cromática = %.4f mm · Coma = %.4f mm · Spot = %.4f mm · error relativo = %.4f%%",
                            mapa.aberracionEsférica, mapa.aberracionCromatica, mapa.coma, mapa.radioSpot,
                            100.0 * med.errorRelativo())));
        }
        return pasos;
    }

    /** Formato de texto plano de los pasos, para mostrar en el panel de la aplicación. */
    public static String comoTexto(List<Paso> pasos) {
        StringBuilder sb = new StringBuilder();
        for (Paso p : pasos) {
            sb.append(p.titulo).append('\n');
            sb.append("   fórmula: ").append(p.formula).append('\n');
            sb.append("   ").append(p.detalle).append("\n\n");
        }
        return sb.toString();
    }
}
