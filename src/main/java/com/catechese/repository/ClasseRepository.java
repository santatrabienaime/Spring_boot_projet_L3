package com.catechese.repository;

import com.catechese.model.Classe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ClasseRepository extends JpaRepository<Classe, Integer> {
    
    // Ajouter cette méthode
    Optional<Classe> findByNomC(String nomC);
}
