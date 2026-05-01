package com.catechese.service;

import com.catechese.model.Quartier;
import com.catechese.repository.QuartierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class QuartierServiceImpl implements QuartierService {

    @Autowired
    private QuartierRepository quartierRepository;

    @Override
    public List<Quartier> findAll() {
        return quartierRepository.findAll();
    }

    @Override
    public Optional<Quartier> findById(Integer id) {
        return quartierRepository.findById(id);
    }

    @Override
    public Quartier save(Quartier quartier) {
        return quartierRepository.save(quartier);
    }

    @Override
    public void deleteById(Integer id) {
        quartierRepository.deleteById(id);
    }
}