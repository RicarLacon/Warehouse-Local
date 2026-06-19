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
import org.example.avance2_proydcc.model.CategoriaModel;
import org.example.avance2_proydcc.service.CategoriaService;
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
public class CategoriaMenuController {

    private static final DateTimeFormatter FECHA_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final CategoriaService categoriaService;

    public CategoriaMenuController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @FXML
    private TextField txtId;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtDescripcion;
    @FXML
    private TextField txtEstado;
    @FXML
    private DatePicker dpFechaCreacion;
    @FXML
    private TextField txtBuscarId;

    @FXML
    private TableView<CategoriaModel> tblCategorias;
    @FXML
    private TableColumn<CategoriaModel, Integer> colId;
    @FXML
    private TableColumn<CategoriaModel, String> colNombre;
    @FXML
    private TableColumn<CategoriaModel, String> colDescripcion;
    @FXML
    private TableColumn<CategoriaModel, String> colEstado;
    @FXML
    private TableColumn<CategoriaModel, Timestamp> colFechaCreacion;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getId()).asObject());
        colNombre.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombre()));
        colDescripcion.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDescripcion()));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado()));
        colFechaCreacion.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getFecha_creacion()));

        colFechaCreacion.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Timestamp item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toLocalDateTime().format(FECHA_FORMATTER));
                }
            }
        });

        tblCategorias.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                cargarFormulario(actual);
            }
        });

        configurarDatePickerFechaCreacion();
    }

    public void cargarCategorias() {
        tblCategorias.getItems().setAll(categoriaService.listar());
    }

    @FXML
    private void onGuardar() {
        try {
            CategoriaModel categoria = leerFormulario();
            boolean esNueva = categoria.getId() <= 0;

            if (esNueva) {
                CategoriaModel creada = categoriaService.crear(categoria);
                mostrarInfo("Categoría creada con ID: " + creada.getId());
            } else if (categoriaService.actualizar(categoria)) {
                mostrarInfo("Categoría actualizada correctamente.");
            } else {
                mostrarAdvertencia("No se encontró la categoría para actualizar.");
                return;
            }

            limpiarFormulario();
            cargarCategorias();
        } catch (IllegalArgumentException error) {
            mostrarAdvertencia(error.getMessage());
        } catch (RuntimeException error) {
            mostrarError("No fue posible guardar la categoría: " + error.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        try {
            Integer id = obtenerIdParaEliminar();
            if (id == null) {
                mostrarAdvertencia("Seleccione una categoría o escriba un ID para eliminar.");
                return;
            }

            if (categoriaService.eliminar(id)) {
                mostrarInfo("Categoría eliminada correctamente.");
            } else {
                mostrarAdvertencia("No se encontró una categoría con ese ID.");
            }

            limpiarFormulario();
            cargarCategorias();
        } catch (IllegalArgumentException error) {
            mostrarAdvertencia(error.getMessage());
        } catch (RuntimeException error) {
            mostrarError("No fue posible eliminar la categoría: " + error.getMessage());
        }
    }

    @FXML
    private void onBuscarPorId() {
        try {
            int id = parseEntero("ID de búsqueda", txtBuscarId.getText(), true);
            Optional<CategoriaModel> categoria = categoriaService.buscarPorId(id);
            if (categoria.isPresent()) {
                cargarFormulario(categoria.get());
                seleccionarEnTabla(categoria.get().getId());
                mostrarInfo("Categoría encontrada.");
            } else {
                mostrarAdvertencia("No existe una categoría con ID " + id + ".");
            }
        } catch (IllegalArgumentException error) {
            mostrarAdvertencia(error.getMessage());
        } catch (RuntimeException error) {
            mostrarError("No fue posible buscar la categoría: " + error.getMessage());
        }
    }

    @FXML
    private void onRefrescar() {
        cargarCategorias();
    }

    @FXML
    private void onNuevo() {
        limpiarFormulario();
    }

    @FXML
    private void onVolver() {
        SceneManager.showMainMenu();
    }

    private CategoriaModel leerFormulario() {
        CategoriaModel categoria = new CategoriaModel();
        categoria.setId(parseEntero("ID", txtId.getText(), false));
        categoria.setNombre(textoRequerido("Nombre", txtNombre.getText()));
        categoria.setDescripcion(textoRequerido("Descripción", txtDescripcion.getText()));
        categoria.setEstado(textoRequerido("Estado", txtEstado.getText()));
        categoria.setFecha_creacion(timestampRequerido("Fecha de creación", dpFechaCreacion.getValue()));
        return categoria;
    }

    private void cargarFormulario(CategoriaModel categoria) {
        txtId.setText(String.valueOf(categoria.getId()));
        txtNombre.setText(categoria.getNombre());
        txtDescripcion.setText(categoria.getDescripcion());
        txtEstado.setText(categoria.getEstado());
        cargarFechaDesdeTimestamp(categoria.getFecha_creacion());
    }

    private void limpiarFormulario() {
        txtId.clear();
        txtNombre.clear();
        txtDescripcion.clear();
        txtEstado.clear();
        txtBuscarId.clear();
        dpFechaCreacion.setValue(LocalDate.now());
        tblCategorias.getSelectionModel().clearSelection();
    }

    private Integer obtenerIdParaEliminar() {
        CategoriaModel seleccionada = tblCategorias.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            return seleccionada.getId();
        }
        String idTexto = txtId.getText();
        if (idTexto == null || idTexto.trim().isEmpty()) {
            return null;
        }
        return parseEntero("ID", idTexto, true);
    }

    private void seleccionarEnTabla(int idCategoria) {
        for (CategoriaModel categoria : tblCategorias.getItems()) {
            if (categoria.getId() == idCategoria) {
                tblCategorias.getSelectionModel().select(categoria);
                tblCategorias.scrollTo(categoria);
                return;
            }
        }
    }

    private void configurarDatePickerFechaCreacion() {
        dpFechaCreacion.setValue(LocalDate.now());
        dpFechaCreacion.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setDisable(empty || item.isAfter(LocalDate.now()));
            }
        });
    }

    private Timestamp timestampRequerido(String campo, LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        if (fecha.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La " + campo.toLowerCase() + " no puede ser futura.");
        }
        return Timestamp.valueOf(LocalDateTime.of(fecha, LocalTime.now()));
    }

    private void cargarFechaDesdeTimestamp(Timestamp fecha) {
        if (fecha == null) {
            dpFechaCreacion.setValue(null);
            return;
        }
        dpFechaCreacion.setValue(fecha.toLocalDateTime().toLocalDate());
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
            throw new IllegalArgumentException("El campo " + campo + " debe ser un entero.");
        }
    }

    private void mostrarInfo(String mensaje) {
        mostrarAlerta(Alert.AlertType.INFORMATION, "Información", mensaje);
    }

    private void mostrarAdvertencia(String mensaje) {
        mostrarAlerta(Alert.AlertType.WARNING, "Validación", mensaje);
    }

    private void mostrarError(String mensaje) {
        mostrarAlerta(Alert.AlertType.ERROR, "Error", mensaje);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
