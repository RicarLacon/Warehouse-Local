package org.example.avance2_proydcc.viewfx.navigation;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.avance2_proydcc.viewfx.controllersfx.CategoriaMenuController;
import org.example.avance2_proydcc.viewfx.controllersfx.DetalleOrdenCompraMenuController;
import org.example.avance2_proydcc.viewfx.controllersfx.EntityMenuController;
import org.example.avance2_proydcc.viewfx.controllersfx.MovimientosInventarioMenuController;
import org.example.avance2_proydcc.viewfx.controllersfx.OrdenesCompraMenuController;
import org.example.avance2_proydcc.viewfx.controllersfx.ProductosMenuController;
import org.example.avance2_proydcc.viewfx.controllersfx.ProveedoresMenuController;
import org.example.avance2_proydcc.viewfx.controllersfx.UsuariosMenuController;
import org.springframework.context.ConfigurableApplicationContext;

public final class SceneManager {

    private static Stage stage;
    private static ConfigurableApplicationContext springContext;
    private static final String APP_STYLESHEET = "/styles/app.css";

    private SceneManager() {
    }

    public static void init(Stage primaryStage, ConfigurableApplicationContext context) {
        stage = primaryStage;
        springContext = context;
    }

    public static void showMainMenu() { showView("/view/home-view.fxml", "Menú Principal"); }

    public static void showEntityMenu(String entityName) {
        try {
            FXMLLoader loader = buildLoader("/view/entity-menu-view.fxml");
            Parent root = loader.load();
            EntityMenuController controller = loader.getController();
            controller.setEntityName(entityName);
            setRoot(root, entityName);
        } catch (Exception error) {
            throw new RuntimeException("No fue posible cargar la vista de " + entityName, error);
        }
    }

    public static void showProductosMenu() { showManagedView("/view/productos-menu-view.fxml", ProductosMenuController.class, ProductosMenuController::cargarProductos, "Menú Productos"); }
    public static void showCategoriasMenu() { showManagedView("/view/categorias-menu-view.fxml", CategoriaMenuController.class, CategoriaMenuController::cargarCategorias, "Menú Categorías"); }
    public static void showProveedoresMenu() { showManagedView("/view/proveedores-menu-view.fxml", ProveedoresMenuController.class, ProveedoresMenuController::cargarProveedores, "Menú Proveedores"); }
    public static void showUsuariosMenu() { showManagedView("/view/usuarios-menu-view.fxml", UsuariosMenuController.class, UsuariosMenuController::cargarUsuarios, "Menú Usuarios"); }
    public static void showOrdenesCompraMenu() { showManagedView("/view/ordenes-compra-menu-view.fxml", OrdenesCompraMenuController.class, OrdenesCompraMenuController::cargarOrdenes, "Menú Órdenes de Compra"); }
    public static void showDetalleOrdenMenu() { showManagedView("/view/detalle-orden-menu-view.fxml", DetalleOrdenCompraMenuController.class, DetalleOrdenCompraMenuController::cargarDetalles, "Menú Detalle de Orden"); }
    public static void showMovimientosMenu() { showManagedView("/view/movimientos-menu-view.fxml", MovimientosInventarioMenuController.class, MovimientosInventarioMenuController::cargarMovimientos, "Menú Movimientos de Inventario"); }

    private static <T> void showManagedView(String fxmlPath, Class<T> type, java.util.function.Consumer<T> initFn, String title) {
        try {
            FXMLLoader loader = buildLoader(fxmlPath);
            Parent root = loader.load();
            T controller = loader.getController();
            initFn.accept(type.cast(controller));
            setRoot(root, title);
        } catch (Exception error) {
            throw new RuntimeException("No fue posible cargar la vista: " + fxmlPath, error);
        }
    }

    private static void showView(String fxmlPath, String title) {
        try {
            FXMLLoader loader = buildLoader(fxmlPath);
            Parent root = loader.load();
            setRoot(root, title);
        } catch (Exception error) {
            throw new RuntimeException("No fue posible cargar la vista: " + fxmlPath, error);
        }
    }

    private static FXMLLoader buildLoader(String fxmlPath) {
        FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(fxmlPath));
        loader.setControllerFactory(springContext::getBean);
        return loader;
    }

    private static void setRoot(Parent root, String title) {
        if (stage.getScene() == null) {
            Scene scene = new Scene(root, 1080, 620);
            scene.getStylesheets().add(SceneManager.class.getResource(APP_STYLESHEET).toExternalForm());
            stage.setScene(scene);
        } else {
            stage.getScene().setRoot(root);
            if (stage.getScene().getStylesheets().isEmpty()) {
                stage.getScene().getStylesheets().add(SceneManager.class.getResource(APP_STYLESHEET).toExternalForm());
            }
        }
        stage.setTitle(title);
        stage.show();
    }
}
