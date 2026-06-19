package org.example.avance2_proydcc.viewfx.componentes;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class Header extends HBox {

    private final EtiquetaTitulo tituloLabel;
    private final Label subtituloLabel;
    private final HBox accionesBox;

    public Header() {
        super(12);
        setAlignment(Pos.CENTER_LEFT);
        getStyleClass().add("header");

        tituloLabel = new EtiquetaTitulo();

        subtituloLabel = new Label();
        subtituloLabel.getStyleClass().add("subtitulo");
        subtituloLabel.setManaged(false);
        subtituloLabel.setVisible(false);

        VBox textosBox = new VBox(4, tituloLabel, subtituloLabel);
        HBox.setHgrow(textosBox, Priority.ALWAYS);

        accionesBox = new HBox(8);
        accionesBox.setAlignment(Pos.CENTER_RIGHT);

        getChildren().addAll(textosBox, accionesBox);
    }

    public Header(String titulo) {
        this();
        setTitulo(titulo);
    }

    public void setTitulo(String titulo) {
        tituloLabel.setText(titulo);
    }

    public void setSubtitulo(String subtitulo) {
        boolean mostrar = subtitulo != null && !subtitulo.isBlank();
        subtituloLabel.setText(mostrar ? subtitulo : "");
        subtituloLabel.setManaged(mostrar);
        subtituloLabel.setVisible(mostrar);
    }

    public void addAccion(Node accion) {
        accionesBox.getChildren().add(accion);
    }
}
