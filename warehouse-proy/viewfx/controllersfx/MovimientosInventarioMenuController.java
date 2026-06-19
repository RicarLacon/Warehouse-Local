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
import org.example.avance2_proydcc.model.MovimientosInventarioModel;
import org.example.avance2_proydcc.service.MovimientosInventarioService;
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
public class MovimientosInventarioMenuController {

    private static final DateTimeFormatter FECHA_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final MovimientosInventarioService movimientosInventarioService;

    public MovimientosInventarioMenuController(MovimientosInventarioService movimientosInventarioService) {
        this.movimientosInventarioService = movimientosInventarioService;
    }

    @FXML private TextField txtId;
    @FXML private TextField txtProductoId;
    @FXML private TextField txtUsuarioId;
    @FXML private TextField txtTipo;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtMotivo;
    @FXML private DatePicker dpFechaRealizacion;
    @FXML private TextField txtBuscarId;

    @FXML private TableView<MovimientosInventarioModel> tblMovimientos;
    @FXML private TableColumn<MovimientosInventarioModel, Integer> colId;
    @FXML private TableColumn<MovimientosInventarioModel, Integer> colProductoId;
    @FXML private TableColumn<MovimientosInventarioModel, Integer> colUsuarioId;
    @FXML private TableColumn<MovimientosInventarioModel, String> colTipo;
    @FXML private TableColumn<MovimientosInventarioModel, Integer> colCantidad;
    @FXML private TableColumn<MovimientosInventarioModel, String> colMotivo;
    @FXML private TableColumn<MovimientosInventarioModel, Timestamp> colFechaRealizacion;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()).asObject());
        colProductoId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getProductoId()).asObject());
        colUsuarioId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getUsuarioId()).asObject());
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCantidad.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidad()).asObject());
        colMotivo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMotivo()));
        colFechaRealizacion.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getFechaRealizacion()));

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

        tblMovimientos.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> { if (n != null) cargarFormulario(n); });
    }

    public void cargarMovimientos() { tblMovimientos.getItems().setAll(movimientosInventarioService.listar()); }

    @FXML
    private void onGuardar() {
        try {
            MovimientosInventarioModel m = leerFormulario();
            if (m.getId() <= 0) {
                MovimientosInventarioModel creado = movimientosInventarioService.crear(m);
                mostrarInfo("Movimiento creado con ID: " + creado.getId());
            } else if (movimientosInventarioService.actualizar(m)) {
                mostrarInfo("Movimiento actualizado correctamente.");
            } else {
                mostrarAdvertencia("No se encontró el movimiento para actualizar.");
                return;
            }
            limpiarFormulario();
            cargarMovimientos();
        } catch (IllegalArgumentException e) {
            mostrarAdvertencia(e.getMessage());
        } catch (RuntimeException e) {
            mostrarError("No fue posible guardar el movimiento: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        try {
            Integer id = obtenerIdEliminar();
            if (id == null) { mostrarAdvertencia("Seleccione un movimiento o escriba un ID."); return; }
            if (movimientosInventarioService.eliminar(id)) mostrarInfo("Movimiento eliminado correctamente.");
            else mostrarAdvertencia("No se encontró un movimiento con ese ID.");
            limpiarFormulario();
            cargarMovimientos();
        } catch (IllegalArgumentException e) {
            mostrarAdvertencia(e.getMessage());
        } catch (RuntimeException e) {
            mostrarError("No fue posible eliminar el movimiento: " + e.getMessage());
        }
    }

    @FXML
    private void onBuscarPorId() {
        try {
            int id = parseEntero("ID de búsqueda", txtBuscarId.getText(), true);
            Optional<MovimientosInventarioModel> m = movimientosInventarioService.buscarPorId(id);
            if (m.isPresent()) { cargarFormulario(m.get()); seleccionarEnTabla(m.get().getId()); }
            else mostrarAdvertencia("No existe un movimiento con ID " + id + ".");
        } catch (IllegalArgumentException e) {
            mostrarAdvertencia(e.getMessage());
        } catch (RuntimeException e) {
            mostrarError("No fue posible buscar el movimiento: " + e.getMessage());
        }
    }

    @FXML private void onRefrescar() { cargarMovimientos(); }
    @FXML private void onNuevo() { limpiarFormulario(); }
    @FXML private void onVolver() { SceneManager.showMainMenu(); }

    private MovimientosInventarioModel leerFormulario() {
        MovimientosInventarioModel m = new MovimientosInventarioModel();
        m.setId(parseEntero("ID", txtId.getText(), false));
        m.setProductoId(parseEntero("ID de producto", txtProductoId.getText(), true));
        m.setUsuarioId(parseEntero("ID de usuario", txtUsuarioId.getText(), true));
        m.setTipo(textoRequerido("Tipo", txtTipo.getText()));
        m.setCantidad(parseEntero("Cantidad", txtCantidad.getText(), true));
        m.setMotivo(textoRequerido("Motivo", txtMotivo.getText()));
        m.setFechaRealizacion(timestampRequerido(dpFechaRealizacion.getValue()));
        return m;
    }

    private Timestamp timestampRequerido(LocalDate fecha) {
        if (fecha == null) throw new IllegalArgumentException("La fecha de realización es obligatoria.");
        if (fecha.isAfter(LocalDate.now())) throw new IllegalArgumentException("La fecha de realización no puede ser futura.");
        return Timestamp.valueOf(LocalDateTime.of(fecha, LocalTime.now()));
    }

    private void cargarFormulario(MovimientosInventarioModel m) {
        txtId.setText(String.valueOf(m.getId()));
        txtProductoId.setText(String.valueOf(m.getProductoId()));
        txtUsuarioId.setText(String.valueOf(m.getUsuarioId()));
        txtTipo.setText(m.getTipo());
        txtCantidad.setText(String.valueOf(m.getCantidad()));
        txtMotivo.setText(m.getMotivo());
        dpFechaRealizacion.setValue(m.getFechaRealizacion() == null ? null : m.getFechaRealizacion().toLocalDateTime().toLocalDate());
    }

    private void limpiarFormulario() {
        txtId.clear(); txtProductoId.clear(); txtUsuarioId.clear(); txtTipo.clear();
        txtCantidad.clear(); txtMotivo.clear(); txtBuscarId.clear();
        dpFechaRealizacion.setValue(LocalDate.now());
        tblMovimientos.getSelectionModel().clearSelection();
    }

    private Integer obtenerIdEliminar() {
        MovimientosInventarioModel s = tblMovimientos.getSelectionModel().getSelectedItem();
        if (s != null) return s.getId();
        if (txtId.getText() == null || txtId.getText().trim().isEmpty()) return null;
        return parseEntero("ID", txtId.getText(), true);
    }

    private void seleccionarEnTabla(int id) {
        for (MovimientosInventarioModel m : tblMovimientos.getItems()) if (m.getId() == id) { tblMovimientos.getSelectionModel().select(m); tblMovimientos.scrollTo(m); return; }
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
