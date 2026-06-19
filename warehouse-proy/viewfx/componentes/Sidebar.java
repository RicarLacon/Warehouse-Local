package org.example.avance2_proydcc.viewfx.componentes;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class Sidebar extends VBox {

    private final Label tituloLabel;
    private final VBox menuBox;
    private final List<Boton> items;

    public Sidebar() {
        super(10);
        setPadding(new Insets(16));
        getStyleClass().add("sidebar");

        tituloLabel = new Label("Menu");
        tituloLabel.getStyleClass().add("sidebar-titulo");

        menuBox = new VBox(8);
        items = new ArrayList<>();

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        getChildren().addAll(tituloLabel, menuBox, spacer);
    }

    public Sidebar(String titulo) {
        this();
        setTitulo(titulo);
    }

    public void setTitulo(String titulo) {
        tituloLabel.setText(titulo == null ? "" : titulo);
    }

    public Boton addItem(String texto, Runnable accion) {
        Boton item = new Boton(texto).comoSecundario();
        item.setMaxWidth(Double.MAX_VALUE);
        item.setOnAction(event -> {
            seleccionar(item);
            if (accion != null) {
                accion.run();
            }
        });
        menuBox.getChildren().add(item);
        items.add(item);
        return item;
    }

    public void seleccionar(Boton itemSeleccionado) {
        for (Boton item : items) {
            item.getStyleClass().remove("activo");
        }
        itemSeleccionado.getStyleClass().add("activo");
    }
}
