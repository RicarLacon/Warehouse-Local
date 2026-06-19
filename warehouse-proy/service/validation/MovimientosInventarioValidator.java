package org.example.avance2_proydcc.service.validation;

import org.example.avance2_proydcc.model.MovimientosInventarioModel;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.LocalDate;

@Component
public class MovimientosInventarioValidator implements ModelValidator<MovimientosInventarioModel> {

    @Override
    public void validateForCreate(MovimientosInventarioModel model) {
        validateCommon(model);
    }

    @Override
    public void validateForUpdate(MovimientosInventarioModel model) {
        validateCommon(model);
        if (model.getId() <= 0) {
            throw new IllegalArgumentException("El ID es obligatorio para actualizar.");
        }
    }

    private void validateCommon(MovimientosInventarioModel model) {
        if (model == null) {
            throw new IllegalArgumentException("El movimiento no puede ser nulo.");
        }
        if (model.getProductoId() <= 0 || model.getUsuarioId() <= 0 || model.getCantidad() <= 0) {
            throw new IllegalArgumentException("Producto, usuario y cantidad deben ser mayores que cero.");
        }
        if (isBlank(model.getTipo()) || isBlank(model.getMotivo())) {
            throw new IllegalArgumentException("Tipo y motivo son obligatorios.");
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
