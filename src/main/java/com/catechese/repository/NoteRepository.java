package com.catechese.repository;

import com.catechese.model.Classe;
import com.catechese.model.Etudiant;
import com.catechese.model.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Integer> {
    
    Optional<Note> findByEtudiantAndTrimestreAndAnneeScolaire(Etudiant etudiant, Integer trimestre, String anneeScolaire);
    
    List<Note> findByClasseAndTrimestreAndAnneeScolaireOrderByEtudiantNomAscEtudiantPrenomAsc(
            Classe classe, Integer trimestre, String anneeScolaire);
    
    @Query("SELECT n FROM Note n WHERE n.classe.idC = :classeId AND n.trimestre = :trimestre AND n.anneeScolaire = :anneeScolaire ORDER BY n.etudiant.nom ASC, n.etudiant.prenom ASC")
    List<Note> findByClasseIdAndTrimestreAndAnneeScolaire(@Param("classeId") Integer classeId, 
                                                           @Param("trimestre") Integer trimestre, 
                                                           @Param("anneeScolaire") String anneeScolaire);
    
    boolean existsByEtudiantAndTrimestreAndAnneeScolaire(Etudiant etudiant, Integer trimestre, String anneeScolaire);
}