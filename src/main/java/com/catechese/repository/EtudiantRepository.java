package com.catechese.repository;

import com.catechese.model.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EtudiantRepository extends JpaRepository<Etudiant, Integer>, JpaSpecificationExecutor<Etudiant> {

    // Comptage par classe
    @Query("SELECT e.classe.idC, e.classe.nomC, COUNT(e) FROM Etudiant e WHERE e.classe IS NOT NULL GROUP BY e.classe.idC, e.classe.nomC")
    List<Object[]> countByClasse();

    // Comptage par quartier
    @Query("SELECT e.quartier.idQ, e.quartier.nomQuar, COUNT(e) FROM Etudiant e WHERE e.quartier IS NOT NULL GROUP BY e.quartier.idQ, e.quartier.nomQuar")
    List<Object[]> countByQuartier();

    // Comptage par fikambanana
    @Query("SELECT e.fikambanana.idF, e.fikambanana.nomFik, COUNT(e) FROM Etudiant e WHERE e.fikambanana IS NOT NULL GROUP BY e.fikambanana.idF, e.fikambanana.nomFik")
    List<Object[]> countByFikambanana();
    
    // Comptage par sexe
    @Query("SELECT e.sexe, COUNT(e) FROM Etudiant e GROUP BY e.sexe")
    List<Object[]> countBySexe();
    
    // Comptage par tranche d'âge - Version PostgreSQL
    @Query(value = "SELECT " +
           "CASE " +
           "  WHEN EXTRACT(YEAR FROM age(CURRENT_DATE, date_naiss)) < 10 THEN 'Moins de 10 ans' " +
           "  WHEN EXTRACT(YEAR FROM age(CURRENT_DATE, date_naiss)) BETWEEN 10 AND 14 THEN '10-14 ans' " +
           "  WHEN EXTRACT(YEAR FROM age(CURRENT_DATE, date_naiss)) BETWEEN 15 AND 18 THEN '15-18 ans' " +
           "  ELSE 'Plus de 18 ans' " +
           "END as tranche_age, " +
           "COUNT(*) " +
           "FROM etudiant " +
           "WHERE date_naiss IS NOT NULL " +
           "GROUP BY tranche_age", nativeQuery = true)
    List<Object[]> countByAgeGroup();
    
    // Non baptisés
    @Query("SELECT e FROM Etudiant e WHERE e.dateBapteme IS NULL")
    List<Etudiant> findNonBaptised();
    
    @Query("SELECT e FROM Etudiant e WHERE e.dateBapteme IS NULL AND e.classe.idC = :classeId")
    List<Etudiant> findNonBaptisedByClasse(@Param("classeId") Integer classeId);
    // Ampio ao amin'ny EtudiantRepository.java

/**
 * Trouver tous les étudiants d'une classe
 */
@Query("SELECT e FROM Etudiant e WHERE e.classe.idC = :classeId")
List<Etudiant> findAllByClasseId(@Param("classeId") Integer classeId);


/**
 * Trouver les étudiants avec numéro de téléphone parent non vide
 */
@Query("SELECT e FROM Etudiant e WHERE e.telephoneParent IS NOT NULL AND e.telephoneParent != ''")
List<Etudiant> findAllWithPhoneNumber();
}
