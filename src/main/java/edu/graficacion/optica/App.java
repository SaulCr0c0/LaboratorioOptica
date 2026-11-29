package edu.graficacion.optica;

import edu.graficacion.optica.optics.SegmentoTrazado;
import edu.graficacion.optica.ui.EscenaPruebaS1;
import edu.graficacion.optica.ui.Visualizador3D;
import edu.graficacion.optica.ui.VisualizadorSegmentos;
import java.util.List;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.Scene;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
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
 *   <li>Centro: diagrama de rayos 2D (HU-3), vista 3D del banco (HU-5)
 *       y sensor/plano focal (HU-6)</li>
 *   <li>Izquierda: panel de elementos ópticos (HU-2, Sprint 2)</li>
 *   <li>Abajo: mediciones ópticas (HU-4) y explicación paso a paso (HU-7)</li>
 * </ul>
 *
 * <p>Interfaz en español. Ejecutar con: {@code mvn javafx:run}</p>
 */
public class App extends Application {

    @Override
    public void start(Stage escenario) {
        BorderPane raiz = new BorderPane();

        // ---- Panel izquierdo: elementos del banco óptico (HU-2, Sprint 2) ----
        VBox panelElementos = new VBox(8);
        panelElementos.setPadding(new Insets(10));
        panelElementos.getChildren().add(new Label("Elementos ópticos"));
        panelElementos.getChildren().add(new Label("· Lente  · Espejo  · Diafragma  · Fuente"));
        panelElementos.getChildren().add(new Label("(Sprint 2: alta, edición y gizmos)"));
        raiz.setLeft(panelElementos);

        // ---- Centro: multi-viewport con la escena de prueba del Sprint 1 ----
        List<SegmentoTrazado> segmentos = EscenaPruebaS1.trazar();
        TabPane viewports = new TabPane();
        viewports.getTabs().add(tabDiagrama2D(segmentos));
        viewports.getTabs().add(tabVista3D(segmentos));
        viewports.getTabs().add(crearTab("Sensor / plano focal",
                "Imagen formada en el tensor H×W + mapa de aberraciones (HU-6, Sprint 4)"));
        raiz.setCenter(viewports);

        // ---- Abajo: mediciones y explicación ----
        VBox inferior = new VBox(4);
        inferior.setPadding(new Insets(10));
        inferior.getChildren().add(new Label("Mediciones: imagen real/virtual · aumento lateral · distancia focal efectiva (HU-4, Sprint 3)"));
        inferior.getChildren().add(new Label("Explicación paso a paso con fundamento geométrico y matricial (HU-7, Sprint 4)"));
        raiz.setBottom(inferior);

        escenario.setTitle("Laboratorio Virtual de Óptica Geométrica — Escena de prueba (Sprint 1)");
        escenario.setScene(new Scene(raiz, 1100, 720));
        escenario.show();
    }

    /** Diagrama de rayos 2D: haces incidentes (rojo), refractados (verde) y reflejados (azul). */
    private Tab tabDiagrama2D(List<SegmentoTrazado> segmentos) {
        Canvas lienzo = new Canvas(900, 560);
        GraphicsContext gc = lienzo.getGraphicsContext2D();
        VisualizadorSegmentos.dibujar(gc, segmentos, lienzo.getWidth(), lienzo.getHeight());
        Tab tab = new Tab("Diagrama de rayos 2D", lienzo);
        tab.setClosable(false);
        return tab;
    }

    /** Vista 3D del banco: los mismos haces como barras orientadas en el espacio. */
    private Tab tabVista3D(List<SegmentoTrazado> segmentos) {
        Group mundo = Visualizador3D.crearGrupo(segmentos);
        mundo.setTranslateX(-25.0); // centra la escena (x ∈ [−60, 70]) ante la cámara
        SubScene subEscena = new SubScene(mundo, 900, 560, true, SceneAntialiasing.BALANCED);
        PerspectiveCamera camara = new PerspectiveCamera(true);
        camara.setTranslateZ(-260.0);
        camara.setTranslateY(-30.0);
        camara.setNearClip(0.1);
        camara.setFarClip(100000.0);
        subEscena.setCamera(camara);
        Tab tab = new Tab("Vista 3D del banco", subEscena);
        tab.setClosable(false);
        return tab;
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
