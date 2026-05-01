package com.catechese.service;

import com.catechese.model.Classe;
import com.catechese.model.Note;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface NoteService {
    
    Note saveOrUpdateNote(Note note);
    
    Optional<Note> getNoteByEtudiantAndTrimestreAndAnnee(Integer etudiantId, Integer trimestre, String anneeScolaire);
    
    List<Note> getNotesByClasseAndTrimestreAndAnnee(Integer classeId, Integer trimestre, String anneeScolaire);
    
    void deleteNote(Integer id);
    
    void saveAllNotes(List<Note> notes);
    
    Map<Integer, Note> getNotesMapForClasse(Integer classeId, Integer trimestre, String anneeScolaire);
    
    String getCurrentAnneeScolaire();
    
    List<String> getAvailableAnneesScolaires();
}