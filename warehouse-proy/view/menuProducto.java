package org.example.avance2_proydcc.view;

import org.example.avance2_proydcc.dao.ProductoDao;
import org.example.avance2_proydcc.io.ui;
import org.example.avance2_proydcc.model.ProductoModel;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class menuProducto implements Menu {

    private final ProductoDao dao;

    public menuProducto() {
        this.dao = new ProductoDao();
    }

    @Override
    public void mostrar() throws IOException {
        boolean continuar = true;

        while (continuar) {
            ui.println("\n===== Gestión de Productos =====");
            ui.println("1. Registrar producto");
            ui.println("2. Actualizar producto");
            ui.println("3. Eliminar producto");
            ui.println("4. Buscar producto por ID");
            ui.println("5. Listar productos");
            ui.println("0. Volver / Salir");

            int opcion = leerEntero("Ingrese la opción: ");

            switch (opcion) {
                case 1 -> registrarProducto();
                case 2 -> actualizarProducto();
                case 3 -> eliminarProducto();
                case 4 -> buscarProductoPorId();
                case 5 -> listarProductos();
                case 0 -> {
                    continuar = false;
                    ui.println("Regresando al menú principal...");
                }
                default -> ui.println("La opción ingresada no es válida. Intente de nuevo.");
            }
        }
    }

    private void registrarProducto() throws IOException {
        ui.println("\n--- Registro de Producto ---");

        String codigo = leerTextoNoVacio("Ingrese el código del producto: ");
        String nombre = leerTextoNoVacio("Ingrese el nombre del producto: ");
        String descripcion = leerTextoNoVacio("Ingrese la descripción del producto: ");
        double precio = leerDouble("Ingrese el precio del producto: ");
        int stock = leerEntero("Ingrese el stock disponible: ");
        int stockMinimo = leerEntero("Ingrese el stock mínimo permitido: ");
        int categoriaId = leerEntero("Ingrese el ID de la categoría: ");
        int proveedorId = leerEntero("Ingrese el ID del proveedor: ");

        ProductoModel producto = new ProductoModel(0, codigo, nombre, descripcion, precio, stock, stockMinimo, categoriaId, proveedorId);

        try {
            ProductoModel creado = dao.insert(producto);
            ui.println("Producto registrado correctamente con ID: " + creado.getId());
        } catch (RuntimeException error) {
            ui.println("No fue posible registrar el producto. Detalle: " + error.getMessage());
        }
    }

    private void actualizarProducto() throws IOException {
        ui.println("\n--- Actualización de Producto ---");

        int id = leerEntero("Ingrese el ID del producto a actualizar: ");

        try {
            Optional<ProductoModel> actual = dao.findById(id);
            if (actual.isEmpty()) {
                ui.println("No existe un producto con el ID indicado.");
                return;
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible validar el producto a actualizar. Detalle: " + error.getMessage());
            return;
        }

        String codigo = leerTextoNoVacio("Ingrese el nuevo código del producto: ");
        String nombre = leerTextoNoVacio("Ingrese el nuevo nombre del producto: ");
        String descripcion = leerTextoNoVacio("Ingrese la nueva descripción del producto: ");
        double precio = leerDouble("Ingrese el nuevo precio del producto: ");
        int stock = leerEntero("Ingrese el nuevo stock disponible: ");
        int stockMinimo = leerEntero("Ingrese el nuevo stock mínimo permitido: ");
        int categoriaId = leerEntero("Ingrese el nuevo ID de categoría: ");
        int proveedorId = leerEntero("Ingrese el nuevo ID de proveedor: ");

        ProductoModel producto = new ProductoModel(id, codigo, nombre, descripcion, precio, stock, stockMinimo, categoriaId, proveedorId);

        try {
            boolean actualizado = dao.update(producto);
            if (actualizado) {
                ui.println("Producto actualizado correctamente.");
            } else {
                ui.println("No se realizó ninguna actualización sobre el producto solicitado.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible actualizar el producto. Detalle: " + error.getMessage());
        }
    }

    private void eliminarProducto() throws IOException {
        ui.println("\n--- Eliminación de Producto ---");

        int id = leerEntero("Ingrese el ID del producto a eliminar: ");

        try {
            boolean eliminado = dao.delete(id);
            if (eliminado) {
                ui.println("Producto eliminado correctamente.");
            } else {
                ui.println("No se encontró un producto con el ID proporcionado.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible eliminar el producto. Detalle: " + error.getMessage());
        }
    }

    private void buscarProductoPorId() throws IOException {
        ui.println("\n--- Búsqueda de Producto ---");

        int id = leerEntero("Ingrese el ID del producto a consultar: ");

        try {
            Optional<ProductoModel> producto = dao.findById(id);
            if (producto.isPresent()) {
                ui.println("Resultado encontrado: " + producto.get());
            } else {
                ui.println("No existe un producto con el ID ingresado.");
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible consultar el producto. Detalle: " + error.getMessage());
        }
    }

    private void listarProductos() {
        ui.println("\n--- Listado de Productos ---");

        try {
            List<ProductoModel> productos = dao.findAll();
            if (productos.isEmpty()) {
                ui.println("No se encontraron productos registrados.");
                return;
            }

            for (ProductoModel producto : productos) {
                ui.println(producto.toString());
            }
        } catch (RuntimeException error) {
            ui.println("No fue posible listar los productos. Detalle: " + error.getMessage());
        }
    }

    private int leerEntero(String mensaje) throws IOException {
        while (true) {
            try {
                String texto = ui.prompt(mensaje);
                return Integer.parseInt(texto.trim());
            } catch (NumberFormatException error) {
                ui.println("El valor ingresado no es un número entero válido. Intente nuevamente.");
            }
        }
    }

    private double leerDouble(String mensaje) throws IOException {
        while (true) {
            try {
                String texto = ui.prompt(mensaje);
                return Double.parseDouble(texto.trim());
            } catch (NumberFormatException error) {
                ui.println("El valor ingresado no es un número decimal válido. Intente nuevamente.");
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
}
