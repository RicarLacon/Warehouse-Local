package org.example.avance2_proydcc.viewfx.controllersfx;

import javafx.fxml.FXML;
import org.example.avance2_proydcc.viewfx.navigation.SceneManager;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class MainMenuController {

    @FXML private void openCategorias() { SceneManager.showCategoriasMenu(); }
    @FXML private void openProductos() { SceneManager.showProductosMenu(); }
    @FXML private void openProveedores() { SceneManager.showProveedoresMenu(); }
    @FXML private void openUsuarios() { SceneManager.showUsuariosMenu(); }
    @FXML private void openOrdenesCompra() { SceneManager.showOrdenesCompraMenu(); }
    @FXML private void openDetalleOrdenCompra() { SceneManager.showDetalleOrdenMenu(); }
    @FXML private void openMovimientosInventario() { SceneManager.showMovimientosMenu(); }
}
