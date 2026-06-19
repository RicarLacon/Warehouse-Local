package org.example.avance2_proydcc.viewfx.componentes;

import javafx.scene.control.TextField;

public class CampoTexto extends TextField {

    public CampoTexto() {
        super();
        getStyleClass().add("campo-texto");
    }

    public CampoTexto(String placeholder) {
        this();
        setPromptText(placeholder);
    }

    public String valorLimpio() {
        return getText() == null ? "" : getText().trim();
    }

    public boolean estaVacio() {
        return valorLimpio().isEmpty();
    }
}
