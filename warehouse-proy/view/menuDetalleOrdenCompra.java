package org.example.avance2_proydcc.view;

import org.example.avance2_proydcc.dao.DetalleOrdenCompraDao;
import org.example.avance2_proydcc.io.ui;
import org.example.avance2_proydcc.model.DetalleOrdenCompraModel;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class menuDetalleOrdenCompra implements Menu {

    private final DetalleOrdenCompraDao dao;

    public menuDetalleOrdenCompra() {
        this.dao = new DetalleOrdenCompraDao();
    }

    @Override
    public void mostrar() throws IOException {
        boolean continuar = true;

        while (continuar) {
            ui.println("\n===== Gestion de Detalle de Orden de Compra =====");
            ui.println("1. Registrar detalle de orden de compra");
            ui.println("2. Actualizar detalle de orden de compra");
            ui.println("3. Eliminar detalle de orden de compra");
            ui.println("4. Buscar detalle de orden de compra por ID");
            ui.println("5. Listar detalle de orden de compra");
            ui.println("0. Volver");

            int opcion = leerEntero("Ingrese la opcion: ");

            switch (opcion) {
                case 1 -> registrarDetalleOrdenCompra();
                case 2 -> actualizarDetalleOrdenCompra();
                case 3 -> eliminarDetalleOrdenCompra();
                case 4 -> buscarDetalleOrdenCompraPorId();
                case 5 -> listarDetalleOrdenCompra();
                case 0 -> {
                    continuar = false;
                    ui.println("Regresando al menu principal...");
                }
                default -> ui.println("La opcion ingresada no es valida. Intente de nuevo.");
            }
        }
    }

    private void registrarDetalleOrdenCompra() throws IOException {
        ui.println("\n--- Registro de Detalle de Orden de Compra ---");

        int ordenCompraId = leerEntero("Ingrese el ID de la orden de compra: ");
        int productoId = leerEntero("Ingrese el ID del producto: ");
        int cantidad = leerEntero("Ingrese la cantidad: ");
        String detalle = leerTextoNoVacio("Ingrese el detalle: ");

        DetalleOrdenCompraModel detalleOrdenCompra = new DetalleOrdenCompraModel(0, ordenCompraId, productoId, cantidad, detalle);

        try {
            DetalleOrdenCompraModel creado = dao.insert(detalleOrdenCompra);
            ui.println("Detalle de orden de compra registrado correctamente con ID: " + creado.getId());
        } catch (RuntimeException error) {
            ui.println("No fue posible registrar el detalle de orden de compra. Detalle: " + error.getMessage());
        }
    }

    private void actualizarDetalleOrdenCompra() throws IOException {
        ui.println("\n--- Actualizacion de Detalle de Orden de Compra ---");

        int id = leerEntero("Ingrese el ID del detalle de orden de compra a actualizar: ");

        try {
            Optional<DetalleOrdenCompraModel> actual = dao.findById(id);
            if (actual.isEmpty()) {
                ui.println("No existe un detalle de orden de compra con el ID indicado.");
                return;
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible validar el detalle de orden de compra a actualizar. Detalle: " + error.getMessage());
            return;
        }

        int ordenCompraId = leerEntero("Ingrese el nuevo ID de la orden de compra: ");
        int productoId = leerEntero("Ingrese el nuevo ID del producto: ");
        int cantidad = leerEntero("Ingrese la nueva cantidad: ");
        String detalle = leerTextoNoVacio("Ingrese el nuevo detalle: ");

        DetalleOrdenCompraModel detalleOrdenCompra = new DetalleOrdenCompraModel(id, ordenCompraId, productoId, cantidad, detalle);

        try {
            boolean actualizado = dao.update(detalleOrdenCompra);
            if (actualizado) {
                ui.println("Detalle de orden de compra actualizado correctamente.");
            } else {
                ui.println("No se realizo ninguna actualizacion sobre el detalle solicitado.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible actualizar el detalle de orden de compra. Detalle: " + error.getMessage());
        }
    }

    private void eliminarDetalleOrdenCompra() throws IOException {
        ui.println("\n--- Eliminacion de Detalle de Orden de Compra ---");

        int id = leerEntero("Ingrese el ID del detalle de orden de compra a eliminar: ");

        try {
            boolean eliminado = dao.delete(id);
            if (eliminado) {
                ui.println("Detalle de orden de compra eliminado correctamente.");
            } else {
                ui.println("No se encontro un detalle de orden de compra con el ID proporcionado.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible eliminar el detalle de orden de compra. Detalle: " + error.getMessage());
        }
    }

    private void buscarDetalleOrdenCompraPorId() throws IOException {
        ui.println("\n--- Busqueda de Detalle de Orden de Compra ---");

        int id = leerEntero("Ingrese el ID del detalle de orden de compra a consultar: ");

        try {
            Optional<DetalleOrdenCompraModel> detalle = dao.findById(id);
            if (detalle.isPresent()) {
                ui.println("Resultado encontrado: " + detalle.get());
            } else {
                ui.println("No existe un detalle de orden de compra con el ID ingresado.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible consultar el detalle de orden de compra. Detalle: " + error.getMessage());
        }
    }

    private void listarDetalleOrdenCompra() {
        ui.println("\n--- Listado de Detalle de Orden de Compra ---");

        try {
            List<DetalleOrdenCompraModel> detalles = dao.findAll();
            if (detalles.isEmpty()) {
                ui.println("No se encontraron detalles de orden de compra registrados.");
                return;
            }

            for (DetalleOrdenCompraModel detalle : detalles) {
                ui.println(detalle.toString());
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible listar los detalles de orden de compra. Detalle: " + error.getMessage());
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
