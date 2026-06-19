package org.example.avance2_proydcc.view;

import org.example.avance2_proydcc.dao.MovimientosInventarioDao;
import org.example.avance2_proydcc.io.ui;
import org.example.avance2_proydcc.model.MovimientosInventarioModel;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public class menuMovimientosInventario implements Menu {

    private final MovimientosInventarioDao dao;

    public menuMovimientosInventario() {
        this.dao = new MovimientosInventarioDao();
    }

    @Override
    public void mostrar() throws IOException {
        boolean continuar = true;

        while (continuar) {
            ui.println("\n===== Gestión de Movimientos de Inventario =====");
            ui.println("1. Registrar movimiento de inventario");
            ui.println("2. Actualizar movimiento de inventario");
            ui.println("3. Eliminar movimiento de inventario");
            ui.println("4. Buscar movimiento de inventario por ID");
            ui.println("5. Listar movimientos de inventario");
            ui.println("0. Volver");

            int opcion = leerEntero("Ingrese la opción: ");

            switch (opcion) {
                case 1 -> registrarMovimientoInventario();
                case 2 -> actualizarMovimientoInventario();
                case 3 -> eliminarMovimientoInventario();
                case 4 -> buscarMovimientoInventarioPorId();
                case 5 -> listarMovimientosInventario();
                case 0 -> {
                    continuar = false;
                    ui.println("Regresando al menu principal...");
                }
                default -> ui.println("La opción ingresada no es válida. Intente de nuevo.");
            }
        }
    }

    private void registrarMovimientoInventario() throws IOException {
        ui.println("\n--- Registro de Movimiento de Inventario ---");

        int productoId = leerEntero("Ingrese el ID del producto: ");
        int usuarioId = leerEntero("Ingrese el ID del usuario: ");
        String tipo = leerTextoNoVacio("Ingrese el tipo de movimiento: ");
        int cantidad = leerEntero("Ingrese la cantidad del movimiento: ");
        String motivo = leerTextoNoVacio("Ingrese el motivo del movimiento: ");
        Timestamp fechaRealizacion = leerTimestampConDefaultAhora("Ingrese la fecha de realización (yyyy-MM-dd HH:mm:ss) o presione Enter para ingresar fecha y hora actuales: ");

        MovimientosInventarioModel movimiento = new MovimientosInventarioModel(fechaRealizacion, motivo, cantidad, tipo, usuarioId, productoId, 0);

        try {
            MovimientosInventarioModel creado = dao.insert(movimiento);
            ui.println("Movimiento de inventario registrado correctamente con ID: " + creado.getId());
        } catch (RuntimeException error) {
            ui.println("No fue posible registrar el movimiento de inventario. Detalle: " + error.getMessage());
        }
    }

    private void actualizarMovimientoInventario() throws IOException {
        ui.println("\n--- Actualizacion de Movimiento de Inventario ---");

        int id = leerEntero("Ingrese el ID del movimiento de inventario a actualizar: ");

        try {
            Optional<MovimientosInventarioModel> actual = dao.findById(id);
            if (actual.isEmpty()) {
                ui.println("No existe un movimiento de inventario con el ID indicado.");
                return;
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible validar el movimiento de inventario a actualizar. Detalle: " + error.getMessage());
            return;
        }

        int productoId = leerEntero("Ingrese el nuevo ID del producto: ");
        int usuarioId = leerEntero("Ingrese el nuevo ID del usuario: ");
        String tipo = leerTextoNoVacio("Ingrese el nuevo tipo de movimiento: ");
        int cantidad = leerEntero("Ingrese la nueva cantidad del movimiento: ");
        String motivo = leerTextoNoVacio("Ingrese el nuevo motivo del movimiento: ");
        Timestamp fechaRealizacion = leerTimestampConDefaultAhora("Ingrese la nueva fecha de realización (yyyy-MM-dd HH:mm:ss) o presiona Enter para ingresar la fecha y hora actuale: ");

        MovimientosInventarioModel movimiento = new MovimientosInventarioModel(fechaRealizacion, motivo, cantidad, tipo, usuarioId, productoId, id);

        try {
            boolean actualizado = dao.update(movimiento);
            if (actualizado) {
                ui.println("Movimiento de inventario actualizado correctamente.");
            } else {
                ui.println("No se realizo ninguna actualizacion sobre el movimiento solicitado.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible actualizar el movimiento de inventario. Detalle: " + error.getMessage());
        }
    }

    private void eliminarMovimientoInventario() throws IOException {
        ui.println("\n--- Eliminacion de Movimiento de Inventario ---");

        int id = leerEntero("Ingrese el ID del movimiento de inventario a eliminar: ");

        try {
            boolean eliminado = dao.delete(id);
            if (eliminado) {
                ui.println("Movimiento de inventario eliminado correctamente.");
            } else {
                ui.println("No se encontro un movimiento de inventario con el ID proporcionado.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible eliminar el movimiento de inventario. Detalle: " + error.getMessage());
        }
    }

    private void buscarMovimientoInventarioPorId() throws IOException {
        ui.println("\n--- Busqueda de Movimiento de Inventario ---");

        int id = leerEntero("Ingrese el ID del movimiento de inventario a consultar: ");

        try {
            Optional<MovimientosInventarioModel> movimiento = dao.findById(id);
            if (movimiento.isPresent()) {
                ui.println("Resultado encontrado: " + movimiento.get());
            } else {
                ui.println("No existe un movimiento de inventario con el ID ingresado.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible consultar el movimiento de inventario. Detalle: " + error.getMessage());
        }
    }

    private void listarMovimientosInventario() {
        ui.println("\n--- Listado de Movimientos de Inventario ---");

        try {
            List<MovimientosInventarioModel> movimientos = dao.findAll();
            if (movimientos.isEmpty()) {
                ui.println("No se encontraron movimientos de inventario registrados.");
                return;
            }

            for (MovimientosInventarioModel movimiento : movimientos) {
                ui.println(movimiento.toString());
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible listar los movimientos de inventario. Detalle: " + error.getMessage());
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
