package org.example.avance2_proydcc.viewfx.componentes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class PanelFormulario extends VBox {

    private final EtiquetaTitulo titulo;
    private final GridPane formularioGrid;
    private final HBox accionesBox;
    private int filaActual;

    public PanelFormulario() {
        super(12);
        setPadding(new Insets(16));
        getStyleClass().add("panel-formulario");

        titulo = new EtiquetaTitulo();

        formularioGrid = new GridPane();
        formularioGrid.setHgap(10);
        formularioGrid.setVgap(10);

        ColumnConstraints colEtiqueta = new ColumnConstraints();
        colEtiqueta.setMinWidth(150);
        colEtiqueta.setPrefWidth(180);

        ColumnConstraints colCampo = new ColumnConstraints();
        colCampo.setHgrow(Priority.ALWAYS);
        colCampo.setFillWidth(true);

        formularioGrid.getColumnConstraints().addAll(colEtiqueta, colCampo);

        accionesBox = new HBox(8);
        accionesBox.setAlignment(Pos.CENTER_RIGHT);

        getChildren().addAll(titulo, formularioGrid, accionesBox);
    }

    public PanelFormulario(String tituloTexto) {
        this();
        setTitulo(tituloTexto);
    }

    public void setTitulo(String texto) {
        titulo.setText(texto == null ? "" : texto);
    }

    public void addCampo(String etiqueta, Node campo) {
        Label label = new Label(etiqueta);
        label.getStyleClass().add("label-campo");

        GridPane.setHgrow(campo, Priority.ALWAYS);
        formularioGrid.add(label, 0, filaActual);
        formularioGrid.add(campo, 1, filaActual);
        filaActual++;
    }

    public void addAccion(Node accion) {
        accionesBox.getChildren().add(accion);
    }
}
