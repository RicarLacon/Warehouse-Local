package org.example.avance2_proydcc.service.validation;

import org.example.avance2_proydcc.model.ProveedorModel;
import org.springframework.stereotype.Component;

@Component
public class ProveedorValidator implements ModelValidator<ProveedorModel> {

    @Override
    public void validateForCreate(ProveedorModel model) {
        validateCommon(model);
    }

    @Override
    public void validateForUpdate(ProveedorModel model) {
        validateCommon(model);
        if (model.getId() <= 0) {
            throw new IllegalArgumentException("El ID es obligatorio para actualizar.");
        }
    }

    private void validateCommon(ProveedorModel model) {
        if (model == null) {
            throw new IllegalArgumentException("El proveedor no puede ser nulo.");
        }
        if (isBlank(model.getNombre())) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (isBlank(model.getTelefono())) {
            throw new IllegalArgumentException("El teléfono es obligatorio.");
        }
        if (isBlank(model.getCorreo())) {
            throw new IllegalArgumentException("El correo es obligatorio.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
