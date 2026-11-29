package edu.graficacion.optica.ui;

import edu.graficacion.optica.analysis.MapaAberraciones;
import edu.graficacion.optica.analysis.SensorTensor;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.VBox;

/**
 * Vista del sensor/plano focal: muestra la imagen formada (tensor de radiancia)
 * como imagen en pantalla, con soporte para mapa de falso color de aberraciones.
 * Implementado con ImageView + WritableImage de JavaFX; la intensidad de cada
 * píxel sale del {@link SensorTensor} y el falso color del {@link MapaAberraciones}.
 *
 * <p>Temas: 3.1, 3.10 · HU-6 · Sprint 4 · Tarea T4.1</p>
 */
public class PanelSensor extends VBox {

    /** Tensor del sensor que alimenta esta vista. */
    public SensorTensor sensor = new SensorTensor();

    /** Si true, muestra el mapa de falso color en lugar del gris/RGB directo. */
    public boolean mostrarFalsoColor = false;

    private final ImageView vista = new ImageView();
    private final Label resumen = new Label();
    private final CheckBox falsoColor = new CheckBox("Mapa de falso color (aberraciones)");
    private MapaAberraciones mapaActual;

    public PanelSensor() {
        setSpacing(6);
        vista.setFitWidth(280.0);
        vista.setPreserveRatio(true);
        falsoColor.setOnAction(ev -> {
            mostrarFalsoColor = falsoColor.isSelected();
            renderizar();
        });
        getChildren().addAll(vista, falsoColor, resumen);
    }

    /** Redibuja la vista desde el tensor (normalización + escala de color). */
    public void actualizar(MapaAberraciones mapa) {
        mapaActual = mapa;
        renderizar();
    }

    private void renderizar() {
        WritableImage imagen = new WritableImage(sensor.ancho, sensor.alto);
        PixelWriter escritor = imagen.getPixelWriter();
        int[][] falsos = (mostrarFalsoColor && mapaActual != null)
                ? mapaActual.generarMapaFalsoColor(sensor) : null;
        double maximo = sensor.radianciaMaxima();

        for (int f = 0; f < sensor.alto; f++) {
            for (int c = 0; c < sensor.ancho; c++) {
                int argb;
                if (falsos != null) {
                    argb = 0xFF000000 | falsos[f][c];
                } else {
                    int gris = (int) Math.round(255.0 * (maximo > 0.0 ? sensor.radiancia[f][c] / maximo : 0.0));
                    argb = 0xFF000000 | (gris << 16) | (gris << 8) | gris;
                }
                escritor.setArgb(c, f, argb);
            }
        }
        vista.setImage(imagen);

        if (mapaActual != null) {
            resumen.setText(String.format(
                    "Esférica: %.3f mm · Cromática: %.3f mm · Coma: %.3f mm · Spot: %.3f mm",
                    mapaActual.aberracionEsférica, mapaActual.aberracionCromatica,
                    mapaActual.coma, mapaActual.radioSpot));
        } else {
            resumen.setText("Sin mediciones de aberraciones");
        }
    }
}
