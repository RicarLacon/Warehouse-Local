package org.example.avance2_proydcc.view;

import org.example.avance2_proydcc.dao.UsuariosDao;
import org.example.avance2_proydcc.io.ui;
import org.example.avance2_proydcc.model.UsuariosModel;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public class menuUsuarios implements Menu {

    private final UsuariosDao dao;

    public menuUsuarios() {
        this.dao = new UsuariosDao();
    }

    @Override
    public void mostrar() throws IOException {
        boolean continuar = true;

        while (continuar) {
            ui.println("\n===== Gestion de Usuarios =====");
            ui.println("1. Registrar usuario");
            ui.println("2. Actualizar usuario");
            ui.println("3. Eliminar usuario");
            ui.println("4. Buscar usuario por ID");
            ui.println("5. Listar usuarios");
            ui.println("0. Volver");

            int opcion = leerEntero("Ingrese la opcion: ");

            switch (opcion) {
                case 1 -> registrarUsuario();
                case 2 -> actualizarUsuario();
                case 3 -> eliminarUsuario();
                case 4 -> buscarUsuarioPorId();
                case 5 -> listarUsuarios();
                case 0 -> {
                    continuar = false;
                    ui.println("Regresando al menu principal...");
                }
                default -> ui.println("La opcion ingresada no es valida. Intente de nuevo.");
            }
        }
    }

    private void registrarUsuario() throws IOException {
        ui.println("\n--- Registro de Usuario ---");

        String nombre = leerTextoNoVacio("Ingrese el nombre del usuario: ");
        String apellidos = leerTextoNoVacio("Ingrese los apellidos del usuario: ");
        Timestamp fechaNacimiento = leerTimestamp("Ingrese la fecha de nacimiento (yyyy-MM-dd HH:mm:ss): ");
        String nombreUsuario = leerTextoNoVacio("Ingrese el nombre de usuario: ");
        String correo = leerTextoNoVacio("Ingrese el correo: ");
        String contrasena = leerTextoNoVacio("Ingrese la contrasena: ");
        String rol = leerTextoNoVacio("Ingrese el rol: ");

        UsuariosModel usuario = new UsuariosModel(0, nombre, apellidos, fechaNacimiento, nombreUsuario, correo, contrasena, rol);

        try {
            UsuariosModel creado = dao.insert(usuario);
            ui.println("Usuario registrado correctamente con ID: " + creado.getId());
        } catch (RuntimeException error) {
            ui.println("No fue posible registrar el usuario. Detalle: " + error.getMessage());
        }
    }

    private void actualizarUsuario() throws IOException {
        ui.println("\n--- Actualizacion de Usuario ---");

        int id = leerEntero("Ingrese el ID del usuario a actualizar: ");

        try {
            Optional<UsuariosModel> actual = dao.findById(id);
            if (actual.isEmpty()) {
                ui.println("No existe un usuario con el ID indicado.");
                return;
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible validar el usuario a actualizar. Detalle: " + error.getMessage());
            return;
        }

        String nombre = leerTextoNoVacio("Ingrese el nuevo nombre del usuario: ");
        String apellidos = leerTextoNoVacio("Ingrese los nuevos apellidos del usuario: ");
        Timestamp fechaNacimiento = leerTimestamp("Ingrese la nueva fecha de nacimiento (yyyy-MM-dd HH:mm:ss): ");
        String nombreUsuario = leerTextoNoVacio("Ingrese el nuevo nombre de usuario: ");
        String correo = leerTextoNoVacio("Ingrese el nuevo correo: ");
        String contrasena = leerTextoNoVacio("Ingrese la nueva contrasena: ");
        String rol = leerTextoNoVacio("Ingrese el nuevo rol: ");

        UsuariosModel usuario = new UsuariosModel(id, nombre, apellidos, fechaNacimiento, nombreUsuario, correo, contrasena, rol);

        try {
            boolean actualizado = dao.update(usuario);
            if (actualizado) {
                ui.println("Usuario actualizado correctamente.");
            } else {
                ui.println("No se realizo ninguna actualizacion sobre el usuario solicitado.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible actualizar el usuario. Detalle: " + error.getMessage());
        }
    }

    private void eliminarUsuario() throws IOException {
        ui.println("\n--- Eliminacion de Usuario ---");

        int id = leerEntero("Ingrese el ID del usuario a eliminar: ");

        try {
            boolean eliminado = dao.delete(id);
            if (eliminado) {
                ui.println("Usuario eliminado correctamente.");
            } else {
                ui.println("No se encontro un usuario con el ID proporcionado.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible eliminar el usuario. Detalle: " + error.getMessage());
        }
    }

    private void buscarUsuarioPorId() throws IOException {
        ui.println("\n--- Busqueda de Usuario ---");

        int id = leerEntero("Ingrese el ID del usuario a consultar: ");

        try {
            Optional<UsuariosModel> usuario = dao.findById(id);
            if (usuario.isPresent()) {
                ui.println("Resultado encontrado: " + usuario.get());
            } else {
                ui.println("No existe un usuario con el ID ingresado.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible consultar el usuario. Detalle: " + error.getMessage());
        }
    }

    private void listarUsuarios() {
        ui.println("\n--- Listado de Usuarios ---");

        try {
            List<UsuariosModel> usuarios = dao.findAll();
            if (usuarios.isEmpty()) {
                ui.println("No se encontraron usuarios registrados.");
                return;
            }

            for (UsuariosModel usuario : usuarios) {
                ui.println(usuario.toString());
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible listar los usuarios. Detalle: " + error.getMessage());
        }
    }

    private int leerEntero(String mensaje) throws IOException {
        while (true) {
            try {
                String texto = ui.prompt(mensaje);
                return Integer.parseInt(texto.trim());
            } catch (NumberFormatException error) {
                ui.println("El valor ingresado no es un numero entero valido. Intente nuevamente.");
            }
        }
    }

    private String leerTextoNoVacio(String mensaje) throws IOException {
        while (true) {
            String texto = ui.prompt(mensaje);
            if (texto != null && !texto.trim().isEmpty()) {
                return texto.trim();
            }
            ui.println("El campo no puede quedar vacio. Ingrese un valor valido.");
        }
    }

    private Timestamp leerTimestamp(String mensaje) throws IOException {
        while (true) {
            try {
                String texto = ui.prompt(mensaje);
                return Timestamp.valueOf(texto.trim());
            } catch (IllegalArgumentException error) {
                ui.println("Formato de fecha/hora invalido. Use yyyy-MM-dd HH:mm:ss.");
            }
        }
    }
}
