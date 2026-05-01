// AuditLogEnhancedRepository.java - Version complète
package com.catechese.repository;

import com.catechese.model.AuditLogEnhanced;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogEnhancedRepository extends JpaRepository<AuditLogEnhanced, Long> {
    
    Page<AuditLogEnhanced> findByUsernameOrderByTimestampDesc(String username, Pageable pageable);
    
    Page<AuditLogEnhanced> findByActionContainingIgnoreCase(String action, Pageable pageable);
    
    Page<AuditLogEnhanced> findByTimestampBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);
    
    Page<AuditLogEnhanced> findByEntityTypeAndEntityId(String entityType, String entityId, Pageable pageable);
    
    long countByTimestampBetween(LocalDateTime start, LocalDateTime end);
    
    // Cette méthode est correcte ici (dans AuditLogEnhancedRepository)
    List<AuditLogEnhanced> findByTimestampBefore(LocalDateTime timestamp);
    
    @Query("SELECT a.action, COUNT(a) FROM AuditLogEnhanced a GROUP BY a.action ORDER BY COUNT(a) DESC")
    List<Object[]> getActionFrequency();
    
    @Query("SELECT FUNCTION('DATE', a.timestamp) as date, COUNT(a) FROM AuditLogEnhanced a " +
           "WHERE a.timestamp BETWEEN :start AND :end GROUP BY FUNCTION('DATE', a.timestamp)")
    List<Object[]> getDailyActivity(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT a.status, COUNT(a) FROM AuditLogEnhanced a GROUP BY a.status")
    List<Object[]> getStatusSummary();
    
    @Query("SELECT a.username, COUNT(a) FROM AuditLogEnhanced a WHERE a.timestamp BETWEEN :start AND :end " +
           "GROUP BY a.username ORDER BY COUNT(a) DESC")
    List<Object[]> getTopActiveUsers(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
