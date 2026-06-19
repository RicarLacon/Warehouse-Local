package org.example.avance2_proydcc.service.validation;

import org.example.avance2_proydcc.model.ProductoModel;
import org.springframework.stereotype.Component;

@Component
public class ProductoValidator implements ModelValidator<ProductoModel> {

    @Override
    public void validateForCreate(ProductoModel model) {
        validateCommon(model);
    }

    @Override
    public void validateForUpdate(ProductoModel model) {
        validateCommon(model);
        if (model.getId() <= 0) {
            throw new IllegalArgumentException("El id del producto es obligatorio para actualizar.");
        }
    }

    private void validateCommon(ProductoModel producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo.");
        }
        if (isBlank(producto.getCodigo())) {
            throw new IllegalArgumentException("El código es obligatorio.");
        }
        if (isBlank(producto.getNombre())) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (producto.getPrecio() < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo.");
        }
        if (producto.getStock() < 0 || producto.getStockMinimo() < 0) {
            throw new IllegalArgumentException("Stock y stock minimo no pueden ser negativos.");
        }
        if (producto.getCategoriaId() <= 0 || producto.getProveedorId() <= 0) {
            throw new IllegalArgumentException("Categoria y proveedor deben ser mayores que cero.");
        }
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }
}
