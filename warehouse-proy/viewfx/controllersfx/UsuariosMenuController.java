package org.example.avance2_proydcc.viewfx.controllersfx;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.example.avance2_proydcc.model.UsuariosModel;
import org.example.avance2_proydcc.service.UsuariosService;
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
public class UsuariosMenuController {

    private static final DateTimeFormatter FECHA_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final UsuariosService usuariosService;

    public UsuariosMenuController(UsuariosService usuariosService) {
        this.usuariosService = usuariosService;
    }

    @FXML private TextField txtId;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellidos;
    @FXML private DatePicker dpFechaNacimiento;
    @FXML private TextField txtNombreUsuario;
    @FXML private TextField txtCorreo;
    @FXML private PasswordField txtContrasena;
    @FXML private TextField txtRol;
    @FXML private TextField txtBuscarId;

    @FXML private TableView<UsuariosModel> tblUsuarios;
    @FXML private TableColumn<UsuariosModel, Integer> colId;
    @FXML private TableColumn<UsuariosModel, String> colNombre;
    @FXML private TableColumn<UsuariosModel, String> colApellidos;
    @FXML private TableColumn<UsuariosModel, Timestamp> colFechaNacimiento;
    @FXML private TableColumn<UsuariosModel, String> colNombreUsuario;
    @FXML private TableColumn<UsuariosModel, String> colCorreo;
    @FXML private TableColumn<UsuariosModel, String> colRol;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getId()).asObject());
        colNombre.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombre()));
        colApellidos.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getApellidos()));
        colFechaNacimiento.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getFechaNacimiento()));
        colNombreUsuario.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombreUsuario()));
        colCorreo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCorreo()));
        colRol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getRol()));

        colFechaNacimiento.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Timestamp item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toLocalDateTime().format(FECHA_FORMATTER));
            }
        });

        dpFechaNacimiento.setValue(LocalDate.now());
        dpFechaNacimiento.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setDisable(empty || item.isAfter(LocalDate.now()));
            }
        });

        tblUsuarios.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) cargarFormulario(newV);
        });
    }

    public void cargarUsuarios() { tblUsuarios.getItems().setAll(usuariosService.listar()); }

    @FXML
    private void onGuardar() {
        try {
            UsuariosModel u = leerFormulario();
            if (u.getId() <= 0) {
                UsuariosModel creado = usuariosService.crear(u);
                mostrarInfo("Usuario creado con ID: " + creado.getId());
            } else if (usuariosService.actualizar(u)) {
                mostrarInfo("Usuario actualizado correctamente.");
            } else {
                mostrarAdvertencia("No se encontró el usuario para actualizar.");
                return;
            }
            limpiarFormulario();
            cargarUsuarios();
        } catch (IllegalArgumentException e) {
            mostrarAdvertencia(e.getMessage());
        } catch (RuntimeException e) {
            mostrarError("No fue posible guardar el usuario: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        try {
            Integer id = obtenerIdEliminar();
            if (id == null) {
                mostrarAdvertencia("Seleccione un usuario o escriba un ID.");
                return;
            }
            if (usuariosService.eliminar(id)) mostrarInfo("Usuario eliminado correctamente.");
            else mostrarAdvertencia("No se encontró un usuario con ese ID.");
            limpiarFormulario();
            cargarUsuarios();
        } catch (IllegalArgumentException e) {
            mostrarAdvertencia(e.getMessage());
        } catch (RuntimeException e) {
            mostrarError("No fue posible eliminar el usuario: " + e.getMessage());
        }
    }

    @FXML
    private void onBuscarPorId() {
        try {
            int id = parseEntero("ID de búsqueda", txtBuscarId.getText(), true);
            Optional<UsuariosModel> usuario = usuariosService.buscarPorId(id);
            if (usuario.isPresent()) {
                cargarFormulario(usuario.get());
                seleccionarEnTabla(usuario.get().getId());
            } else mostrarAdvertencia("No existe un usuario con ID " + id + ".");
        } catch (IllegalArgumentException e) {
            mostrarAdvertencia(e.getMessage());
        } catch (RuntimeException e) {
            mostrarError("No fue posible buscar el usuario: " + e.getMessage());
        }
    }

    @FXML private void onRefrescar() { cargarUsuarios(); }
    @FXML private void onNuevo() { limpiarFormulario(); }
    @FXML private void onVolver() { SceneManager.showMainMenu(); }

    private UsuariosModel leerFormulario() {
        UsuariosModel u = new UsuariosModel();
        u.setId(parseEntero("ID", txtId.getText(), false));
        u.setNombre(textoRequerido("Nombre", txtNombre.getText()));
        u.setApellidos(textoRequerido("Apellidos", txtApellidos.getText()));
        u.setFechaNacimiento(timestampRequerido("Fecha de nacimiento", dpFechaNacimiento.getValue()));
        u.setNombreUsuario(textoRequerido("Nombre de usuario", txtNombreUsuario.getText()));
        u.setCorreo(textoRequerido("Correo", txtCorreo.getText()));
        u.setContrasena(valorOpcional(txtContrasena.getText()));
        u.setRol(textoRequerido("Rol", txtRol.getText()));
        return u;
    }

    private Timestamp timestampRequerido(String campo, LocalDate fecha) {
        if (fecha == null) throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        if (fecha.isAfter(LocalDate.now())) throw new IllegalArgumentException("La fecha no puede ser futura.");
        return Timestamp.valueOf(LocalDateTime.of(fecha, LocalTime.now()));
    }

    private void cargarFormulario(UsuariosModel u) {
        txtId.setText(String.valueOf(u.getId()));
        txtNombre.setText(u.getNombre());
        txtApellidos.setText(u.getApellidos());
        dpFechaNacimiento.setValue(u.getFechaNacimiento() == null ? null : u.getFechaNacimiento().toLocalDateTime().toLocalDate());
        txtNombreUsuario.setText(u.getNombreUsuario());
        txtCorreo.setText(u.getCorreo());
        txtContrasena.clear();
        txtRol.setText(u.getRol());
    }

    private void limpiarFormulario() {
        txtId.clear(); txtNombre.clear(); txtApellidos.clear(); txtNombreUsuario.clear();
        txtCorreo.clear(); txtContrasena.clear(); txtRol.clear(); txtBuscarId.clear();
        dpFechaNacimiento.setValue(LocalDate.now());
        tblUsuarios.getSelectionModel().clearSelection();
    }

    private Integer obtenerIdEliminar() {
        UsuariosModel s = tblUsuarios.getSelectionModel().getSelectedItem();
        if (s != null) return s.getId();
        if (txtId.getText() == null || txtId.getText().trim().isEmpty()) return null;
        return parseEntero("ID", txtId.getText(), true);
    }

    private void seleccionarEnTabla(int id) {
        for (UsuariosModel u : tblUsuarios.getItems()) {
            if (u.getId() == id) { tblUsuarios.getSelectionModel().select(u); tblUsuarios.scrollTo(u); return; }
        }
    }

    private String textoRequerido(String campo, String valor) {
        if (valor == null || valor.trim().isEmpty()) throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        return valor.trim();
    }

    private String valorOpcional(String valor) {
        return valor == null ? "" : valor.trim();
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
