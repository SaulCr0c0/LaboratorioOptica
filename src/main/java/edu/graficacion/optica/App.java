package edu.graficacion.optica;

import edu.graficacion.optica.optics.BancoOptico;
import edu.graficacion.optica.optics.ElementoOptico;
import edu.graficacion.optica.optics.SegmentoTrazado;
import edu.graficacion.optica.ui.DiagramaRayos2D;
import edu.graficacion.optica.ui.PanelControl;
import edu.graficacion.optica.ui.Visualizador3D;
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
import javafx.scene.input.MouseButton;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

/**
 * Laboratorio Virtual de Óptica Geométrica — aplicación principal (JavaFX).
 * <p>Multi-viewport (tema 3.10) con interacción en tiempo real:</p>
 * <ul>
 *   <li>Diagrama de rayos 2D con gizmos (clic para seleccionar, arrastrar para
 *       mover, rueda para zoom sincronizado con la vista 3D)</li>
 *   <li>Vista 3D del banco (barras de rayos orientadas)</li>
 *   <li>Panel de elementos en español (alta, baja y edición de parámetros)</li>
 * </ul>
 *
 * <p>Interfaz en español. Ejecutar con: {@code mvn javafx:run}</p>
 */
public class App extends Application {

    private static final double ANCHO = 920.0;
    private static final double ALTO = 560.0;

    private final BancoOptico banco = BancoOptico.presetLenteDelgada();
    private final DiagramaRayos2D diagrama = new DiagramaRayos2D();
    private final Canvas lienzo = new Canvas(ANCHO, ALTO);
    private final Group mundo3D = new Group();
    private final PerspectiveCamera camara = new PerspectiveCamera(true);
    private final Label estado = new Label();

    private List<SegmentoTrazado> segmentos = List.of();
    private boolean arrastrando = false;
    private double distanciaCamaraBase = -320.0;

    @Override
    public void start(Stage escenario) {
        BorderPane raiz = new BorderPane();

        // Panel izquierdo: elementos del banco (HU-2)
        PanelControl panel = new PanelControl(banco, this::recalcular, this::ajustarYrecalcular);
        raiz.setLeft(panel);

        // Multi-viewport central
        TabPane viewports = new TabPane();
        viewports.getTabs().add(tabDiagrama2D());
        viewports.getTabs().add(tabVista3D());
        viewports.getTabs().add(tabSensor());
        raiz.setCenter(viewports);

        // Barra de estado (mediciones rápidas)
        HBox barra = new HBox(16);
        barra.setPadding(new Insets(6, 10, 6, 10));
        barra.getChildren().add(estado);
        raiz.setBottom(barra);

        diagrama.transformacion.pixelMaxX = ANCHO;
        diagrama.transformacion.pixelMaxY = ALTO;
        ajustarYrecalcular();

        escenario.setTitle("Laboratorio Virtual de Óptica Geométrica");
        escenario.setScene(new Scene(raiz, 1280, 720));
        escenario.show();
    }

    // ---------- Viewports ----------

    private Tab tabDiagrama2D() {
        // Gizmo de edición: clic selecciona, arrastrar mueve el elemento (T2.1)
        lienzo.setOnMousePressed(ev -> {
            if (ev.getButton() != MouseButton.PRIMARY) {
                return;
            }
            double[] mundo = diagrama.transformacion.pixelAMundo(ev.getX(), ev.getY());
            ElementoOptico cercano = null;
            double mejor = 6.0; // umbral de captura (mm)
            for (ElementoOptico e : banco.elementos) {
                double d = Math.abs(e.posicion[0] - mundo[0]);
                if (d < mejor) {
                    mejor = d;
                    cercano = e;
                }
            }
            if (cercano != null) {
                banco.seleccionar(cercano);
                arrastrando = true;
            }
            recalcular();
        });
        lienzo.setOnMouseDragged(ev -> {
            if (!arrastrando || banco.seleccionado == null) {
                return;
            }
            double[] mundo = diagrama.transformacion.pixelAMundo(ev.getX(), ev.getY());
            banco.seleccionado.posicion[0] = mundo[0];
            banco.seleccionado.posicion[1] = mundo[1];
            recalcular();
        });
        lienzo.setOnMouseReleased(ev -> arrastrando = false);

        // Zoom sincronizado 2D ↔ 3D (T2.6, tema 3.10)
        lienzo.addEventFilter(ScrollEvent.SCROLL, ev -> {
            double factor = ev.getDeltaY() > 0 ? 0.9 : 1.1;
            double[] centro = diagrama.transformacion.pixelAMundo(ev.getX(), ev.getY());
            diagrama.transformacion.zoom(factor, centro[0], centro[1]);
            distanciaCamaraBase *= factor;
            camara.setTranslateZ(distanciaCamaraBase);
            recalcular();
            ev.consume();
        });

        Tab tab = new Tab("Diagrama de rayos 2D", lienzo);
        tab.setClosable(false);
        return tab;
    }

    private Tab tabVista3D() {
        SubScene subEscena = new SubScene(mundo3D, ANCHO, ALTO, true, SceneAntialiasing.BALANCED);
        camara.setTranslateZ(distanciaCamaraBase);
        camara.setTranslateY(-30.0);
        camara.setNearClip(0.1);
        camara.setFarClip(100000.0);
        subEscena.setCamera(camara);
        Tab tab = new Tab("Vista 3D del banco", subEscena);
        tab.setClosable(false);
        return tab;
    }

    private Tab tabSensor() {
        Tab tab = new Tab("Sensor / plano focal",
                new Label("Imagen formada en el tensor H×W + mapa de aberraciones (HU-6, Sprint 4)"));
        tab.setClosable(false);
        return tab;
    }

    // ---------- Recálculo en tiempo real ----------

    /** Recálculo con auto-ajuste de la ventana (al cambiar la estructura del banco). */
    private void ajustarYrecalcular() {
        segmentos = banco.trazar();
        diagrama.ajustarVentana(segmentos, banco.elementos);
        recalcular();
    }

    private void recalcular() {
        segmentos = banco.trazar();

        // Diagrama 2D (window-viewport + rayos marginales/principales)
        GraphicsContext gc = lienzo.getGraphicsContext2D();
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, ANCHO, ALTO);
        for (DiagramaRayos2D.Trazo t : diagrama.generar(segmentos, banco.elementos)) {
            dibujarTrazo(gc, t);
        }
        dibujarLeyenda(gc);

        // Vista 3D (mismos haces como barras)
        mundo3D.getChildren().setAll(Visualizador3D.crearGrupo(segmentos).getChildren());
        mundo3D.setTranslateX(-25.0);

        // Barra de estado
        long vivos = segmentos.stream().count();
        estado.setText(String.format(
                "Elementos: %d · Tramos de rayos: %d · Zoom: %.2f× · Seleccionado: %s",
                banco.elementos.size(), vivos,
                160.0 / diagrama.transformacion.anchoMundo(),
                banco.seleccionado == null ? "ninguno"
                        : String.format("elemento en x = %.1f mm", banco.seleccionado.posicion[0])));
    }

    private void dibujarTrazo(GraphicsContext gc, DiagramaRayos2D.Trazo t) {
        switch (t.tipo) {
            case EJE:
                gc.setStroke(Color.LIGHTGRAY);
                gc.setLineWidth(1.0);
                break;
            case ELEMENTO:
                gc.setStroke(Color.DARKGRAY);
                gc.setLineWidth(2.5);
                break;
            case RAYO_MARGINAL:
                gc.setStroke(Color.BLUE);
                gc.setLineWidth(1.6);
                break;
            case RAYO_PRINCIPAL:
                gc.setStroke(Color.ORANGE);
                gc.setLineWidth(1.8);
                break;
            default:
                gc.setStroke(Color.LIGHTBLUE);
                gc.setLineWidth(1.1);
                break;
        }
        gc.strokeLine(t.x1, t.y1, t.x2, t.y2);
    }

    private void dibujarLeyenda(GraphicsContext gc) {
        gc.setFill(Color.BLACK);
        gc.fillText("Leyenda:  azul = marginales · naranja = principales · celeste = ordinarios", 12, ALTO - 12);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
