package com.catechese.service;

import com.catechese.model.Fikambanana;
import java.util.List;
import java.util.Optional;

public interface FikambananaService {
    List<Fikambanana> findAll();
    Optional<Fikambanana> findById(Integer id);
    Fikambanana save(Fikambanana fikambanana);
    void deleteById(Integer id);
}