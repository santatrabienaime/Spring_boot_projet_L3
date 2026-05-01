package com.catechese.repository;

import com.catechese.model.Fikambanana;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface FikambananaRepository extends JpaRepository<Fikambanana, Integer> {
    
    // Ajouter cette méthode
    Optional<Fikambanana> findByNomFik(String nomFik);
}
