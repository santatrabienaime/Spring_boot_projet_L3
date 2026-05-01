// ClasseServiceImpl.java
package com.catechese.service;

import com.catechese.model.Classe;
import com.catechese.repository.ClasseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ClasseServiceImpl implements ClasseService {

    @Autowired
    private ClasseRepository classeRepository;

    @Override
    public List<Classe> findAll() {
        return classeRepository.findAll();
    }

    @Override
    public Optional<Classe> findById(Integer id) {
        return classeRepository.findById(id);
    }

    @Override
    public Classe save(Classe classe) {
        return classeRepository.save(classe);
    }

    @Override
    public void deleteById(Integer id) {
        classeRepository.deleteById(id);
    }
}