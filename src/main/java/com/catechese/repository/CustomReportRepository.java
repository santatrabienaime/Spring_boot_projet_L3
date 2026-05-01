package com.catechese.repository;

import com.catechese.model.CustomReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomReportRepository extends JpaRepository<CustomReport, Long> {
    
    /**
     * Trouver les rapports d'un utilisateur ou publics
     */
    List<CustomReport> findByCreatedByOrIsPublicTrue(String createdBy);
    
    /**
     * Trouver les rapports publics
     */
    List<CustomReport> findByIsPublicTrue();
    
    /**
     * Trouver les rapports d'un utilisateur spécifique
     */
    List<CustomReport> findByCreatedBy(String createdBy);
    
    /**
     * Trouver les rapports avec planification activée
     */
    List<CustomReport> findByScheduleEnabledTrue();
    
    /**
     * Trouver les rapports par format de sortie
     */
    List<CustomReport> findByOutputFormat(String outputFormat);
    
    /**
     * Rechercher des rapports par nom (contient)
     */
    List<CustomReport> findByNameContainingIgnoreCase(String name);
    
    /**
     * Page des rapports d'un utilisateur ou publics
     */
    Page<CustomReport> findByCreatedByOrIsPublicTrue(String createdBy, Pageable pageable);
    
    /**
     * Compter les rapports d'un utilisateur
     */
    long countByCreatedBy(String createdBy);
    
    /**
     * Supprimer les rapports d'un utilisateur
     */
    void deleteByCreatedBy(String createdBy);
    
    /**
     * Recherche avancée de rapports
     */
    @Query("SELECT r FROM CustomReport r WHERE " +
           "(r.createdBy = :username OR r.isPublic = true) AND " +
           "(:search IS NULL OR LOWER(r.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(r.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<CustomReport> searchReports(@Param("username") String username,
                                     @Param("search") String search,
                                     Pageable pageable);
    
    /**
     * Obtenir les rapports les plus utilisés
     */
    @Query("SELECT r, COUNT(r) FROM CustomReport r GROUP BY r ORDER BY COUNT(r) DESC")
    List<Object[]> getMostUsedReports(Pageable pageable);
}
