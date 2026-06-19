package org.example.avance2_proydcc.viewfx.controllersfx;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.example.avance2_proydcc.model.ProductoModel;
import org.example.avance2_proydcc.service.ProductoService;
import org.example.avance2_proydcc.viewfx.navigation.SceneManager;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Scope("prototype")
public class ProductosMenuController {

    private final ProductoService productoService;

    public ProductosMenuController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @FXML
    private TextField txtId;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtDescripcion;
    @FXML
    private TextField txtPrecio;
    @FXML
    private TextField txtStock;
    @FXML
    private TextField txtStockMinimo;
    @FXML
    private TextField txtCategoriaId;
    @FXML
    private TextField txtProveedorId;
    @FXML
    private TextField txtBuscarId;

    @FXML
    private TableView<ProductoModel> tblProductos;
    @FXML
    private TableColumn<ProductoModel, Integer> colId;
    @FXML
    private TableColumn<ProductoModel, String> colCodigo;
    @FXML
    private TableColumn<ProductoModel, String> colNombre;
    @FXML
    private TableColumn<ProductoModel, Double> colPrecio;
    @FXML
    private TableColumn<ProductoModel, Integer> colStock;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getId()).asObject());
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colNombre.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombre()));
        colPrecio.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getPrecio()).asObject());
        colStock.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getStock()).asObject());

        tblProductos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                cargarFormulario(actual);
            }
        });
    }

    public void cargarProductos() {
        tblProductos.getItems().setAll(productoService.listar());
    }

    @FXML
    private void onGuardar() {
        try {
            ProductoModel producto = leerFormulario();
            boolean esNuevo = producto.getId() <= 0;

            if (esNuevo) {
                ProductoModel creado = productoService.crear(producto);
                mostrarInfo("Producto creado con ID: " + creado.getId());
            } else if (productoService.actualizar(producto)) {
                mostrarInfo("Producto actualizado correctamente.");
            } else {
                mostrarAdvertencia("No se encontro el producto para actualizar.");
                return;
            }

            limpiarFormulario();
            cargarProductos();
        } catch (IllegalArgumentException error) {
            mostrarAdvertencia(error.getMessage());
        } catch (RuntimeException error) {
            mostrarError("No fue posible guardar el producto: " + error.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        try {
            Integer id = obtenerIdParaEliminar();
            if (id == null) {
                mostrarAdvertencia("Seleccione un producto o escriba su ID para eliminar.");
                return;
            }

            if (productoService.eliminar(id)) {
                mostrarInfo("Producto eliminado correctamente.");
            } else {
                mostrarAdvertencia("No se encontró un producto con el ID ingresado.");
            }

            limpiarFormulario();
            cargarProductos();
        } catch (IllegalArgumentException error) {
            mostrarAdvertencia(error.getMessage());
        } catch (RuntimeException error) {
            mostrarError("No fue posible eliminar el producto: " + error.getMessage());
        }
    }

    @FXML
    private void onBuscarPorId() {
        try {
            int id = parseEntero("ID de busqueda", txtBuscarId.getText(), true);
            Optional<ProductoModel> producto = productoService.buscarPorId(id);
            if (producto.isPresent()) {
                cargarFormulario(producto.get());
                seleccionarEnTabla(producto.get().getId());
                mostrarInfo("Producto encontrado.");
            } else {
                mostrarAdvertencia("No existe un producto con ID " + id + ".");
            }
        } catch (IllegalArgumentException error) {
            mostrarAdvertencia(error.getMessage());
        } catch (RuntimeException error) {
            mostrarError("No se pudo buscar el producto: " + error.getMessage());
        }
    }

    @FXML
    private void onRefrescar() {
        cargarProductos();
    }

    @FXML
    private void onNuevo() {
        limpiarFormulario();
    }

    @FXML
    private void onVolver() {
        SceneManager.showMainMenu();
    }

    private ProductoModel leerFormulario() {
        ProductoModel producto = new ProductoModel();
        producto.setId(parseEntero("ID", txtId.getText(), false));
        producto.setCodigo(textoRequerido("Código", txtCodigo.getText()));
        producto.setNombre(textoRequerido("Nombre", txtNombre.getText()));
        producto.setDescripcion(textoRequerido("Descripción", txtDescripcion.getText()));
        producto.setPrecio(parseDouble("Precio", txtPrecio.getText()));
        producto.setStock(parseEntero("Stock", txtStock.getText(), true));
        producto.setStockMinimo(parseEntero("Stock mínimo", txtStockMinimo.getText(), true));
        producto.setCategoriaId(parseEntero("Categoria ID", txtCategoriaId.getText(), true));
        producto.setProveedorId(parseEntero("Proveedor ID", txtProveedorId.getText(), true));
        return producto;
    }

    private void cargarFormulario(ProductoModel producto) {
        txtId.setText(String.valueOf(producto.getId()));
        txtCodigo.setText(producto.getCodigo());
        txtNombre.setText(producto.getNombre());
        txtDescripcion.setText(producto.getDescripcion());
        txtPrecio.setText(String.valueOf(producto.getPrecio()));
        txtStock.setText(String.valueOf(producto.getStock()));
        txtStockMinimo.setText(String.valueOf(producto.getStockMinimo()));
        txtCategoriaId.setText(String.valueOf(producto.getCategoriaId()));
        txtProveedorId.setText(String.valueOf(producto.getProveedorId()));
    }

    private void limpiarFormulario() {
        txtId.clear();
        txtCodigo.clear();
        txtNombre.clear();
        txtDescripcion.clear();
        txtPrecio.clear();
        txtStock.clear();
        txtStockMinimo.clear();
        txtCategoriaId.clear();
        txtProveedorId.clear();
        txtBuscarId.clear();
        tblProductos.getSelectionModel().clearSelection();
    }

    private Integer obtenerIdParaEliminar() {
        ProductoModel seleccionado = tblProductos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            return seleccionado.getId();
        }
        String idTexto = txtId.getText();
        if (idTexto == null || idTexto.trim().isEmpty()) {
            return null;
        }
        return parseEntero("ID", idTexto, true);
    }

    private void seleccionarEnTabla(int idProducto) {
        for (ProductoModel producto : tblProductos.getItems()) {
            if (producto.getId() == idProducto) {
                tblProductos.getSelectionModel().select(producto);
                tblProductos.scrollTo(producto);
                return;
            }
        }
    }

    private String textoRequerido(String campo, String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    private int parseEntero(String campo, String valor, boolean obligatorio) {
        if (valor == null || valor.trim().isEmpty()) {
            if (obligatorio) {
                throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
            }
            return 0;
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("El campo " + campo + " debe ser un número entero.");
        }
    }

    private double parseDouble(String campo, String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        try {
            return Double.parseDouble(valor.trim());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("El campo " + campo + " debe un número decimal.");
        }
    }

    private void mostrarInfo(String mensaje) {
        mostrarAlerta(Alert.AlertType.INFORMATION, "Informacion", mensaje);
    }

    private void mostrarAdvertencia(String mensaje) {
        mostrarAlerta(Alert.AlertType.WARNING, "Validacion", mensaje);
    }

    private void mostrarError(String mensaje) {
        mostrarAlerta(Alert.AlertType.ERROR, "Error", mensaje);
    }

    private void mostrarAlerta(Alert.AlertType type, String titulo, String mensaje) {
        Alert alert = new Alert(type);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
