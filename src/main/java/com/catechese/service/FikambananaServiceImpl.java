package com.catechese.service;

import com.catechese.model.Fikambanana;
import com.catechese.repository.FikambananaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class FikambananaServiceImpl implements FikambananaService {

    @Autowired
    private FikambananaRepository fikambananaRepository;

    @Override
    public List<Fikambanana> findAll() {
        return fikambananaRepository.findAll();
    }

    @Override
    public Optional<Fikambanana> findById(Integer id) {
        return fikambananaRepository.findById(id);
    }

    @Override
    public Fikambanana save(Fikambanana fikambanana) {
        return fikambananaRepository.save(fikambanana);
    }

    @Override
    public void deleteById(Integer id) {
        fikambananaRepository.deleteById(id);
    }
}