package org.example.avance2_proydcc.service.validation;

public interface ModelValidator<T> {

    void validateForCreate(T model);

    void validateForUpdate(T model);
}
