package com.catechese.service;

import com.catechese.model.Classe;
import java.util.List;
import java.util.Optional;

public interface ClasseService {
    List<Classe> findAll();
    Optional<Classe> findById(Integer id);
    Classe save(Classe classe);
    void deleteById(Integer id);
}