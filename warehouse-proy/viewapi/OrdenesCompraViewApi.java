package org.example.avance2_proydcc.viewapi;

import org.example.avance2_proydcc.dao.OrdenesCompraDao;
import org.example.avance2_proydcc.model.OrdenesCompraModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/ordenes-compra")
public class OrdenesCompraViewApi {

    private final OrdenesCompraDao ordenesCompraDao = new OrdenesCompraDao();

    @PostMapping
    public ResponseEntity<OrdenesCompraModel> addOrdenCompra(@RequestBody OrdenesCompraModel orden) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ordenesCompraDao.insert(orden));
    }

    @GetMapping
    public ResponseEntity<?> getOrdenesCompra() {
        return ResponseEntity.ok(ordenesCompraDao.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOrdenCompraById(@PathVariable Integer id) {
        Optional<OrdenesCompraModel> orden = ordenesCompraDao.findById(id);
        if (orden.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("No se encontró la orden de compra con ID: " + id));
        }
        return ResponseEntity.ok(orden.get());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateOrdenCompra(@PathVariable Integer id, @RequestBody OrdenesCompraModel orden) {
        orden.setId(id);
        if (!ordenesCompraDao.update(orden)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("La orden de compra no fue encontrada"));
        }
        return ResponseEntity.ok(orden);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOrdenCompra(@PathVariable Integer id) {
        if (!ordenesCompraDao.delete(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("La orden de compra no fue encontrada"));
        }
        return ResponseEntity.ok(message("La orden de compra fue eliminada"));
    }

    private Map<String, String> message(String value) {
        Map<String, String> response = new HashMap<>();
        response.put("message", value);
        return response;
    }
}
