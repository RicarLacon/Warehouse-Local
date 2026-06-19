package org.example.avance2_proydcc.service.validation;

import org.example.avance2_proydcc.model.DetalleOrdenCompraModel;
import org.springframework.stereotype.Component;

@Component
public class DetalleOrdenCompraValidator implements ModelValidator<DetalleOrdenCompraModel> {

    @Override
    public void validateForCreate(DetalleOrdenCompraModel model) {
        validateCommon(model);
    }

    @Override
    public void validateForUpdate(DetalleOrdenCompraModel model) {
        validateCommon(model);
        if (model.getId() <= 0) {
            throw new IllegalArgumentException("El ID es obligatorio para actualizar.");
        }
    }

    private void validateCommon(DetalleOrdenCompraModel model) {
        if (model == null) {
            throw new IllegalArgumentException("El detalle no puede ser nulo.");
        }
        if (model.getOrdenCompraId() <= 0 || model.getProductoId() <= 0 || model.getCantidad() <= 0) {
            throw new IllegalArgumentException("Orden, producto y cantidad deben ser mayores que cero.");
        }
        if (model.getDetalle() == null || model.getDetalle().trim().isEmpty()) {
            throw new IllegalArgumentException("El texto del detalle es obligatorio.");
        }
    }
}
