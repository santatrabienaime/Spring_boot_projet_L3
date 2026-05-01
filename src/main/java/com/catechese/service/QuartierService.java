package com.catechese.service;

import com.catechese.model.Quartier;
import java.util.List;
import java.util.Optional;

public interface QuartierService {
    List<Quartier> findAll();
    Optional<Quartier> findById(Integer id);
    Quartier save(Quartier quartier);
    void deleteById(Integer id);
}