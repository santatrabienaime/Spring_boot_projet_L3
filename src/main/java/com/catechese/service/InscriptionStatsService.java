// InscriptionStatsService.java
package com.catechese.service;

import com.catechese.repository.EtudiantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class InscriptionStatsService {
    
    @Autowired
    private EtudiantRepository etudiantRepository;
    
    public Map<String, Object> getInscriptionStats() {
        Map<String, Object> stats = new HashMap<>();
        
        LocalDateTime today = LocalDateTime.now();
        LocalDateTime weekAgo = today.minusDays(7);
        LocalDateTime monthAgo = today.minusDays(30);
        
        // Statistiques des inscriptions
        // (Nécessite d'ajouter un champ dateInscription dans Etudiant)
        
        return stats;
    }
}
