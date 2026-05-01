package com.catechese.service;

import com.catechese.model.Etudiant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface EtudiantService {
    List<Object[]> countByClasse();
    List<Object[]> countByQuartier();
    List<Object[]> countByFikambanana();
    List<Object[]> countBySexe();
    List<Object[]> countByAgeGroup();
    List<Etudiant> findAll();
    Page<Etudiant> findAll(Pageable pageable);
    Optional<Etudiant> findById(Integer id);
    Etudiant save(Etudiant etudiant);
    void deleteById(Integer id);
    Page<Etudiant> search(String nom, String prenom, Integer classeId, Integer quartierId, Integer fikambananaId, Pageable pageable);
    List<Etudiant> findAllByClasse(Integer classeId);
    List<Etudiant> findAllByQuartier(Integer quartierId);
    List<Etudiant> findAllByFikambanana(Integer fikambananaId);
    List<Etudiant> findNonBaptised();
    List<Etudiant> findNonBaptisedByClasse(Integer classeId);
    // Ampio ao amin'ny EtudiantService interface

List<Etudiant> findAllByClasseId(Integer classeId);
List<Etudiant> findAllWithPhoneNumber();
}
