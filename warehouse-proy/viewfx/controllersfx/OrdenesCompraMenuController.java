package org.example.avance2_proydcc.viewfx.controllersfx;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.example.avance2_proydcc.model.OrdenesCompraModel;
import org.example.avance2_proydcc.service.OrdenesCompraService;
import org.example.avance2_proydcc.viewfx.navigation.SceneManager;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Component
@Scope("prototype")
public class OrdenesCompraMenuController {

    private static final DateTimeFormatter FECHA_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final OrdenesCompraService ordenesCompraService;

    public OrdenesCompraMenuController(OrdenesCompraService ordenesCompraService) {
        this.ordenesCompraService = ordenesCompraService;
    }

    @FXML private TextField txtId;
    @FXML private TextField txtProveedorId;
    @FXML private TextField txtUsuarioId;
    @FXML private DatePicker dpFechaRealizacion;
    @FXML private TextField txtEstado;
    @FXML private TextField txtBuscarId;

    @FXML private TableView<OrdenesCompraModel> tblOrdenes;
    @FXML private TableColumn<OrdenesCompraModel, Integer> colId;
    @FXML private TableColumn<OrdenesCompraModel, Integer> colProveedorId;
    @FXML private TableColumn<OrdenesCompraModel, Integer> colUsuarioId;
    @FXML private TableColumn<OrdenesCompraModel, Timestamp> colFechaRealizacion;
    @FXML private TableColumn<OrdenesCompraModel, String> colEstado;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()).asObject());
        colProveedorId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getProveedorId()).asObject());
        colUsuarioId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getUsuarioId()).asObject());
        colFechaRealizacion.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getFechaRealizacion()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));

        colFechaRealizacion.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Timestamp item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toLocalDateTime().format(FECHA_FORMATTER));
            }
        });

        dpFechaRealizacion.setValue(LocalDate.now());
        dpFechaRealizacion.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setDisable(empty || item.isAfter(LocalDate.now()));
            }
        });

        tblOrdenes.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> { if (n != null) cargarFormulario(n); });
    }

    public void cargarOrdenes() { tblOrdenes.getItems().setAll(ordenesCompraService.listar()); }

    @FXML
    private void onGuardar() {
        try {
            OrdenesCompraModel orden = leerFormulario();
            if (orden.getId() <= 0) {
                OrdenesCompraModel creada = ordenesCompraService.crear(orden);
                mostrarInfo("Orden creada con ID: " + creada.getId());
            } else if (ordenesCompraService.actualizar(orden)) {
                mostrarInfo("Orden actualizada correctamente.");
            } else {
                mostrarAdvertencia("No se encontró la orden para actualizar.");
                return;
            }
            limpiarFormulario();
            cargarOrdenes();
        } catch (IllegalArgumentException e) {
            mostrarAdvertencia(e.getMessage());
        } catch (RuntimeException e) {
            mostrarError("No fue posible guardar la orden: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        try {
            Integer id = obtenerIdEliminar();
            if (id == null) { mostrarAdvertencia("Seleccione una orden o escriba un ID."); return; }
            if (ordenesCompraService.eliminar(id)) mostrarInfo("Orden eliminada correctamente.");
            else mostrarAdvertencia("No se encontró una orden con ese ID.");
            limpiarFormulario();
            cargarOrdenes();
        } catch (IllegalArgumentException e) {
            mostrarAdvertencia(e.getMessage());
        } catch (RuntimeException e) {
            mostrarError("No fue posible eliminar la orden: " + e.getMessage());
        }
    }

    @FXML
    private void onBuscarPorId() {
        try {
            int id = parseEntero("ID de búsqueda", txtBuscarId.getText(), true);
            Optional<OrdenesCompraModel> orden = ordenesCompraService.buscarPorId(id);
            if (orden.isPresent()) { cargarFormulario(orden.get()); seleccionarEnTabla(orden.get().getId()); }
            else mostrarAdvertencia("No existe una orden con ID " + id + ".");
        } catch (IllegalArgumentException e) {
            mostrarAdvertencia(e.getMessage());
        } catch (RuntimeException e) {
            mostrarError("No fue posible buscar la orden: " + e.getMessage());
        }
    }

    @FXML private void onRefrescar() { cargarOrdenes(); }
    @FXML private void onNuevo() { limpiarFormulario(); }
    @FXML private void onVolver() { SceneManager.showMainMenu(); }

    private OrdenesCompraModel leerFormulario() {
        OrdenesCompraModel o = new OrdenesCompraModel();
        o.setId(parseEntero("ID", txtId.getText(), false));
        o.setProveedorId(parseEntero("ID de proveedor", txtProveedorId.getText(), true));
        o.setUsuarioId(parseEntero("ID de usuario", txtUsuarioId.getText(), true));
        o.setFechaRealizacion(timestampRequerido(dpFechaRealizacion.getValue()));
        o.setEstado(textoRequerido("Estado", txtEstado.getText()));
        return o;
    }

    private Timestamp timestampRequerido(LocalDate fecha) {
        if (fecha == null) throw new IllegalArgumentException("La fecha de realización es obligatoria.");
        if (fecha.isAfter(LocalDate.now())) throw new IllegalArgumentException("La fecha de realización no puede ser futura.");
        return Timestamp.valueOf(LocalDateTime.of(fecha, LocalTime.now()));
    }

    private void cargarFormulario(OrdenesCompraModel o) {
        txtId.setText(String.valueOf(o.getId()));
        txtProveedorId.setText(String.valueOf(o.getProveedorId()));
        txtUsuarioId.setText(String.valueOf(o.getUsuarioId()));
        dpFechaRealizacion.setValue(o.getFechaRealizacion() == null ? null : o.getFechaRealizacion().toLocalDateTime().toLocalDate());
        txtEstado.setText(o.getEstado());
    }

    private void limpiarFormulario() {
        txtId.clear(); txtProveedorId.clear(); txtUsuarioId.clear(); txtEstado.clear(); txtBuscarId.clear();
        dpFechaRealizacion.setValue(LocalDate.now());
        tblOrdenes.getSelectionModel().clearSelection();
    }

    private Integer obtenerIdEliminar() {
        OrdenesCompraModel s = tblOrdenes.getSelectionModel().getSelectedItem();
        if (s != null) return s.getId();
        if (txtId.getText() == null || txtId.getText().trim().isEmpty()) return null;
        return parseEntero("ID", txtId.getText(), true);
    }

    private void seleccionarEnTabla(int id) {
        for (OrdenesCompraModel o : tblOrdenes.getItems()) if (o.getId() == id) { tblOrdenes.getSelectionModel().select(o); tblOrdenes.scrollTo(o); return; }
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
