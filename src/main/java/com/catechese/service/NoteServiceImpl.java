package com.catechese.service;

import com.catechese.model.Classe;
import com.catechese.model.Etudiant;
import com.catechese.model.Note;
import com.catechese.repository.NoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class NoteServiceImpl implements NoteService {
    
    @Autowired
    private NoteRepository noteRepository;
    
    @Autowired
    private ClasseService classeService;
    
    @Autowired
    private EtudiantService etudiantService;
    
    @Override
    @Transactional
    public Note saveOrUpdateNote(Note note) {
        note.setDateSaisie(LocalDateTime.now());
        return noteRepository.save(note);
    }
    
    @Override
    public Optional<Note> getNoteByEtudiantAndTrimestreAndAnnee(Integer etudiantId, Integer trimestre, String anneeScolaire) {
        Optional<Etudiant> etudiant = etudiantService.findById(etudiantId);
        if (etudiant.isPresent()) {
            return noteRepository.findByEtudiantAndTrimestreAndAnneeScolaire(etudiant.get(), trimestre, anneeScolaire);
        }
        return Optional.empty();
    }
    
    @Override
    public List<Note> getNotesByClasseAndTrimestreAndAnnee(Integer classeId, Integer trimestre, String anneeScolaire) {
        return noteRepository.findByClasseIdAndTrimestreAndAnneeScolaire(classeId, trimestre, anneeScolaire);
    }
    
    @Override
    @Transactional
    public void deleteNote(Integer id) {
        noteRepository.deleteById(id);
    }
    
    @Override
    @Transactional
    public void saveAllNotes(List<Note> notes) {
        for (Note note : notes) {
            note.setDateSaisie(LocalDateTime.now());
        }
        noteRepository.saveAll(notes);
    }
    
    @Override
    public Map<Integer, Note> getNotesMapForClasse(Integer classeId, Integer trimestre, String anneeScolaire) {
        List<Note> notes = getNotesByClasseAndTrimestreAndAnnee(classeId, trimestre, anneeScolaire);
        return notes.stream().collect(Collectors.toMap(
            note -> note.getEtudiant().getId(),
            note -> note
        ));
    }
    
    @Override
    public String getCurrentAnneeScolaire() {
        int year = LocalDate.now().getYear();
        int month = LocalDate.now().getMonthValue();
        // If month is before July (7), we're in the previous academic year's second semester
        if (month < 7) {
            return (year - 1) + "-" + year;
        } else {
            return year + "-" + (year + 1);
        }
    }
    
    @Override
    public List<String> getAvailableAnneesScolaires() {
        int currentYear = LocalDate.now().getYear();
        List<String> years = new ArrayList<>();
        // Generate last 5 academic years
        for (int i = -2; i <= 2; i++) {
            int startYear = currentYear + i;
            years.add(startYear + "-" + (startYear + 1));
        }
        return years;
    }
}