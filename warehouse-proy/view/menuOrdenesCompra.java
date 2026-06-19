package org.example.avance2_proydcc.view;

import org.example.avance2_proydcc.dao.OrdenesCompraDao;
import org.example.avance2_proydcc.io.ui;
import org.example.avance2_proydcc.model.OrdenesCompraModel;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public class menuOrdenesCompra implements Menu {

    private final OrdenesCompraDao dao;

    public menuOrdenesCompra() {
        this.dao = new OrdenesCompraDao();
    }

    @Override
    public void mostrar() throws IOException {
        boolean continuar = true;

        while (continuar) {
            ui.println("\n===== Gestion de Ordenes de Compra =====");
            ui.println("1. Registrar orden de compra");
            ui.println("2. Actualizar orden de compra");
            ui.println("3. Eliminar orden de compra");
            ui.println("4. Buscar orden de compra por ID");
            ui.println("5. Listar ordenes de compra");
            ui.println("0. Volver");

            int opcion = leerEntero("Ingrese la opcion: ");

            switch (opcion) {
                case 1 -> registrarOrdenCompra();
                case 2 -> actualizarOrdenCompra();
                case 3 -> eliminarOrdenCompra();
                case 4 -> buscarOrdenCompraPorId();
                case 5 -> listarOrdenesCompra();
                case 0 -> {
                    continuar = false;
                    ui.println("Regresando al menu principal...");
                }
                default -> ui.println("La opcion ingresada no es valida. Intente de nuevo.");
            }
        }
    }

    private void registrarOrdenCompra() throws IOException {
        ui.println("\n--- Registro de Orden de Compra ---");

        int proveedorId = leerEntero("Ingrese el ID del proveedor: ");
        int usuarioId = leerEntero("Ingrese el ID del usuario: ");
        Timestamp fechaRealizacion = leerTimestampConDefaultAhora("Ingrese la fecha de realizacion (yyyy-MM-dd HH:mm:ss) o Enter para usar la actual: ");
        String estado = leerTextoNoVacio("Ingrese el estado de la orden: ");

        OrdenesCompraModel orden = new OrdenesCompraModel(0, proveedorId, usuarioId, fechaRealizacion, estado);

        try {
            OrdenesCompraModel creada = dao.insert(orden);
            ui.println("Orden de compra registrada correctamente con ID: " + creada.getId());
        } catch (RuntimeException error) {
            ui.println("No fue posible registrar la orden de compra. Detalle: " + error.getMessage());
        }
    }

    private void actualizarOrdenCompra() throws IOException {
        ui.println("\n--- Actualizacion de Orden de Compra ---");

        int id = leerEntero("Ingrese el ID de la orden de compra a actualizar: ");

        try {
            Optional<OrdenesCompraModel> actual = dao.findById(id);
            if (actual.isEmpty()) {
                ui.println("No existe una orden de compra con el ID indicado.");
                return;
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible validar la orden de compra a actualizar. Detalle: " + error.getMessage());
            return;
        }

        int proveedorId = leerEntero("Ingrese el nuevo ID del proveedor: ");
        int usuarioId = leerEntero("Ingrese el nuevo ID del usuario: ");
        Timestamp fechaRealizacion = leerTimestampConDefaultAhora("Ingrese la nueva fecha de realizacion (yyyy-MM-dd HH:mm:ss) o Enter para usar la actual: ");
        String estado = leerTextoNoVacio("Ingrese el nuevo estado de la orden: ");

        OrdenesCompraModel orden = new OrdenesCompraModel(id, proveedorId, usuarioId, fechaRealizacion, estado);

        try {
            boolean actualizada = dao.update(orden);
            if (actualizada) {
                ui.println("Orden de compra actualizada correctamente.");
            } else {
                ui.println("No se realizo ninguna actualizacion sobre la orden solicitada.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible actualizar la orden de compra. Detalle: " + error.getMessage());
        }
    }

    private void eliminarOrdenCompra() throws IOException {
        ui.println("\n--- Eliminacion de Orden de Compra ---");

        int id = leerEntero("Ingrese el ID de la orden de compra a eliminar: ");

        try {
            boolean eliminada = dao.delete(id);
            if (eliminada) {
                ui.println("Orden de compra eliminada correctamente.");
            } else {
                ui.println("No se encontro una orden de compra con el ID proporcionado.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible eliminar la orden de compra. Detalle: " + error.getMessage());
        }
    }

    private void buscarOrdenCompraPorId() throws IOException {
        ui.println("\n--- Busqueda de Orden de Compra ---");

        int id = leerEntero("Ingrese el ID de la orden de compra a consultar: ");

        try {
            Optional<OrdenesCompraModel> orden = dao.findById(id);
            if (orden.isPresent()) {
                ui.println("Resultado encontrado: " + orden.get());
            } else {
                ui.println("No existe una orden de compra con el ID ingresado.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible consultar la orden de compra. Detalle: " + error.getMessage());
        }
    }

    private void listarOrdenesCompra() {
        ui.println("\n--- Listado de Ordenes de Compra ---");

        try {
            List<OrdenesCompraModel> ordenes = dao.findAll();
            if (ordenes.isEmpty()) {
                ui.println("No se encontraron ordenes de compra registradas.");
                return;
            }

            for (OrdenesCompraModel orden : ordenes) {
                ui.println(orden.toString());
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible listar las ordenes de compra. Detalle: " + error.getMessage());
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

    private Timestamp leerTimestampConDefaultAhora(String mensaje) throws IOException {
        while (true) {
            String texto = ui.prompt(mensaje);
            if (texto == null || texto.trim().isEmpty()) {
                return new Timestamp(System.currentTimeMillis());
            }
            try {
                return Timestamp.valueOf(texto.trim());
            } catch (IllegalArgumentException error) {
                ui.println("Formato de fecha/hora invalido. Use yyyy-MM-dd HH:mm:ss.");
            }
        }
    }
}
