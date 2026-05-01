package com.catechese.service;

import com.catechese.model.*;
import com.catechese.repository.*;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EtudiantServiceImpl implements EtudiantService {

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private ClasseRepository classeRepository;

    @Autowired
    private QuartierRepository quartierRepository;

    @Autowired
    private FikambananaRepository fikambananaRepository;

    @Override
    public List<Object[]> countByClasse() {
        return etudiantRepository.countByClasse();
    }

    @Override
    public List<Object[]> countByQuartier() {
        return etudiantRepository.countByQuartier();
    }

    @Override
    public List<Object[]> countByFikambanana() {
        return etudiantRepository.countByFikambanana();
    }

    @Override
    public List<Object[]> countBySexe() {
        return etudiantRepository.countBySexe();
    }
    
    @Override
    public List<Object[]> countByAgeGroup() {
        return etudiantRepository.countByAgeGroup();
    }

    @Override
    public List<Etudiant> findAll() {
        return etudiantRepository.findAll();
    }

    @Override
    public Page<Etudiant> findAll(Pageable pageable) {
        return etudiantRepository.findAll(pageable);
    }

    @Override
    public Optional<Etudiant> findById(Integer id) {
        return etudiantRepository.findById(id);
    }

    @Override
@Transactional
public Etudiant save(Etudiant etudiant) {
    if (etudiant.getId() == null) {
        etudiant.setDateInscription(LocalDateTime.now());
    }
    return etudiantRepository.save(etudiant);
}

    @Override
    @Transactional
    public void deleteById(Integer id) {
        etudiantRepository.deleteById(id);
    }

    @Override
    public Page<Etudiant> search(String nom, String prenom, Integer classeId, Integer quartierId, Integer fikambananaId, Pageable pageable) {
        Specification<Etudiant> spec = Specification.where(null);

        if (nom != null && !nom.isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("nom")), "%" + nom.toLowerCase() + "%"));
        }
        if (prenom != null && !prenom.isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("prenom")), "%" + prenom.toLowerCase() + "%"));
        }
        if (classeId != null) {
            Classe classe = classeRepository.findById(classeId).orElse(null);
            if (classe != null) {
                spec = spec.and((root, query, cb) -> cb.equal(root.get("classe"), classe));
            }
        }
        if (quartierId != null) {
            Quartier quartier = quartierRepository.findById(quartierId).orElse(null);
            if (quartier != null) {
                spec = spec.and((root, query, cb) -> cb.equal(root.get("quartier"), quartier));
            }
        }
        if (fikambananaId != null) {
            Fikambanana fikambanana = fikambananaRepository.findById(fikambananaId).orElse(null);
            if (fikambanana != null) {
                spec = spec.and((root, query, cb) -> cb.equal(root.get("fikambanana"), fikambanana));
            }
        }
        return etudiantRepository.findAll(spec, pageable);
    }

    @Override
    public List<Etudiant> findAllByClasse(Integer classeId) {
        Classe classe = classeRepository.findById(classeId).orElse(null);
        if (classe != null) {
            return etudiantRepository.findAll((root, query, cb) -> cb.equal(root.get("classe"), classe));
        }
        return List.of();
    }

    @Override
    public List<Etudiant> findAllByQuartier(Integer quartierId) {
        Quartier quartier = quartierRepository.findById(quartierId).orElse(null);
        if (quartier != null) {
            return etudiantRepository.findAll((root, query, cb) -> cb.equal(root.get("quartier"), quartier));
        }
        return List.of();
    }

    @Override
    public List<Etudiant> findAllByFikambanana(Integer fikambananaId) {
        Fikambanana fikambanana = fikambananaRepository.findById(fikambananaId).orElse(null);
        if (fikambanana != null) {
            return etudiantRepository.findAll((root, query, cb) -> cb.equal(root.get("fikambanana"), fikambanana));
        }
        return List.of();
    }

    @Override
    public List<Etudiant> findNonBaptised() {
        return etudiantRepository.findNonBaptised();
    }
    
    @Override
    public List<Etudiant> findNonBaptisedByClasse(Integer classeId) {
        return etudiantRepository.findNonBaptisedByClasse(classeId);
    }
    
    // Ampio ao amin'ny EtudiantServiceImpl

@Override
public List<Etudiant> findAllByClasseId(Integer classeId) {
    return etudiantRepository.findAllByClasseId(classeId);
}

@Override
public List<Etudiant> findAllWithPhoneNumber() {
    return etudiantRepository.findAllWithPhoneNumber();
}


}
