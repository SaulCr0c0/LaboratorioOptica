package edu.graficacion.optica;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Laboratorio Virtual de Óptica Geométrica — aplicación principal (JavaFX).
 * <p>Layout multi-viewport (tema 3.10):</p>
 * <ul>
 *   <li>Izquierda: panel de elementos ópticos (HU-2, Sprint 2)</li>
 *   <li>Centro: pestañas con diagrama de rayos 2D (HU-3), vista 3D del banco (HU-5)
 *       y sensor/plano focal (HU-6)</li>
 *   <li>Abajo: mediciones ópticas (HU-4) y explicación paso a paso (HU-7)</li>
 * </ul>
 *
 * <p>Interfaz en español. Ejecutar con: {@code mvn javafx:run}</p>
 */
public class App extends Application {

    @Override
    public void start(Stage escenario) {
        BorderPane raiz = new BorderPane();

        // ---- Panel izquierdo: elementos del banco óptico (HU-2) ----
        VBox panelElementos = new VBox(8);
        panelElementos.setPadding(new Insets(10));
        panelElementos.getChildren().add(new Label("Elementos ópticos"));
        panelElementos.getChildren().add(new Label("· Lente  · Espejo  · Diafragma  · Fuente"));
        panelElementos.getChildren().add(new Label("(Sprint 2: alta, edición y gizmos)"));
        raiz.setLeft(panelElementos);

        // ---- Centro: multi-viewport ----
        TabPane viewports = new TabPane();
        viewports.getTabs().add(crearTab("Diagrama de rayos 2D",
                "Canvas con window-viewport, rayos marginales y principales (HU-3)"));
        viewports.getTabs().add(crearTab("Vista 3D del banco",
                "Órbita de cámara con cuaternios, sin gimbal lock (HU-5)"));
        viewports.getTabs().add(crearTab("Sensor / plano focal",
                "Imagen formada en el tensor H×W + mapa de aberraciones (HU-6)"));
        raiz.setCenter(viewports);

        // ---- Abajo: mediciones y explicación ----
        VBox inferior = new VBox(4);
        inferior.setPadding(new Insets(10));
        inferior.getChildren().add(new Label("Mediciones: imagen real/virtual · aumento lateral · distancia focal efectiva (HU-4)"));
        inferior.getChildren().add(new Label("Explicación paso a paso con fundamento geométrico y matricial (HU-7)"));
        raiz.setBottom(inferior);

        escenario.setTitle("Laboratorio Virtual de Óptica Geométrica");
        escenario.setScene(new Scene(raiz, 1100, 720));
        escenario.show();
    }

    private Tab crearTab(String titulo, String texto) {
        Tab tab = new Tab(titulo, new Label(texto));
        tab.setClosable(false);
        return tab;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
