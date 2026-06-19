package org.example.avance2_proydcc.view;

import org.example.avance2_proydcc.dao.CategoriaDao;
import org.example.avance2_proydcc.io.ui;
import org.example.avance2_proydcc.model.CategoriaModel;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public class menuCategoria implements Menu {

    private final CategoriaDao dao;

    public menuCategoria() {
        this.dao = new CategoriaDao();
    }

    @Override
    public void mostrar() throws IOException {
        boolean continuar = true;

        while (continuar) {
            ui.println("\n===== Gestión de Categorías =====");
            ui.println("1. Registrar categoría");
            ui.println("2. Actualizar categoría");
            ui.println("3. Eliminar categoría");
            ui.println("4. Buscar categoria por ID");
            ui.println("5. Listar categorías");
            ui.println("0. Volver");

            int opcion = leerEntero("Ingrese la opción: ");

            switch (opcion) {
                case 1 -> registrarCategoria();
                case 2 -> actualizarCategoria();
                case 3 -> eliminarCategoria();
                case 4 -> buscarCategoriaPorId();
                case 5 -> listarCategorias();
                case 0 -> {
                    continuar = false;
                }
                default -> ui.println("La opción ingresada no es válida. Intente de nuevo.");
            }
        }
    }

    private void registrarCategoria() throws IOException {
        ui.println("\n--- Registro de Categoria ---");

        String nombre = leerTextoNoVacio("Ingrese el nombre de la categoría: ");
        String descripcion = leerTextoNoVacio("Ingrese la descripcion de la categoría: ");
        String estado = leerTextoNoVacio("Ingrese el estado de la categoria: ");
        Timestamp fechaCreacion = leerTimestampConDefaultAhora("Ingrese la fecha de creación (yyyy-MM-dd HH:mm:ss) o presione Enter/Intro para que se ingrese la actual: ");

        CategoriaModel categoria = new CategoriaModel(0, nombre, descripcion, estado, fechaCreacion);

        try {
            CategoriaModel creada = dao.insert(categoria);
            ui.println("Categoría registrada correctamente con ID: " + creada.getId());
        } catch (RuntimeException error) {
            ui.println("No fue posible registrar la categoría. Detalle: " + error.getMessage());
        }
    }

    private void actualizarCategoria() throws IOException {
        ui.println("\n--- Actualizacion de Categoria ---");

        int id = leerEntero("Ingrese el ID de la categoría a actualizar: ");

        try {
            Optional<CategoriaModel> actual = dao.findById(id);
            if (actual.isEmpty()) {
                ui.println("No existe una categoría con el ID indicado.");
                return;
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible validar la categoría a actualizar. Detalle: " + error.getMessage());
            return;
        }

        String nombre = leerTextoNoVacio("Ingrese el nuevo nombre de la categoría: ");
        String descripcion = leerTextoNoVacio("Ingrese la nueva descripcion de la categoría: ");
        String estado = leerTextoNoVacio("Ingrese el nuevo estado de la categoría: ");
        Timestamp fechaCreacion = leerTimestampConDefaultAhora("Ingrese la nueva fecha de creación (yyyy-MM-dd HH:mm:ss) o presione Enter/Intro para ingresar la actual: ");

        CategoriaModel categoria = new CategoriaModel(id, nombre, descripcion, estado, fechaCreacion);

        try {
            boolean actualizada = dao.update(categoria);
            if (actualizada) {
                ui.println("Categoria actualizada correctamente.");
            } else {
                ui.println("No se realizo ninguna actualización sobre la categoria solicitada.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible actualizar la categoría. Detalle: " + error.getMessage());
        }
    }

    private void eliminarCategoria() throws IOException {
        ui.println("\n--- Eliminacion de Categoría ---");

        int id = leerEntero("Ingrese el ID de la categoria a eliminar: ");

        try {
            boolean eliminada = dao.delete(id);
            if (eliminada) {
                ui.println("Categoria eliminada correctamente.");
            } else {
                ui.println("No se encontro una categoría con el ID proporcionado.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible eliminar la categoría. Detalle: " + error.getMessage());
        }
    }

    private void buscarCategoriaPorId() throws IOException {
        ui.println("\n--- Buscar Categoría por ID ---");

        int id = leerEntero("Ingrese el ID de la categoría a consultar: ");

        try {
            Optional<CategoriaModel> categoria = dao.findById(id);
            if (categoria.isPresent()) {
                ui.println("Resultado encontrado: " + categoria.get());
            } else {
                ui.println("No existe una categoría con el ID ingresado.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible consultar la categoría. Detalle: " + error.getMessage());
        }
    }

    private void listarCategorias() {
        ui.println("\n--- Listado de Categorías ---");

        try {
            List<CategoriaModel> categorias = dao.findAll();
            if (categorias.isEmpty()) {
                ui.println("No se encontraron categorias registradas.");
                return;
            }

            for (CategoriaModel categoria : categorias) {
                ui.println(categoria.toString());
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible listar las categorías. Detalle: " + error.getMessage());
        }
    }

    private int leerEntero(String mensaje) throws IOException {
        while (true) {
            try {
                String texto = ui.prompt(mensaje);
                return Integer.parseInt(texto.trim());
            } catch (NumberFormatException error) {
                ui.println("El valor ingresado no es un número entero válido. Intente de nuevo.");
            }
        }
    }

    private String leerTextoNoVacio(String mensaje) throws IOException {
        while (true) {
            String texto = ui.prompt(mensaje);
            if (texto != null && !texto.trim().isEmpty()) {
                return texto.trim();
            }
            ui.println("El campo no puede quedar vacío. Ingrese un valor válido.");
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
                ui.println("Formato de fecha/hora inválido. Utilice yyyy-MM-dd HH:mm:ss.");
            }
        }
    }
}
