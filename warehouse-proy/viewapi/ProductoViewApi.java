package org.example.avance2_proydcc.viewapi;

import org.example.avance2_proydcc.model.ProductoModel;
import org.example.avance2_proydcc.service.ProductoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/productos")
public class ProductoViewApi {

    private final ProductoService productoService;

    public ProductoViewApi(ProductoService productoService) {
        this.productoService = productoService;
    }

    @PostMapping
    public ResponseEntity<ProductoModel> addProducto(@RequestBody ProductoModel producto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(producto));
    }

    @GetMapping
    public ResponseEntity<?> getProductos() {
        return ResponseEntity.ok(productoService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProductoById(@PathVariable Integer id) {
        Optional<ProductoModel> producto = productoService.buscarPorId(id);
        if (producto.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("No se encontro el producto con ID: " + id));
        }
        return ResponseEntity.ok(producto.get());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProducto(@PathVariable Integer id, @RequestBody ProductoModel producto) {
        producto.setId(id);
        if (!productoService.actualizar(producto)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("El producto no fue encontrado"));
        }
        return ResponseEntity.ok(producto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProducto(@PathVariable Integer id) {
        if (!productoService.eliminar(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("El producto no fue encontrado"));
        }
        return ResponseEntity.ok(message("El producto fue eliminado"));
    }

    private Map<String, String> message(String value) {
        Map<String, String> response = new HashMap<>();
        response.put("message", value);
        return response;
    }
}
