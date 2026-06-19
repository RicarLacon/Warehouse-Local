package org.example.avance2_proydcc.viewapi;

import org.example.avance2_proydcc.dao.MovimientosInventarioDao;
import org.example.avance2_proydcc.model.MovimientosInventarioModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/movimientos-inventario")
public class MovimientosInventarioViewApi {

    private final MovimientosInventarioDao movimientosInventarioDao = new MovimientosInventarioDao();

    @PostMapping
    public ResponseEntity<MovimientosInventarioModel> addMovimientoInventario(@RequestBody MovimientosInventarioModel movimiento) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movimientosInventarioDao.insert(movimiento));
    }

    @GetMapping
    public ResponseEntity<?> getMovimientosInventario() {
        return ResponseEntity.ok(movimientosInventarioDao.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getMovimientoInventarioById(@PathVariable Integer id) {
        Optional<MovimientosInventarioModel> movimiento = movimientosInventarioDao.findById(id);
        if (movimiento.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("No se encontró el movimiento de inventario con ID: " + id));
        }
        return ResponseEntity.ok(movimiento.get());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateMovimientoInventario(@PathVariable Integer id, @RequestBody MovimientosInventarioModel movimiento) {
        movimiento.setId(id);
        if (!movimientosInventarioDao.update(movimiento)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("El movimiento de inventario no fue encontrado"));
        }
        return ResponseEntity.ok(movimiento);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMovimientoInventario(@PathVariable Integer id) {
        if (!movimientosInventarioDao.delete(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("El movimiento de inventario no fue encontrado"));
        }
        return ResponseEntity.ok(message("El movimiento de inventario fue eliminado"));
    }

    private Map<String, String> message(String value) {
        Map<String, String> response = new HashMap<>();
        response.put("message", value);
        return response;
    }
}
