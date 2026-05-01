package com.catechese.repository;

import com.catechese.model.CourseSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CourseScheduleRepository extends JpaRepository<CourseSchedule, Long> {
    
    /**
     * Trouver tous les cours d'une classe
     */
    List<CourseSchedule> findByClasseIdCOrderByDateAsc(Integer classeId);
    
    /**
     * Trouver les cours entre deux dates
     */
    List<CourseSchedule> findByDateBetweenOrderByDateAsc(LocalDate start, LocalDate end);
    
    /**
     * Trouver les cours à venir après une date
     */
    List<CourseSchedule> findByDateAfterAndCancelledFalseOrderByDateAsc(LocalDate date);
    
    /**
     * Trouver les cours d'une classe entre deux dates
     */
    List<CourseSchedule> findByClasseIdCAndDateBetweenOrderByDateAsc(Integer classeId, LocalDate start, LocalDate end);
    
    /**
     * Trouver les cours d'une classe à venir
     */
    List<CourseSchedule> findByClasseIdCAndDateAfterAndCancelledFalseOrderByDateAsc(Integer classeId, LocalDate date);
    
    /**
     * Trouver les N prochains cours
     */
    @Query("SELECT c FROM CourseSchedule c WHERE c.date >= :from AND c.cancelled = false ORDER BY c.date ASC LIMIT :limit")
    List<CourseSchedule> findTopNByDateAfterOrderByDateAsc(@Param("from") LocalDate from, @Param("limit") int limit);
    
    /**
     * Trouver les cours d'une date spécifique
     */
    List<CourseSchedule> findByDate(LocalDate date);
    
    /**
     * Trouver les cours non annulés d'une classe
     */
    List<CourseSchedule> findByClasseIdCAndCancelledFalseOrderByDateAsc(Integer classeId);
    
    /**
     * Compter les cours d'une classe
     */
    long countByClasseIdC(Integer classeId);
    
    /**
     * Supprimer les cours avant une date
     */
    void deleteByDateBefore(LocalDate date);
    
    /**
     * Vérifier s'il y a conflit d'horaire
     */
    @Query("SELECT COUNT(c) > 0 FROM CourseSchedule c WHERE c.classe.idC = :classeId AND c.date = :date AND " +
           "((c.startTime <= :endTime AND c.endTime >= :startTime)) AND c.cancelled = false")
    boolean hasConflict(@Param("classeId") Integer classeId, 
                        @Param("date") LocalDate date,
                        @Param("startTime") java.time.LocalTime startTime,
                        @Param("endTime") java.time.LocalTime endTime);
}
