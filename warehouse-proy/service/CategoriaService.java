package org.example.avance2_proydcc.service;

import org.example.avance2_proydcc.dao.CategoriaDao;
import org.example.avance2_proydcc.model.CategoriaModel;
import org.example.avance2_proydcc.service.validation.CategoriaValidator;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoriaService {

    private final CategoriaDao categoriaDao;
    private final CategoriaValidator categoriaValidator;

    public CategoriaService(CategoriaDao categoriaDao, CategoriaValidator categoriaValidator) {
        this.categoriaDao = categoriaDao;
        this.categoriaValidator = categoriaValidator;
    }

    public CategoriaModel crear(CategoriaModel categoria) {
        categoriaValidator.validateForCreate(categoria);
        return categoriaDao.insert(categoria);
    }

    public boolean actualizar(CategoriaModel categoria) {
        categoriaValidator.validateForUpdate(categoria);
        return categoriaDao.update(categoria);
    }

    public boolean eliminar(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El id debe ser mayor que cero.");
        }
        return categoriaDao.delete(id);
    }

    public Optional<CategoriaModel> buscarPorId(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El id debe ser mayor que cero.");
        }
        return categoriaDao.findById(id);
    }

    public List<CategoriaModel> listar() {
        return categoriaDao.findAll();
    }
}
