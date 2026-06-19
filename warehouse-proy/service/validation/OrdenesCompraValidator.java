package org.example.avance2_proydcc.service.validation;

import org.example.avance2_proydcc.model.OrdenesCompraModel;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.LocalDate;

@Component
public class OrdenesCompraValidator implements ModelValidator<OrdenesCompraModel> {

    @Override
    public void validateForCreate(OrdenesCompraModel model) {
        validateCommon(model);
    }

    @Override
    public void validateForUpdate(OrdenesCompraModel model) {
        validateCommon(model);
        if (model.getId() <= 0) {
            throw new IllegalArgumentException("El ID es obligatorio para actualizar.");
        }
    }

    private void validateCommon(OrdenesCompraModel model) {
        if (model == null) {
            throw new IllegalArgumentException("La orden no puede ser nula.");
        }
        if (model.getProveedorId() <= 0 || model.getUsuarioId() <= 0) {
            throw new IllegalArgumentException("Proveedor y usuario deben ser mayores que cero.");
        }
        if (isBlank(model.getEstado())) {
            throw new IllegalArgumentException("El estado es obligatorio.");
        }

        Timestamp fecha = model.getFechaRealizacion();
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de realización es obligatoria.");
        }
        if (fecha.toLocalDateTime().toLocalDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de realización no puede ser futura.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
