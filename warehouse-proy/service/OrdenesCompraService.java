package org.example.avance2_proydcc.service;

import org.example.avance2_proydcc.dao.OrdenesCompraDao;
import org.example.avance2_proydcc.model.OrdenesCompraModel;
import org.example.avance2_proydcc.service.validation.OrdenesCompraValidator;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class OrdenesCompraService {

    private final OrdenesCompraDao ordenesCompraDao;
    private final OrdenesCompraValidator ordenesCompraValidator;

    public OrdenesCompraService(OrdenesCompraDao ordenesCompraDao, OrdenesCompraValidator ordenesCompraValidator) {
        this.ordenesCompraDao = ordenesCompraDao;
        this.ordenesCompraValidator = ordenesCompraValidator;
    }

    public OrdenesCompraModel crear(OrdenesCompraModel orden) {
        ordenesCompraValidator.validateForCreate(orden);
        return ordenesCompraDao.insert(orden);
    }

    public boolean actualizar(OrdenesCompraModel orden) {
        ordenesCompraValidator.validateForUpdate(orden);
        return ordenesCompraDao.update(orden);
    }

    public boolean eliminar(Integer id) {
        validarId(id);
        return ordenesCompraDao.delete(id);
    }

    public Optional<OrdenesCompraModel> buscarPorId(Integer id) {
        validarId(id);
        return ordenesCompraDao.findById(id);
    }

    public List<OrdenesCompraModel> listar() {
        return ordenesCompraDao.findAll();
    }

    private void validarId(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor que cero.");
        }
    }
}
