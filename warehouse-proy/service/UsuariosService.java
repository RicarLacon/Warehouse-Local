package org.example.avance2_proydcc.service;

import org.example.avance2_proydcc.dao.UsuariosDao;
import org.example.avance2_proydcc.model.UsuariosModel;
import org.example.avance2_proydcc.service.security.PasswordHashService;
import org.example.avance2_proydcc.service.validation.UsuariosValidator;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuariosService {

    private final UsuariosDao usuariosDao;
    private final PasswordHashService passwordHashService;
    private final UsuariosValidator usuariosValidator;

    public UsuariosService(UsuariosDao usuariosDao, PasswordHashService passwordHashService, UsuariosValidator usuariosValidator) {
        this.usuariosDao = usuariosDao;
        this.passwordHashService = passwordHashService;
        this.usuariosValidator = usuariosValidator;
    }

    public UsuariosModel crear(UsuariosModel usuario) {
        usuariosValidator.validateForCreate(usuario);
        usuario.setContrasena(passwordHashService.hash(usuario.getContrasena().trim()));
        return usuariosDao.insert(usuario);
    }

    public boolean actualizar(UsuariosModel usuario) {
        usuariosValidator.validateForUpdate(usuario);

        Optional<UsuariosModel> actual = usuariosDao.findById(usuario.getId());
        if (actual.isEmpty()) {
            return false;
        }

        String nuevaContrasena = usuario.getContrasena();
        if (isBlank(nuevaContrasena)) {
            usuario.setContrasena(actual.get().getContrasena());
        } else {
            usuario.setContrasena(passwordHashService.hash(nuevaContrasena.trim()));
        }

        return usuariosDao.update(usuario);
    }

    public boolean eliminar(Integer id) {
        validarId(id);
        return usuariosDao.delete(id);
    }

    public Optional<UsuariosModel> buscarPorId(Integer id) {
        validarId(id);
        return usuariosDao.findById(id);
    }

    public List<UsuariosModel> listar() {
        return usuariosDao.findAll();
    }

    private void validarId(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor que cero.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
