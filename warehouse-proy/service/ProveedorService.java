package org.example.avance2_proydcc.service;

import org.example.avance2_proydcc.dao.ProveedorDao;
import org.example.avance2_proydcc.model.ProveedorModel;
import org.example.avance2_proydcc.service.validation.ProveedorValidator;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProveedorService {

    private final ProveedorDao proveedorDao;
    private final ProveedorValidator proveedorValidator;

    public ProveedorService(ProveedorDao proveedorDao, ProveedorValidator proveedorValidator) {
        this.proveedorDao = proveedorDao;
        this.proveedorValidator = proveedorValidator;
    }

    public ProveedorModel crear(ProveedorModel proveedor) {
        proveedorValidator.validateForCreate(proveedor);
        return proveedorDao.insert(proveedor);
    }

    public boolean actualizar(ProveedorModel proveedor) {
        proveedorValidator.validateForUpdate(proveedor);
        return proveedorDao.update(proveedor);
    }

    public boolean eliminar(Integer id) {
        validarId(id);
        return proveedorDao.delete(id);
    }

    public Optional<ProveedorModel> buscarPorId(Integer id) {
        validarId(id);
        return proveedorDao.findById(id);
    }

    public List<ProveedorModel> listar() {
        return proveedorDao.findAll();
    }

    private void validarId(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor que cero.");
        }
    }
}
