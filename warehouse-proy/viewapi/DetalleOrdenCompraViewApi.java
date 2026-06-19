package org.example.avance2_proydcc.viewapi;

import org.example.avance2_proydcc.dao.DetalleOrdenCompraDao;
import org.example.avance2_proydcc.model.DetalleOrdenCompraModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/detalles-orden-compra")
public class DetalleOrdenCompraViewApi {

    private final DetalleOrdenCompraDao detalleOrdenCompraDao = new DetalleOrdenCompraDao();

    @PostMapping
    public ResponseEntity<DetalleOrdenCompraModel> addDetalleOrdenCompra(@RequestBody DetalleOrdenCompraModel detalle) {
        return ResponseEntity.status(HttpStatus.CREATED).body(detalleOrdenCompraDao.insert(detalle));
    }

    @GetMapping
    public ResponseEntity<?> getDetallesOrdenCompra() {
        return ResponseEntity.ok(detalleOrdenCompraDao.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDetalleOrdenCompraById(@PathVariable Integer id) {
        Optional<DetalleOrdenCompraModel> detalle = detalleOrdenCompraDao.findById(id);
        if (detalle.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("No se encontró el detalle de orden de compra con ID: " + id));
        }
        return ResponseEntity.ok(detalle.get());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateDetalleOrdenCompra(@PathVariable Integer id, @RequestBody DetalleOrdenCompraModel detalle) {
        detalle.setId(id);
        if (!detalleOrdenCompraDao.update(detalle)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("El detalle de orden de compra no fue encontrado"));
        }
        return ResponseEntity.ok(detalle);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDetalleOrdenCompra(@PathVariable Integer id) {
        if (!detalleOrdenCompraDao.delete(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("El detalle de orden de compra no fue encontrado"));
        }
        return ResponseEntity.ok(message("El detalle de orden de compra fue eliminado"));
    }

    private Map<String, String> message(String value) {
        Map<String, String> response = new HashMap<>();
        response.put("message", value);
        return response;
    }
}
