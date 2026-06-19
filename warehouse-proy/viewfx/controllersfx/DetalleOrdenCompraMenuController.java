package org.example.avance2_proydcc.viewfx.controllersfx;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.example.avance2_proydcc.model.DetalleOrdenCompraModel;
import org.example.avance2_proydcc.service.DetalleOrdenCompraService;
import org.example.avance2_proydcc.viewfx.navigation.SceneManager;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Scope("prototype")
public class DetalleOrdenCompraMenuController {

    private final DetalleOrdenCompraService detalleOrdenCompraService;

    public DetalleOrdenCompraMenuController(DetalleOrdenCompraService detalleOrdenCompraService) {
        this.detalleOrdenCompraService = detalleOrdenCompraService;
    }

    @FXML private TextField txtId;
    @FXML private TextField txtOrdenCompraId;
    @FXML private TextField txtProductoId;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtDetalle;
    @FXML private TextField txtBuscarId;

    @FXML private TableView<DetalleOrdenCompraModel> tblDetalles;
    @FXML private TableColumn<DetalleOrdenCompraModel, Integer> colId;
    @FXML private TableColumn<DetalleOrdenCompraModel, Integer> colOrdenCompraId;
    @FXML private TableColumn<DetalleOrdenCompraModel, Integer> colProductoId;
    @FXML private TableColumn<DetalleOrdenCompraModel, Integer> colCantidad;
    @FXML private TableColumn<DetalleOrdenCompraModel, String> colDetalle;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()).asObject());
        colOrdenCompraId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getOrdenCompraId()).asObject());
        colProductoId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getProductoId()).asObject());
        colCantidad.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidad()).asObject());
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));

        tblDetalles.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> { if (n != null) cargarFormulario(n); });
    }

    public void cargarDetalles() { tblDetalles.getItems().setAll(detalleOrdenCompraService.listar()); }

    @FXML
    private void onGuardar() {
        try {
            DetalleOrdenCompraModel d = leerFormulario();
            if (d.getId() <= 0) {
                DetalleOrdenCompraModel creado = detalleOrdenCompraService.crear(d);
                mostrarInfo("Detalle creado con ID: " + creado.getId());
            } else if (detalleOrdenCompraService.actualizar(d)) {
                mostrarInfo("Detalle actualizado correctamente.");
            } else {
                mostrarAdvertencia("No se encontró el detalle para actualizar.");
                return;
            }
            limpiarFormulario();
            cargarDetalles();
        } catch (IllegalArgumentException e) {
            mostrarAdvertencia(e.getMessage());
        } catch (RuntimeException e) {
            mostrarError("No fue posible guardar el detalle: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        try {
            Integer id = obtenerIdEliminar();
            if (id == null) { mostrarAdvertencia("Seleccione un detalle o escriba un ID."); return; }
            if (detalleOrdenCompraService.eliminar(id)) mostrarInfo("Detalle eliminado correctamente.");
            else mostrarAdvertencia("No se encontró un detalle con ese ID.");
            limpiarFormulario();
            cargarDetalles();
        } catch (IllegalArgumentException e) {
            mostrarAdvertencia(e.getMessage());
        } catch (RuntimeException e) {
            mostrarError("No fue posible eliminar el detalle: " + e.getMessage());
        }
    }

    @FXML
    private void onBuscarPorId() {
        try {
            int id = parseEntero("ID de búsqueda", txtBuscarId.getText(), true);
            Optional<DetalleOrdenCompraModel> d = detalleOrdenCompraService.buscarPorId(id);
            if (d.isPresent()) { cargarFormulario(d.get()); seleccionarEnTabla(d.get().getId()); }
            else mostrarAdvertencia("No existe un detalle con ID " + id + ".");
        } catch (IllegalArgumentException e) {
            mostrarAdvertencia(e.getMessage());
        } catch (RuntimeException e) {
            mostrarError("No fue posible buscar el detalle: " + e.getMessage());
        }
    }

    @FXML private void onRefrescar() { cargarDetalles(); }
    @FXML private void onNuevo() { limpiarFormulario(); }
    @FXML private void onVolver() { SceneManager.showMainMenu(); }

    private DetalleOrdenCompraModel leerFormulario() {
        DetalleOrdenCompraModel d = new DetalleOrdenCompraModel();
        d.setId(parseEntero("ID", txtId.getText(), false));
        d.setOrdenCompraId(parseEntero("ID de orden", txtOrdenCompraId.getText(), true));
        d.setProductoId(parseEntero("ID de producto", txtProductoId.getText(), true));
        d.setCantidad(parseEntero("Cantidad", txtCantidad.getText(), true));
        d.setDetalle(textoRequerido("Detalle", txtDetalle.getText()));
        return d;
    }

    private void cargarFormulario(DetalleOrdenCompraModel d) {
        txtId.setText(String.valueOf(d.getId()));
        txtOrdenCompraId.setText(String.valueOf(d.getOrdenCompraId()));
        txtProductoId.setText(String.valueOf(d.getProductoId()));
        txtCantidad.setText(String.valueOf(d.getCantidad()));
        txtDetalle.setText(d.getDetalle());
    }

    private void limpiarFormulario() {
        txtId.clear(); txtOrdenCompraId.clear(); txtProductoId.clear(); txtCantidad.clear(); txtDetalle.clear(); txtBuscarId.clear();
        tblDetalles.getSelectionModel().clearSelection();
    }

    private Integer obtenerIdEliminar() {
        DetalleOrdenCompraModel s = tblDetalles.getSelectionModel().getSelectedItem();
        if (s != null) return s.getId();
        if (txtId.getText() == null || txtId.getText().trim().isEmpty()) return null;
        return parseEntero("ID", txtId.getText(), true);
    }

    private void seleccionarEnTabla(int id) {
        for (DetalleOrdenCompraModel d : tblDetalles.getItems()) if (d.getId() == id) { tblDetalles.getSelectionModel().select(d); tblDetalles.scrollTo(d); return; }
    }

    private String textoRequerido(String campo, String valor) {
        if (valor == null || valor.trim().isEmpty()) throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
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
        Alert a = new Alert(t); a.setTitle(titulo); a.setHeaderText(null); a.setContentText(mensaje); a.showAndWait();
    }
}
