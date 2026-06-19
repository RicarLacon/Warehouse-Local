package org.example.avance2_proydcc.service.validation;

import org.example.avance2_proydcc.model.UsuariosModel;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.LocalDate;

@Component
public class UsuariosValidator implements ModelValidator<UsuariosModel> {

    @Override
    public void validateForCreate(UsuariosModel model) {
        validateCommon(model);
        if (isBlank(model.getContrasena())) {
            throw new IllegalArgumentException("La contraseña es obligatoria para crear el usuario.");
        }
    }

    @Override
    public void validateForUpdate(UsuariosModel model) {
        validateCommon(model);
        if (model.getId() <= 0) {
            throw new IllegalArgumentException("El ID es obligatorio para actualizar.");
        }
    }

    private void validateCommon(UsuariosModel model) {
        if (model == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo.");
        }
        if (isBlank(model.getNombre()) || isBlank(model.getApellidos()) || isBlank(model.getNombreUsuario())
                || isBlank(model.getCorreo()) || isBlank(model.getRol())) {
            throw new IllegalArgumentException("Nombre, apellidos, usuario, correo y rol son obligatorios.");
        }

        Timestamp fecha = model.getFechaNacimiento();
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de nacimiento es obligatoria.");
        }
        if (fecha.toLocalDateTime().toLocalDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
