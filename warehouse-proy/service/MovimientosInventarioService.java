package org.example.avance2_proydcc.service;

import org.example.avance2_proydcc.dao.MovimientosInventarioDao;
import org.example.avance2_proydcc.model.MovimientosInventarioModel;
import org.example.avance2_proydcc.service.validation.MovimientosInventarioValidator;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MovimientosInventarioService {

    private final MovimientosInventarioDao movimientosInventarioDao;
    private final MovimientosInventarioValidator movimientosInventarioValidator;

    public MovimientosInventarioService(MovimientosInventarioDao movimientosInventarioDao, MovimientosInventarioValidator movimientosInventarioValidator) {
        this.movimientosInventarioDao = movimientosInventarioDao;
        this.movimientosInventarioValidator = movimientosInventarioValidator;
    }

    public MovimientosInventarioModel crear(MovimientosInventarioModel movimiento) {
        movimientosInventarioValidator.validateForCreate(movimiento);
        return movimientosInventarioDao.insert(movimiento);
    }

    public boolean actualizar(MovimientosInventarioModel movimiento) {
        movimientosInventarioValidator.validateForUpdate(movimiento);
        return movimientosInventarioDao.update(movimiento);
    }

    public boolean eliminar(Integer id) {
        validarId(id);
        return movimientosInventarioDao.delete(id);
    }

    public Optional<MovimientosInventarioModel> buscarPorId(Integer id) {
        validarId(id);
        return movimientosInventarioDao.findById(id);
    }

    public List<MovimientosInventarioModel> listar() {
        return movimientosInventarioDao.findAll();
    }

    private void validarId(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor que cero.");
        }
    }
}
