package org.example.avance2_proydcc.viewfx.componentes;

import javafx.scene.control.Button;

public class Boton extends Button {

    public Boton() {
        super();
        getStyleClass().add("boton");
    }

    public Boton(String texto) {
        this();
        setText(texto);
    }

    public Boton comoPrimario() {
        getStyleClass().add("boton-primario");
        return this;
    }

    public Boton comoSecundario() {
        getStyleClass().add("boton-secundario");
        return this;
    }
}
