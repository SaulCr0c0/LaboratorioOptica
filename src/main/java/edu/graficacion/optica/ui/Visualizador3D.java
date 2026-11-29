package edu.graficacion.optica.ui;

import edu.graficacion.optica.optics.SegmentoTrazado;
import java.util.List;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.transform.Affine;

/**
 * Vista 3D de los haces trazados: cada tramo se dibuja como una barra fina
 * orientada en el espacio (malla procedural), con color por tipo de rayo.
 * Complementa el diagrama 2D para verificar el trazado en el espacio (T1.5).
 *
 * <p>Temas: 3.8 (orientación 3D) · HU-1, HU-5 · Sprint 1 · Tarea T1.5</p>
 */
public final class Visualizador3D {

    private static final double GROSOR = 0.35; // mm, grosor visual de cada tramo

    private Visualizador3D() {
    }

    /** Construye el grupo 3D con todos los segmentos (ejes del mundo en mm). */
    public static Group crearGrupo(List<SegmentoTrazado> segmentos) {
        Group grupo = new Group();
        for (SegmentoTrazado s : segmentos) {
            double[] o = s.rayo.origen.aCartesiano();
            double[] f = s.fin();
            double[] d = s.rayo.direccion;
            double longitud = s.longitud;
            if (longitud <= 0.0) {
                continue;
            }

            Box barra = new Box(GROSOR, GROSOR, longitud);
            barra.setMaterial(new PhongMaterial(VisualizadorSegmentos.colorPara(s.tipo)));

            // Orienta la barra (eje +Z local) hacia la dirección del rayo y la centra
            double[] centro = {(o[0] + f[0]) / 2.0, (o[1] + f[1]) / 2.0, (o[2] + f[2]) / 2.0};
            barra.getTransforms().add(rotarZHacia(d, centro));
            grupo.getChildren().add(barra);
        }
        return grupo;
    }

    /** Matriz afín: rotación que alinea +Z con {@code direccion}, seguida de traslación al centro. */
    private static Affine rotarZHacia(double[] direccion, double[] centro) {
        double[] z = {0.0, 0.0, 1.0};
        double[] eje = {
                z[1] * direccion[2] - z[2] * direccion[1],
                z[2] * direccion[0] - z[0] * direccion[2],
                z[0] * direccion[1] - z[1] * direccion[0]
        };
        double seno = Math.sqrt(eje[0] * eje[0] + eje[1] * eje[1] + eje[2] * eje[2]);
        double coseno = z[0] * direccion[0] + z[1] * direccion[1] + z[2] * direccion[2];

        double[][] r; // matriz de rotación 3×3 (Rodrigues)
        if (seno < 1.0e-9) {
            if (coseno > 0.0) {
                r = identidad3(); // ya apunta a +Z
            } else {
                r = new double[][]{{1, 0, 0}, {0, -1, 0}, {0, 0, -1}}; // rotación de π sobre X
            }
        } else {
            double[] k = {eje[0] / seno, eje[1] / seno, eje[2] / seno};
            double angulo = Math.atan2(seno, coseno);
            double c = Math.cos(angulo);
            double s = Math.sin(angulo);
            double t = 1.0 - c;
            r = new double[][]{
                    {t * k[0] * k[0] + c, t * k[0] * k[1] - s * k[2], t * k[0] * k[2] + s * k[1]},
                    {t * k[0] * k[1] + s * k[2], t * k[1] * k[1] + c, t * k[1] * k[2] - s * k[0]},
                    {t * k[0] * k[2] - s * k[1], t * k[1] * k[2] + s * k[0], t * k[2] * k[2] + c}
            };
        }

        return new Affine(
                r[0][0], r[0][1], r[0][2], centro[0],
                r[1][0], r[1][1], r[1][2], centro[1],
                r[2][0], r[2][1], r[2][2], centro[2]);
    }

    private static double[][] identidad3() {
        return new double[][]{{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
    }

    /** Color de referencia para el material (por si se necesita fuera de la visualización). */
    public static Color colorTipo(SegmentoTrazado.Tipo tipo) {
        return VisualizadorSegmentos.colorPara(tipo);
    }
}
