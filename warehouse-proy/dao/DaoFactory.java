package org.example.avance2_proydcc.dao;

import java.util.List;
import java.util.Optional;

public interface DaoFactory <T, ID>{
    T insert(T t);
    boolean update(T t);
    boolean delete(ID id);
    Optional<T> findById(ID id);
    List<T> findAll();
}

