package org.example.avance2_proydcc.viewfx.componentes;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.layout.VBox;

public class Card extends VBox {

    public Card() {
        super(10);
        setPadding(new Insets(16));
        getStyleClass().add("card");
    }

    public Card(Node... contenido) {
        this();
        getChildren().addAll(contenido);
    }
}
