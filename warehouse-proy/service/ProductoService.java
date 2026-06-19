package org.example.avance2_proydcc.service;

import org.example.avance2_proydcc.dao.ProductoDao;
import org.example.avance2_proydcc.model.ProductoModel;
import org.example.avance2_proydcc.service.validation.ProductoValidator;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {

    private final ProductoDao productoDao;
    private final ProductoValidator productoValidator;

    public ProductoService(ProductoDao productoDao, ProductoValidator productoValidator) {
        this.productoDao = productoDao;
        this.productoValidator = productoValidator;
    }

    public ProductoModel crear(ProductoModel producto) {
        productoValidator.validateForCreate(producto);
        return productoDao.insert(producto);
    }

    public boolean actualizar(ProductoModel producto) {
        productoValidator.validateForUpdate(producto);
        return productoDao.update(producto);
    }

    public boolean eliminar(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El id debe ser mayor que cero.");
        }
        return productoDao.delete(id);
    }

    public Optional<ProductoModel> buscarPorId(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El id debe ser mayor que cero.");
        }
        return productoDao.findById(id);
    }

    public List<ProductoModel> listar() {
        return productoDao.findAll();
    }
}
