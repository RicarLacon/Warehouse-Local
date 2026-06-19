package org.example.avance2_proydcc.viewapi;

import org.example.avance2_proydcc.model.UsuariosModel;
import org.example.avance2_proydcc.service.UsuariosService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/usuarios")
public class UsuariosViewApi {

    private final UsuariosService usuariosService;

    public UsuariosViewApi(UsuariosService usuariosService) {
        this.usuariosService = usuariosService;
    }

    @PostMapping
    public ResponseEntity<UsuariosModel> addUsuario(@RequestBody UsuariosModel usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuariosService.crear(usuario));
    }

    @GetMapping
    public ResponseEntity<?> getUsuarios() {
        return ResponseEntity.ok(usuariosService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUsuarioById(@PathVariable Integer id) {
        Optional<UsuariosModel> usuario = usuariosService.buscarPorId(id);
        if (usuario.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("No se encontró el usuario con ID: " + id));
        }
        return ResponseEntity.ok(usuario.get());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUsuario(@PathVariable Integer id, @RequestBody UsuariosModel usuario) {
        usuario.setId(id);
        if (!usuariosService.actualizar(usuario)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("El usuario no fue encontrado"));
        }
        return ResponseEntity.ok(usuario);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUsuario(@PathVariable Integer id) {
        if (!usuariosService.eliminar(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("El usuario no fue encontrado"));
        }
        return ResponseEntity.ok(message("El usuario fue eliminado"));
    }

    private Map<String, String> message(String value) {
        Map<String, String> response = new HashMap<>();
        response.put("message", value);
        return response;
    }
}
