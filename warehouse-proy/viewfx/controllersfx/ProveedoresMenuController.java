package org.example.avance2_proydcc.viewfx.controllersfx;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.example.avance2_proydcc.model.ProveedorModel;
import org.example.avance2_proydcc.service.ProveedorService;
import org.example.avance2_proydcc.viewfx.navigation.SceneManager;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Scope("prototype")
public class ProveedoresMenuController {

    private final ProveedorService proveedorService;

    public ProveedoresMenuController(ProveedorService proveedorService) {
        this.proveedorService = proveedorService;
    }

    @FXML private TextField txtId;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtBuscarId;

    @FXML private TableView<ProveedorModel> tblProveedores;
    @FXML private TableColumn<ProveedorModel, Integer> colId;
    @FXML private TableColumn<ProveedorModel, String> colNombre;
    @FXML private TableColumn<ProveedorModel, String> colTelefono;
    @FXML private TableColumn<ProveedorModel, String> colCorreo;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getId()).asObject());
        colNombre.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombre()));
        colTelefono.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTelefono()));
        colCorreo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCorreo()));

        tblProveedores.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                cargarFormulario(newV);
            }
        });
    }

    public void cargarProveedores() {
        tblProveedores.getItems().setAll(proveedorService.listar());
    }

    @FXML
    private void onGuardar() {
        try {
            ProveedorModel proveedor = leerFormulario();
            if (proveedor.getId() <= 0) {
                ProveedorModel creado = proveedorService.crear(proveedor);
                mostrarInfo("Proveedor creado con ID: " + creado.getId());
            } else if (proveedorService.actualizar(proveedor)) {
                mostrarInfo("Proveedor actualizado correctamente.");
            } else {
                mostrarAdvertencia("No se encontró el proveedor para actualizar.");
                return;
            }
            limpiarFormulario();
            cargarProveedores();
        } catch (IllegalArgumentException e) {
            mostrarAdvertencia(e.getMessage());
        } catch (RuntimeException e) {
            mostrarError("No fue posible guardar el proveedor: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        try {
            Integer id = obtenerIdEliminar();
            if (id == null) {
                mostrarAdvertencia("Seleccione un proveedor o escriba un ID.");
                return;
            }
            if (proveedorService.eliminar(id)) {
                mostrarInfo("Proveedor eliminado correctamente.");
            } else {
                mostrarAdvertencia("No se encontró un proveedor con ese ID.");
            }
            limpiarFormulario();
            cargarProveedores();
        } catch (IllegalArgumentException e) {
            mostrarAdvertencia(e.getMessage());
        } catch (RuntimeException e) {
            mostrarError("No fue posible eliminar el proveedor: " + e.getMessage());
        }
    }

    @FXML
    private void onBuscarPorId() {
        try {
            int id = parseEntero("ID de búsqueda", txtBuscarId.getText(), true);
            Optional<ProveedorModel> proveedor = proveedorService.buscarPorId(id);
            if (proveedor.isPresent()) {
                cargarFormulario(proveedor.get());
                seleccionarEnTabla(proveedor.get().getId());
            } else {
                mostrarAdvertencia("No existe un proveedor con ID " + id + ".");
            }
        } catch (IllegalArgumentException e) {
            mostrarAdvertencia(e.getMessage());
        } catch (RuntimeException e) {
            mostrarError("No fue posible buscar el proveedor: " + e.getMessage());
        }
    }

    @FXML private void onRefrescar() { cargarProveedores(); }
    @FXML private void onNuevo() { limpiarFormulario(); }
    @FXML private void onVolver() { SceneManager.showMainMenu(); }

    private ProveedorModel leerFormulario() {
        ProveedorModel p = new ProveedorModel();
        p.setId(parseEntero("ID", txtId.getText(), false));
        p.setNombre(textoRequerido("Nombre", txtNombre.getText()));
        p.setTelefono(textoRequerido("Teléfono", txtTelefono.getText()));
        p.setCorreo(textoRequerido("Correo", txtCorreo.getText()));
        return p;
    }

    private void cargarFormulario(ProveedorModel p) {
        txtId.setText(String.valueOf(p.getId()));
        txtNombre.setText(p.getNombre());
        txtTelefono.setText(p.getTelefono());
        txtCorreo.setText(p.getCorreo());
    }

    private void limpiarFormulario() {
        txtId.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        txtBuscarId.clear();
        tblProveedores.getSelectionModel().clearSelection();
    }

    private Integer obtenerIdEliminar() {
        ProveedorModel sel = tblProveedores.getSelectionModel().getSelectedItem();
        if (sel != null) return sel.getId();
        if (txtId.getText() == null || txtId.getText().trim().isEmpty()) return null;
        return parseEntero("ID", txtId.getText(), true);
    }

    private void seleccionarEnTabla(int id) {
        for (ProveedorModel p : tblProveedores.getItems()) {
            if (p.getId() == id) {
                tblProveedores.getSelectionModel().select(p);
                tblProveedores.scrollTo(p);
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
            if (obligatorio) throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
            return 0;
        }
        try { return Integer.parseInt(valor.trim()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("El campo " + campo + " debe ser un entero."); }
    }

    private void mostrarInfo(String m) { mostrarAlerta(Alert.AlertType.INFORMATION, "Información", m); }
    private void mostrarAdvertencia(String m) { mostrarAlerta(Alert.AlertType.WARNING, "Validación", m); }
    private void mostrarError(String m) { mostrarAlerta(Alert.AlertType.ERROR, "Error", m); }

    private void mostrarAlerta(Alert.AlertType t, String titulo, String mensaje) {
        Alert a = new Alert(t);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(mensaje);
        a.showAndWait();
    }
}
