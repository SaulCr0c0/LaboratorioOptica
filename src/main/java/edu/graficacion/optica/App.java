package edu.graficacion.optica;

import edu.graficacion.optica.analysis.MapaAberraciones;
import edu.graficacion.optica.analysis.MedicionesOpticas;
import edu.graficacion.optica.optics.BancoOptico;
import edu.graficacion.optica.optics.ElementoOptico;
import edu.graficacion.optica.optics.SegmentoTrazado;
import edu.graficacion.optica.ui.DiagramaRayos2D;
import edu.graficacion.optica.ui.ExplicacionTrazado;
import edu.graficacion.optica.ui.Exportador;
import edu.graficacion.optica.ui.PanelControl;
import edu.graficacion.optica.ui.PanelSensor;
import edu.graficacion.optica.ui.PlanoFocal2D;
import edu.graficacion.optica.ui.VistaBanco3D;
import edu.graficacion.optica.ui.Visualizador3D;
import java.io.File;
import java.nio.file.Path;
import java.util.List;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.PerspectiveCamera;
import javafx.scene.Scene;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TitledPane;
import javafx.scene.input.MouseButton;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

/**
 * Laboratorio Virtual de Óptica Geométrica — aplicación principal (JavaFX).
 * <p>Multi-viewport sincronizado (tema 3.10, T3.5): un único recálculo del
 * trazado refresca a la vez los viewports:</p>
 * <ul>
 *   <li>Diagrama de rayos 2D con gizmos (clic para seleccionar, arrastrar para
 *       mover, rueda para zoom sincronizado entre viewports)</li>
 *   <li>Vista 3D del banco con órbita de cámara por cuaternios (T3.4):
 *       arrastrar orbita, rueda hace zoom</li>
 *   <li>Plano focal (sección y–z con la mancha) y sensor H×W con la imagen
 *       formada y el mapa de falso color de aberraciones (HU-6)</li>
 * </ul>
 * La barra de estado muestra las mediciones (HU-4); el panel inferior explica
 * la matemática paso a paso (HU-7) y se puede exportar PNG + JSON.
 *
 * <p>Interfaz en español. Ejecutar con: {@code mvn javafx:run}</p>
 */
public class App extends Application {

    private static final double ALTO = 500.0;
    private static final double ANCHO_2D = 330.0;
    private static final double ANCHO_3D = 330.0;
    private static final double ANCHO_FOCAL = 300.0;

    private final BancoOptico banco = BancoOptico.presetLenteDelgada();
    private final DiagramaRayos2D diagrama = new DiagramaRayos2D();
    private final VistaBanco3D vista3D = new VistaBanco3D();
    private final PlanoFocal2D planoFocal = new PlanoFocal2D();
    private final PanelSensor panelSensor = new PanelSensor();
    private final Canvas lienzo = new Canvas(ANCHO_2D, ALTO);
    private final Canvas lienzoFocal = new Canvas(ANCHO_FOCAL, ALTO);
    private final Group mundo3D = new Group();
    private final PerspectiveCamera camara = new PerspectiveCamera(true);
    private final Label estado = new Label();
    private final TextArea explicacion = new TextArea();
    private final Button botonExportar = new Button("Exportar PNG + JSON");

    private List<SegmentoTrazado> segmentos = List.of();
    private MedicionesOpticas mediciones;
    private MapaAberraciones aberraciones;
    private Stage escenario;
    private boolean arrastrando = false;
    private double arrastreX;
    private double arrastreY;

    @Override
    public void start(Stage escenario) {
        this.escenario = escenario;
        BorderPane raiz = new BorderPane();

        // Panel izquierdo: elementos del banco (HU-2)
        PanelControl panel = new PanelControl(banco, this::recalcular, this::ajustarYrecalcular);
        raiz.setLeft(panel);

        // Multi-viewport sincronizado (T3.5): diagrama 2D · vista 3D · plano focal / sensor
        SplitPane viewports = new SplitPane();
        viewports.getItems().add(viewport("Diagrama de rayos 2D", lienzo));
        viewports.getItems().add(viewport("Vista 3D del banco", subEscena3D()));
        viewports.getItems().add(viewport("Plano focal / sensor", tabPlanoFocalYSensor()));
        raiz.setCenter(viewports);

        // Barra de estado (mediciones, HU-4) + exportación (HU-7)
        botonExportar.setOnAction(ev -> exportar());
        HBox barra = new HBox(16);
        barra.setPadding(new Insets(6, 10, 6, 10));
        barra.getChildren().addAll(estado, botonExportar);
        raiz.setBottom(barraDeAbajo(barra));

        diagrama.transformacion.pixelMaxX = ANCHO_2D;
        diagrama.transformacion.pixelMaxY = ALTO;
        planoFocal.transformacion.pixelMaxX = ANCHO_FOCAL;
        planoFocal.transformacion.pixelMaxY = ALTO;
        configurarInteraccion2D();
        ajustarYrecalcular();

        escenario.setTitle("Laboratorio Virtual de Óptica Geométrica");
        escenario.setScene(new Scene(raiz, 1360, 800));
        escenario.show();
    }

    // ---------- Viewports ----------

    private VBox viewport(String titulo, Node contenido) {
        VBox caja = new VBox(4, new Label(titulo), contenido);
        caja.setPadding(new Insets(4));
        return caja;
    }

    private Node barraDeAbajo(HBox barra) {
        explicacion.setEditable(false);
        explicacion.setPrefRowCount(5);
        explicacion.setWrapText(true);
        TitledPane panelExplicacion = new TitledPane("Explicación paso a paso (matemática aplicada)",
                new ScrollPane(explicacion));
        panelExplicacion.setExpanded(false);
        VBox caja = new VBox(barra, panelExplicacion);
        return caja;
    }

    private TabPane tabPlanoFocalYSensor() {
        TabPane pestanas = new TabPane();
        Tab mancha = new Tab("Mancha (sección y–z)", lienzoFocal);
        mancha.setClosable(false);
        Tab sensor = new Tab("Sensor H×W", panelSensor);
        sensor.setClosable(false);
        pestanas.getTabs().addAll(mancha, sensor);
        return pestanas;
    }

    private SubScene subEscena3D() {
        SubScene subEscena = new SubScene(mundo3D, ANCHO_3D, ALTO, true, SceneAntialiasing.BALANCED);
        camara.setNearClip(0.1);
        camara.setFarClip(100000.0);
        actualizarCamara();
        subEscena.setCamera(camara);

        // Órbita de la cámara con cuaternios (T3.4): arrastrar orbita, rueda hace zoom
        subEscena.setOnMousePressed(ev -> {
            arrastreX = ev.getX();
            arrastreY = ev.getY();
        });
        subEscena.setOnMouseDragged(ev -> {
            double dx = ev.getX() - arrastreX;
            double dy = ev.getY() - arrastreY;
            arrastreX = ev.getX();
            arrastreY = ev.getY();
            vista3D.orbitar(dx * 0.008, -dy * 0.008);
            actualizarCamara();
        });
        subEscena.addEventFilter(ScrollEvent.SCROLL, ev -> {
            zoomSincronizado(ev.getDeltaY() > 0 ? 0.9 : 1.1);
            ev.consume();
        });
        return subEscena;
    }

    private void configurarInteraccion2D() {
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

        // Zoom sincronizado entre los viewports (T2.6, tema 3.10)
        lienzo.addEventFilter(ScrollEvent.SCROLL, ev -> {
            double[] centro = diagrama.transformacion.pixelAMundo(ev.getX(), ev.getY());
            diagrama.transformacion.zoom(ev.getDeltaY() > 0 ? 0.9 : 1.1, centro[0], centro[1]);
            zoomSincronizado(ev.getDeltaY() > 0 ? 0.9 : 1.1);
            ev.consume();
        });
        lienzoFocal.addEventFilter(ScrollEvent.SCROLL, ev -> {
            zoomSincronizado(ev.getDeltaY() > 0 ? 0.9 : 1.1);
            ev.consume();
        });
    }

    /** Zoom coordinado de los viewports (vista 3D, diagrama 2D y plano focal). */
    private void zoomSincronizado(double factor) {
        vista3D.hacerZoom(factor);
        planoFocal.zoom(factor);
        actualizarCamara();
        recalcular();
    }

    /** Carga la matriz afín de la cámara calculada por {@link VistaBanco3D} (sin gimbal lock). */
    private void actualizarCamara() {
        double[][] m = vista3D.matrizCamara();
        Affine af = new Affine();
        af.setMxx(m[0][0]);
        af.setMxy(m[0][1]);
        af.setMxz(m[0][2]);
        af.setTx(m[0][3]);
        af.setMyx(m[1][0]);
        af.setMyy(m[1][1]);
        af.setMyz(m[1][2]);
        af.setTy(m[1][3]);
        af.setMzx(m[2][0]);
        af.setMzy(m[2][1]);
        af.setMzz(m[2][2]);
        af.setTz(m[2][3]);
        camara.getTransforms().setAll(af);
    }

    // ---------- Recálculo en tiempo real ----------

    /** Recálculo con auto-ajuste de la ventana (al cambiar la estructura del banco). */
    private void ajustarYrecalcular() {
        segmentos = banco.trazar();
        diagrama.ajustarVentana(segmentos, banco.elementos);
        encuadrar3D();
        recalcular();
    }

    /** Encuadra la vista 3D sobre el conjunto de elementos del banco. */
    private void encuadrar3D() {
        double minX = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        for (ElementoOptico e : banco.elementos) {
            minX = Math.min(minX, e.posicion[0]);
            maxX = Math.max(maxX, e.posicion[0]);
        }
        if (!Double.isFinite(minX)) {
            return;
        }
        vista3D.centro = new double[]{(minX + maxX) / 2.0, 0.0, 0.0};
        vista3D.distanciaCamara = Math.max(150.0, (maxX - minX) * 1.4);
    }

    private void recalcular() {
        segmentos = banco.trazar();

        // Diagrama 2D (window-viewport + rayos marginales/principales)
        GraphicsContext gc = lienzo.getGraphicsContext2D();
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, ANCHO_2D, ALTO);
        for (DiagramaRayos2D.Trazo t : diagrama.generar(segmentos, banco.elementos)) {
            dibujarTrazo(gc, t);
        }
        dibujarLeyenda(gc);

        // Vista 3D (mismos haces como barras)
        mundo3D.getChildren().setAll(Visualizador3D.crearGrupo(segmentos).getChildren());

        // Mediciones + aberraciones + sensor + explicación (HU-4, HU-6, HU-7)
        String medidas = "Mediciones: añada una fuente y al menos una lente";
        mediciones = null;
        aberraciones = null;
        if (MedicionesOpticas.esMedible(banco)) {
            mediciones = MedicionesOpticas.calcular(banco);
            aberraciones = MapaAberraciones.calcular(banco);
            planoFocal.planoX = mediciones.posicionImagen;
            exposicionSensor();
            panelSensor.actualizar(aberraciones);
            explicacion.setText(ExplicacionTrazado.comoTexto(
                    ExplicacionTrazado.generar(banco, mediciones, aberraciones)));
            medidas = String.format(
                    "Imagen %s a %.1f mm del último elemento · Aumento ×%.2f · f efectiva %.1f mm · error paraxial vs trazado: %.2f%%",
                    mediciones.imagenReal ? "real" : "virtual", mediciones.distanciaImagen,
                    mediciones.aumentoLateral, mediciones.distanciaFocalEfectiva,
                    100.0 * mediciones.errorRelativo());
        }
        dibujarPlanoFocal();

        // Barra de estado
        estado.setText(String.format("Elementos: %d · Tramos de rayos: %d · Modo %s · %s",
                banco.elementos.size(), segmentos.size(),
                banco.motor.config.modoParaxialIdeal ? "paraxial ideal" : "real", medidas));
    }

    /** Expone los rayos trazados sobre el sensor colocado en el plano de imagen (HU-6). */
    private void exposicionSensor() {
        panelSensor.sensor.reiniciar();
        double[] posicionSensor = {mediciones.posicionImagen, 0.0, 0.0};
        double[] normalSensor = {1.0, 0.0, 0.0};
        for (SegmentoTrazado s : segmentos) {
            panelSensor.sensor.acumularRayo(s.rayo, s.longitud, posicionSensor, normalSensor);
        }
    }

    // ---------- Exportación (HU-7, T4.3) ----------

    private void exportar() {
        DirectoryChooser selector = new DirectoryChooser();
        selector.setTitle("Exportar diagrama, sensor y mediciones");
        File carpeta = selector.showDialog(escenario);
        if (carpeta == null) {
            return;
        }
        try {
            Path destino = carpeta.toPath();
            // PNG del diagrama de rayos
            int[][] pixelesDiagrama = Exportador.pixelesDe(lienzo.snapshot(null, null));
            Exportador.guardarPng(pixelesDiagrama, (int) lienzo.getWidth(), (int) lienzo.getHeight(),
                    destino.resolve("diagrama.png"));
            // PNG de la imagen del sensor
            if (mediciones != null && aberraciones != null) {
                int[][] pixelesSensor = panelSensor.mostrarFalsoColor
                        ? aberraciones.generarMapaFalsoColor(panelSensor.sensor)
                        : escalaDeGrises(panelSensor.sensor);
                Exportador.guardarPng(pixelesSensor, panelSensor.sensor.ancho, panelSensor.sensor.alto,
                        destino.resolve("sensor.png"));
                // JSON con las mediciones ópticas
                String json = Exportador.generarJson(mediciones, aberraciones,
                        banco.motor.config.modoParaxialIdeal ? "paraxial ideal" : "real", banco.elementos);
                Exportador.guardarTexto(json, destino.resolve("mediciones.json"));
            }
            estado.setText("Exportado en " + destino);
        } catch (java.io.IOException e) {
            estado.setText("Error al exportar: " + e.getMessage());
        }
    }

    private static int[][] escalaDeGrises(edu.graficacion.optica.analysis.SensorTensor sensor) {
        double maximo = sensor.radianciaMaxima();
        int[][] pixeles = new int[sensor.alto][sensor.ancho];
        for (int f = 0; f < sensor.alto; f++) {
            for (int c = 0; c < sensor.ancho; c++) {
                int gris = (int) Math.round(255.0 * (maximo > 0.0 ? sensor.radiancia[f][c] / maximo : 0.0));
                pixeles[f][c] = (gris << 16) | (gris << 8) | gris;
            }
        }
        return pixeles;
    }

    // ---------- Dibujo 2D ----------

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

    private void dibujarPlanoFocal() {
        GraphicsContext gc = lienzoFocal.getGraphicsContext2D();
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, ANCHO_FOCAL, ALTO);

        // Ejes de la sección (y = 0 y z = 0)
        double[] ejeY0 = planoFocal.transformacion.mundoAPixel(planoFocal.transformacion.mundoMinX, 0.0);
        double[] ejeY1 = planoFocal.transformacion.mundoAPixel(planoFocal.transformacion.mundoMaxX, 0.0);
        double[] ejeZ0 = planoFocal.transformacion.mundoAPixel(0.0, planoFocal.transformacion.mundoMinY);
        double[] ejeZ1 = planoFocal.transformacion.mundoAPixel(0.0, planoFocal.transformacion.mundoMaxY);
        gc.setStroke(Color.LIGHTGRAY);
        gc.setLineWidth(1.0);
        gc.strokeLine(ejeY0[0], ejeY0[1], ejeY1[0], ejeY1[1]);
        gc.strokeLine(ejeZ0[0], ejeZ0[1], ejeZ1[0], ejeZ1[1]);

        // Mancha (spot): cruces de los rayos con el plano de imagen
        List<PlanoFocal2D.Cruce> cruces = planoFocal.generar(segmentos);
        for (PlanoFocal2D.Cruce c : cruces) {
            double[] p = planoFocal.cruceAPixel(c);
            switch (c.clase) {
                case MARGINAL:
                    gc.setFill(Color.BLUE);
                    break;
                case PRINCIPAL:
                    gc.setFill(Color.ORANGE);
                    break;
                default:
                    gc.setFill(Color.LIGHTBLUE);
                    break;
            }
            gc.fillOval(p[0] - 2.0, p[1] - 2.0, 4.0, 4.0);
        }
        gc.setFill(Color.BLACK);
        gc.fillText(String.format("Plano de imagen x = %.1f mm · %d cruces", planoFocal.planoX, cruces.size()),
                10, ALTO - 12);
    }

    private void dibujarLeyenda(GraphicsContext gc) {
        gc.setFill(Color.BLACK);
        gc.fillText("Leyenda: azul = marginales · naranja = principales · celeste = ordinarios", 12, ALTO - 12);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
