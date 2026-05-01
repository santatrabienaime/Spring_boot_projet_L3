package com.catechese.repository;

import com.catechese.model.Quartier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface QuartierRepository extends JpaRepository<Quartier, Integer> {
    
    // Ajouter cette méthode
    Optional<Quartier> findByNomQuar(String nomQuar);
}
