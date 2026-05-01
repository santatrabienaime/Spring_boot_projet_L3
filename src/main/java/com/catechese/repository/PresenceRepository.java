// PresenceRepository.java - Version corrigée
package com.catechese.repository;

import com.catechese.model.Etudiant;
import com.catechese.model.Presence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PresenceRepository extends JpaRepository<Presence, Long> {
    
    Optional<Presence> findByEtudiantAndDatePresence(Etudiant etudiant, LocalDate date);
    
    List<Presence> findByEtudiantOrderByDatePresenceDesc(Etudiant etudiant);
    
    List<Presence> findByDatePresence(LocalDate date);
    
    List<Presence> findByDatePresenceBetween(LocalDate startDate, LocalDate endDate);
    
    List<Presence> findByEtudiantAndDatePresenceBetween(Etudiant etudiant, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT p FROM Presence p WHERE p.datePresence BETWEEN :startDate AND :endDate AND p.etudiant.classe.idC = :classeId")
    List<Presence> findByDateRangeAndClasse(@Param("startDate") LocalDate startDate, 
                                             @Param("endDate") LocalDate endDate, 
                                             @Param("classeId") Integer classeId);
    
    long countByDatePresenceAndStatus(LocalDate date, String status);
    
    @Query("SELECT p.datePresence, COUNT(p) FROM Presence p GROUP BY p.datePresence ORDER BY p.datePresence DESC")
    List<Object[]> getDailyPresenceCount();
    
    // Supprimer cette méthode car elle n'appartient pas à PresenceRepository:
    // List<AuditLogEnhanced> findByTimestampBefore(LocalDateTime cutoff);
}
