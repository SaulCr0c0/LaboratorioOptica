package edu.graficacion.optica.ui;

import edu.graficacion.optica.optics.BancoOptico;
import edu.graficacion.optica.optics.ElementoOptico;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Slider;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Panel de control del banco óptico (interfaz en español): alta/baja de
 * elementos, selección y edición de parámetros con recálculo en tiempo real.
 *
 * <p>HU-2 · Sprint 2 · Tareas T2.1, T2.2</p>
 */
public class PanelControl extends VBox {

    private final BancoOptico banco;
    private final Runnable alCambiar;
    private final Runnable alEstructurar;
    private final ListView<String> lista = new ListView<>();
    private final Label tituloPropiedades = new Label("Ningún elemento seleccionado");
    private boolean actualizando = false;

    // Editores de propiedades (compartidos; su visibilidad depende del tipo)
    private final Slider sPosX = slider(-250, 250, 0);
    private final Slider sPosY = slider(-50, 50, 0);
    private final Slider sFocal = slider(10, 500, 100);
    private final Slider sApertura = slider(1, 40, 10);
    private final Slider sIndice = slider(1.0, 2.5, 1.5);
    private final Slider sRayos = slider(3, 64, 17);

    public PanelControl(BancoOptico banco, Runnable alCambiar, Runnable alEstructurar) {
        this.banco = banco;
        this.alCambiar = alCambiar;
        this.alEstructurar = alEstructurar;
        setSpacing(8);
        setPadding(new Insets(10));

        getChildren().add(new Label("Banco óptico virtual"));
        lista.setPrefHeight(140);
        lista.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> alSeleccionar());
        getChildren().add(lista);

        // Alta de elementos (T2.1)
        HBox botonesAlta = new HBox(4);
        botonesAlta.getChildren().add(boton("＋ Lente", () -> agregarYavisar(ElementoOptico.crearLente(
                posicionSugerida(), 100.0, 15.0, 1.5, 4.0))));
        botonesAlta.getChildren().add(boton("＋ Delgada", () -> agregarYavisar(ElementoOptico.crearLenteDelgada(
                posicionSugerida(), 100.0, 20.0))));
        botonesAlta.getChildren().add(boton("＋ Espejo", () -> agregarYavisar(ElementoOptico.crearEspejo(
                posicionSugerida(), 20.0))));
        getChildren().add(botonesAlta);

        HBox botonesAlta2 = new HBox(4);
        botonesAlta2.getChildren().add(boton("＋ Diafragma", () -> agregarYavisar(ElementoOptico.crearDiafragma(
                posicionSugerida(), 5.0, 15.0))));
        botonesAlta2.getChildren().add(boton("＋ Fuente", () -> agregarYavisar(ElementoOptico.crearFuente(
                posicionSugerida(), 17, 10.0))));
        botonesAlta2.getChildren().add(boton("🗑 Eliminar", this::eliminarSeleccionado));
        getChildren().add(botonesAlta2);

        // Presets (T2.5, T3.1)
        HBox presets = new HBox(4);
        presets.getChildren().add(boton("Preset: lente delgada", () -> copiarDesde(BancoOptico.presetLenteDelgada())));
        presets.getChildren().add(boton("Preset: microscopio", () -> copiarDesde(BancoOptico.presetMicroscopio())));
        presets.getChildren().add(boton("Escena de prueba", () -> copiarDesde(BancoOptico.escenaPruebaS1())));
        getChildren().add(presets);

        // Modo de trazado: paraxial ideal vs. óptica real (T3.3)
        HBox modoTrazado = new HBox(8);
        modoTrazado.getChildren().add(new Label("Modo:"));
        ComboBox<String> modo = new ComboBox<>();
        modo.getItems().addAll("Paraxial ideal", "Real");
        modo.setValue("Paraxial ideal");
        modo.valueProperty().addListener((o, a, b) -> {
            banco.motor.config.modoParaxialIdeal = "Paraxial ideal".equals(b);
            alCambiar.run();
        });
        modoTrazado.getChildren().add(modo);
        getChildren().add(modoTrazado);

        // Apertura del sistema: observar la variación de aberraciones (T4.6)
        GridPane apertura = new GridPane();
        apertura.setHgap(6);
        apertura.add(new Label("Apertura del sistema (mm)"), 0, 0);
        Slider sAperturaSistema = slider(0.5, 6.0, 2.0);
        sAperturaSistema.valueProperty().addListener((o, a, b) -> {
            banco.ajustarApertura(b.doubleValue());
            alCambiar.run();
        });
        apertura.add(sAperturaSistema, 1, 0);
        getChildren().add(apertura);

        // Panel de propiedades del elemento seleccionado (T2.2)
        getChildren().add(tituloPropiedades);
        GridPane propiedades = new GridPane();
        propiedades.setHgap(6);
        propiedades.setVgap(4);
        propiedades.add(new Label("Posición X (mm)"), 0, 0);
        propiedades.add(sPosX, 1, 0);
        propiedades.add(new Label("Posición Y (mm)"), 0, 1);
        propiedades.add(sPosY, 1, 1);
        propiedades.add(new Label("Distancia focal (mm)"), 0, 2);
        propiedades.add(sFocal, 1, 2);
        propiedades.add(new Label("Apertura (mm)"), 0, 3);
        propiedades.add(sApertura, 1, 3);
        propiedades.add(new Label("Índice n"), 0, 4);
        propiedades.add(sIndice, 1, 4);
        propiedades.add(new Label("Nº de rayos"), 0, 5);
        propiedades.add(sRayos, 1, 5);
        getChildren().add(propiedades);

        conectarEditores();
        refrescar();
    }

    /** Reconstruye la lista y el editor de propiedades (tras cambios estructurales). */
    public final void refrescar() {
        actualizando = true;
        lista.getItems().clear();
        for (ElementoOptico e : banco.elementos) {
            lista.getItems().add(descripcion(e));
        }
        if (banco.seleccionado != null) {
            int i = banco.elementos.indexOf(banco.seleccionado);
            if (i >= 0) {
                lista.getSelectionModel().select(i);
            }
        }
        cargarPropiedades();
        actualizando = false;
    }

    // ---------- Internos ----------

    private void alSeleccionar() {
        if (actualizando) {
            return;
        }
        int i = lista.getSelectionModel().getSelectedIndex();
        banco.seleccionar(i >= 0 && i < banco.elementos.size() ? banco.elementos.get(i) : null);
        cargarPropiedades();
        alCambiar.run();
    }

    private void cargarPropiedades() {
        ElementoOptico e = banco.seleccionado;
        actualizando = true;
        if (e == null) {
            tituloPropiedades.setText("Ningún elemento seleccionado");
        } else {
            tituloPropiedades.setText("Propiedades: " + descripcion(e));
            sPosX.setValue(e.posicion[0]);
            sPosY.setValue(e.posicion[1]);
            sFocal.setValue(e.distanciaFocal);
            sApertura.setValue(e.tipo == ElementoOptico.Tipo.DIAFRAGMA
                    ? e.radioOrificio : e.superficieDelantera.radioApertura);
            sIndice.setValue(e.superficieDelantera.indiceInterno);
            sRayos.setValue(e.numRayos);

            boolean lente = e.tipo == ElementoOptico.Tipo.LENTE || e.tipo == ElementoOptico.Tipo.LENTE_DELGADA;
            sFocal.setDisable(!lente);
            sIndice.setDisable(e.tipo != ElementoOptico.Tipo.LENTE);
            sRayos.setDisable(e.tipo != ElementoOptico.Tipo.FUENTE);
        }
        actualizando = false;
    }

    private void conectarEditores() {
        sPosX.valueProperty().addListener((o, a, b) -> aplicar(e -> e.posicion[0] = b.doubleValue()));
        sPosY.valueProperty().addListener((o, a, b) -> aplicar(e -> e.posicion[1] = b.doubleValue()));
        sFocal.valueProperty().addListener((o, a, b) -> aplicar(e -> e.distanciaFocal = b.doubleValue()));
        sApertura.valueProperty().addListener((o, a, b) -> aplicar(e -> {
            if (e.tipo == ElementoOptico.Tipo.DIAFRAGMA) {
                e.radioOrificio = b.doubleValue();
            } else {
                e.superficieDelantera.radioApertura = b.doubleValue();
                e.superficieTrasera.radioApertura = b.doubleValue();
            }
        }));
        sIndice.valueProperty().addListener((o, a, b) -> aplicar(e -> {
            e.superficieDelantera.indiceInterno = b.doubleValue();
            e.superficieTrasera.indiceInterno = b.doubleValue();
        }));
        sRayos.valueProperty().addListener((o, a, b) -> aplicar(e -> e.numRayos = (int) Math.round(b.doubleValue())));
    }

    private void aplicar(java.util.function.Consumer<ElementoOptico> cambio) {
        if (actualizando || banco.seleccionado == null) {
            return;
        }
        cambio.accept(banco.seleccionado);
        tituloPropiedades.setText("Propiedades: " + descripcion(banco.seleccionado));
        alCambiar.run();
    }

    private void copiarDesde(BancoOptico otro) {
        banco.elementos.clear();
        banco.elementos.addAll(otro.elementos);
        banco.seleccionar(banco.elementos.isEmpty() ? null : banco.elementos.get(1 % banco.elementos.size()));
        refrescar();
        alEstructurar.run();
    }

    private void agregarYavisar(ElementoOptico e) {
        banco.agregar(e);
        refrescar();
        alEstructurar.run();
    }

    private void eliminarSeleccionado() {
        if (banco.seleccionado != null) {
            banco.eliminar(banco.seleccionado);
            refrescar();
            alEstructurar.run();
        }
    }

    private double posicionSugerida() {
        return banco.elementos.isEmpty() ? 0.0
                : banco.elementos.get(banco.elementos.size() - 1).posicion[0] + 50.0;
    }

    private static String descripcion(ElementoOptico e) {
        String tipo;
        switch (e.tipo) {
            case LENTE:
                tipo = "Lente";
                break;
            case LENTE_DELGADA:
                tipo = "Lente delgada";
                break;
            case ESPEJO:
                tipo = "Espejo";
                break;
            case DIAFRAGMA:
                tipo = "Diafragma";
                break;
            default:
                tipo = "Fuente";
                break;
        }
        return String.format("%s en x = %.0f mm", tipo, e.posicion[0]);
    }

    private static Slider slider(double min, double max, double valor) {
        Slider s = new Slider(min, max, valor);
        s.setPrefWidth(140);
        return s;
    }

    private static Button boton(String texto, Runnable accion) {
        Button b = new Button(texto);
        b.setOnAction(e -> accion.run());
        return b;
    }
}
