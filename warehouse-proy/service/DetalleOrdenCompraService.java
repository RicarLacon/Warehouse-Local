package org.example.avance2_proydcc.service;

import org.example.avance2_proydcc.dao.DetalleOrdenCompraDao;
import org.example.avance2_proydcc.model.DetalleOrdenCompraModel;
import org.example.avance2_proydcc.service.validation.DetalleOrdenCompraValidator;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DetalleOrdenCompraService {

    private final DetalleOrdenCompraDao detalleOrdenCompraDao;
    private final DetalleOrdenCompraValidator detalleOrdenCompraValidator;

    public DetalleOrdenCompraService(DetalleOrdenCompraDao detalleOrdenCompraDao, DetalleOrdenCompraValidator detalleOrdenCompraValidator) {
        this.detalleOrdenCompraDao = detalleOrdenCompraDao;
        this.detalleOrdenCompraValidator = detalleOrdenCompraValidator;
    }

    public DetalleOrdenCompraModel crear(DetalleOrdenCompraModel detalle) {
        detalleOrdenCompraValidator.validateForCreate(detalle);
        return detalleOrdenCompraDao.insert(detalle);
    }

    public boolean actualizar(DetalleOrdenCompraModel detalle) {
        detalleOrdenCompraValidator.validateForUpdate(detalle);
        return detalleOrdenCompraDao.update(detalle);
    }

    public boolean eliminar(Integer id) {
        validarId(id);
        return detalleOrdenCompraDao.delete(id);
    }

    public Optional<DetalleOrdenCompraModel> buscarPorId(Integer id) {
        validarId(id);
        return detalleOrdenCompraDao.findById(id);
    }

    public List<DetalleOrdenCompraModel> listar() {
        return detalleOrdenCompraDao.findAll();
    }

    private void validarId(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor que cero.");
        }
    }
}
