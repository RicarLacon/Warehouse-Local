package org.example.avance2_proydcc.viewfx.controllersfx;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.example.avance2_proydcc.viewfx.navigation.SceneManager;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class EntityMenuController {

    @FXML
    private Label titleLabel;

    @FXML
    private Label hintLabel;

    public void setEntityName(String entityName) {
        titleLabel.setText("Menu de " + entityName);
        hintLabel.setText("Aqui puedes conectar CRUD de " + entityName + " con tus services.");
    }

    @FXML
    private void goBack() {
        SceneManager.showMainMenu();
    }
}
