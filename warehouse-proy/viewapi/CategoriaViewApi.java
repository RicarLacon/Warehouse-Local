package org.example.avance2_proydcc.viewapi;

import java.util.Optional;

import org.example.avance2_proydcc.dao.CategoriaDao;
import org.example.avance2_proydcc.model.CategoriaModel;
import org.example.avance2_proydcc.service.CategoriaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaViewApi {

    private final CategoriaService categoriaService;

    public CategoriaViewApi(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @PostMapping
    public ResponseEntity<CategoriaModel> addCategoria(@RequestBody CategoriaModel categoria){
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.crear(categoria));
    }

    @GetMapping
    public ResponseEntity<?> getCategorias(){
        return ResponseEntity.ok(categoriaService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCategoriaById(@PathVariable Integer id) {
        Optional<CategoriaModel> categoria = categoriaService.buscarPorId(id);
        if (categoria.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("No se encontró la categoria con ID: " + id));
        }
        return ResponseEntity.ok(categoria.get());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCategoria(@PathVariable Integer id, @RequestBody CategoriaModel categoria) {
        categoria.setId(id);
        if (!categoriaService.actualizar(categoria)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("La categoría no fue encontrada"));
        }
        return ResponseEntity.ok(categoria);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCategoria(@PathVariable Integer id) {
        if (!categoriaService.eliminar(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("La categoría no fue encontrada"));
        }
        return ResponseEntity.ok(message("La categoría fue eliminada"));
    }

    private Map<String, String> message(String value) {
        Map<String, String> response = new HashMap<>();
        response.put("message", value);
        return response;
    }

}
