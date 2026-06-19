package org.example.avance2_proydcc.view;

import org.example.avance2_proydcc.dao.ProveedorDao;
import org.example.avance2_proydcc.io.ui;
import org.example.avance2_proydcc.model.ProveedorModel;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class menuProveedor implements Menu {

    private final ProveedorDao dao;

    public menuProveedor() {
        this.dao = new ProveedorDao();
    }

    @Override
    public void mostrar() throws IOException {
        boolean continuar = true;

        while (continuar) {
            ui.println("\n===== Gestion de Proveedores =====");
            ui.println("1. Registrar proveedor");
            ui.println("2. Actualizar proveedor");
            ui.println("3. Eliminar proveedor");
            ui.println("4. Buscar proveedor por ID");
            ui.println("5. Listar proveedores");
            ui.println("0. Volver");

            int opcion = leerEntero("Ingrese la opcion: ");

            switch (opcion) {
                case 1 -> registrarProveedor();
                case 2 -> actualizarProveedor();
                case 3 -> eliminarProveedor();
                case 4 -> buscarProveedorPorId();
                case 5 -> listarProveedores();
                case 0 -> {
                    continuar = false;
                    ui.println("Regresando al menu principal...");
                }
                default -> ui.println("La opcion ingresada no es valida. Intente de nuevo.");
            }
        }
    }

    private void registrarProveedor() throws IOException {
        ui.println("\n--- Registro de Proveedor ---");

        String nombre = leerTextoNoVacio("Ingrese el nombre del proveedor: ");
        String telefono = leerTextoNoVacio("Ingrese el telefono del proveedor: ");
        String correo = leerTextoNoVacio("Ingrese el correo del proveedor: ");

        ProveedorModel proveedor = new ProveedorModel(0, nombre, telefono, correo);

        try {
            ProveedorModel creado = dao.insert(proveedor);
            ui.println("Proveedor registrado correctamente con ID: " + creado.getId());
        } catch (RuntimeException error) {
            ui.println("No fue posible registrar el proveedor. Detalle: " + error.getMessage());
        }
    }

    private void actualizarProveedor() throws IOException {
        ui.println("\n--- Actualizacion de Proveedor ---");

        int id = leerEntero("Ingrese el ID del proveedor a actualizar: ");

        try {
            Optional<ProveedorModel> actual = dao.findById(id);
            if (actual.isEmpty()) {
                ui.println("No existe un proveedor con el ID indicado.");
                return;
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible validar el proveedor a actualizar. Detalle: " + error.getMessage());
            return;
        }

        String nombre = leerTextoNoVacio("Ingrese el nuevo nombre del proveedor: ");
        String telefono = leerTextoNoVacio("Ingrese el nuevo telefono del proveedor: ");
        String correo = leerTextoNoVacio("Ingrese el nuevo correo del proveedor: ");

        ProveedorModel proveedor = new ProveedorModel(id, nombre, telefono, correo);

        try {
            boolean actualizado = dao.update(proveedor);
            if (actualizado) {
                ui.println("Proveedor actualizado correctamente.");
            } else {
                ui.println("No se realizo ninguna actualizacion sobre el proveedor solicitado.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible actualizar el proveedor. Detalle: " + error.getMessage());
        }
    }

    private void eliminarProveedor() throws IOException {
        ui.println("\n--- Eliminacion de Proveedor ---");

        int id = leerEntero("Ingrese el ID del proveedor a eliminar: ");

        try {
            boolean eliminado = dao.delete(id);
            if (eliminado) {
                ui.println("Proveedor eliminado correctamente.");
            } else {
                ui.println("No se encontro un proveedor con el ID proporcionado.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible eliminar el proveedor. Detalle: " + error.getMessage());
        }
    }

    private void buscarProveedorPorId() throws IOException {
        ui.println("\n--- Busqueda de Proveedor ---");

        int id = leerEntero("Ingrese el ID del proveedor a consultar: ");

        try {
            Optional<ProveedorModel> proveedor = dao.findById(id);
            if (proveedor.isPresent()) {
                ui.println("Resultado encontrado: " + proveedor.get());
            } else {
                ui.println("No existe un proveedor con el ID ingresado.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible consultar el proveedor. Detalle: " + error.getMessage());
        }
    }

    private void listarProveedores() {
        ui.println("\n--- Listado de Proveedores ---");

        try {
            List<ProveedorModel> proveedores = dao.findAll();
            if (proveedores.isEmpty()) {
                ui.println("No se encontraron proveedores registrados.");
                return;
            }

            for (ProveedorModel proveedor : proveedores) {
                ui.println(proveedor.toString());
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible listar los proveedores. Detalle: " + error.getMessage());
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
}
