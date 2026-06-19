package org.example.avance2_proydcc.viewapi;

import org.example.avance2_proydcc.dao.ProveedorDao;
import org.example.avance2_proydcc.model.ProveedorModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/proveedores")
public class ProveedorViewApi {

    private final ProveedorDao proveedorDao = new ProveedorDao();

    @PostMapping
    public ResponseEntity<ProveedorModel> addProveedor(@RequestBody ProveedorModel proveedor) {
        return ResponseEntity.status(HttpStatus.CREATED).body(proveedorDao.insert(proveedor));
    }

    @GetMapping
    public ResponseEntity<?> getProveedores() {
        return ResponseEntity.ok(proveedorDao.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProveedorById(@PathVariable Integer id) {
        Optional<ProveedorModel> proveedor = proveedorDao.findById(id);
        if (proveedor.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("No se encontró el proveedor con ID: " + id));
        }
        return ResponseEntity.ok(proveedor.get());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProveedor(@PathVariable Integer id, @RequestBody ProveedorModel proveedor) {
        proveedor.setId(id);
        if (!proveedorDao.update(proveedor)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("El proveedor no fue encontrado"));
        }
        return ResponseEntity.ok(proveedor);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProveedor(@PathVariable Integer id) {
        if (!proveedorDao.delete(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("El proveedor no fue encontrado"));
        }
        return ResponseEntity.ok(message("El proveedor fue eliminado"));
    }

    private Map<String, String> message(String value) {
        Map<String, String> response = new HashMap<>();
        response.put("message", value);
        return response;
    }
}
