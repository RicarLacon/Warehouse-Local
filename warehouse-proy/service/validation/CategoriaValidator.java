package org.example.avance2_proydcc.service.validation;

import org.example.avance2_proydcc.model.CategoriaModel;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;

@Component
public class CategoriaValidator implements ModelValidator<CategoriaModel> {

    @Override
    public void validateForCreate(CategoriaModel categoria) {
        validateCommon(categoria);
    }

    @Override
    public void validateForUpdate(CategoriaModel categoria) {
        validateCommon(categoria);
        if (categoria.getId() <= 0) {
            throw new IllegalArgumentException("El ID es necesario para poder actualizar.");
        }
    }

    private void validateCommon(CategoriaModel categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("La categoría no puede quedar vacía.");
        }

        if (isBlank(categoria.getNombre())) {
            throw new IllegalArgumentException("El nombre de la categoria no puede quedar vacío.");
        }

        if (isBlank(categoria.getDescripcion())) {
            throw new IllegalArgumentException("La descripción no puede quedar vacía.");
        }

        if (isBlank(categoria.getEstado())) {
            throw new IllegalArgumentException("El estado no puede quedar vacío.");
        }

        Timestamp fechaCreacion = categoria.getFecha_creacion();
        if (fechaCreacion == null) {
            throw new IllegalArgumentException("La fecha de creación no puede quedar vacía.");
        }

        if (fechaCreacion.after(new Timestamp(System.currentTimeMillis()))) {
            throw new IllegalArgumentException("La fecha de creación no puede ser futura.");
        }
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }
}
