package org.example.avance2_proydcc.viewfx.componentes;

import javafx.scene.control.Label;

public class EtiquetaTitulo extends Label {

    public EtiquetaTitulo() {
        super();
        getStyleClass().add("titulo");
    }

    public EtiquetaTitulo(String texto) {
        this();
        setText(texto);
    }
}
