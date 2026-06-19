package org.example.avance2_proydcc.view;

import org.example.avance2_proydcc.io.ui;

import java.io.IOException;

public class menuPrincipal {

    private final Menu menuCategorias;
    private final Menu menuProductos;
    private final Menu menuProveedores;
    private final Menu menuUsuarios;
    private final Menu menuOrdenesCompra;
    private final Menu menuDetalleOrdenCompra;
    private final Menu menuMovimientosInventario;

    public menuPrincipal() {
        this.menuCategorias = new menuCategoria();
        this.menuProductos = new menuProducto();
        this.menuProveedores = new menuProveedor();
        this.menuUsuarios = new menuUsuarios();
        this.menuOrdenesCompra = new menuOrdenesCompra();
        this.menuDetalleOrdenCompra = new menuDetalleOrdenCompra();
        this.menuMovimientosInventario = new menuMovimientosInventario();
    }

    public void iniciar() throws IOException {
        boolean continuar = true;

        while (continuar) {
            ui.println("\n========== Menú Principal ==========");
            ui.println("1. Gestion de categorias");
            ui.println("2. Gestion de productos");
            ui.println("3. Gestion de proveedores");
            ui.println("4. Gestion de usuarios");
            ui.println("5. Gestion de ordenes de compra");
            ui.println("6. Gestion de detalle de orden de compra");
            ui.println("7. Gestion de movimientos de inventario");
            ui.println("0. Salir");

            int opcion = leerEntero("Ingrese la opción: ");

            switch (opcion) {
                case 1 -> menuCategorias.mostrar();
                case 2 -> menuProductos.mostrar();
                case 3 -> menuProveedores.mostrar();
                case 4 -> menuUsuarios.mostrar();
                case 5 -> menuOrdenesCompra.mostrar();
                case 6 -> menuDetalleOrdenCompra.mostrar();
                case 7 -> menuMovimientosInventario.mostrar();
                case 0 -> {
                    continuar = false;
                    ui.println("Saliendo del sistema...");
                }
                default -> ui.println("La opción ingresada no es valida. Intente de nuevo.");
            }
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
}
