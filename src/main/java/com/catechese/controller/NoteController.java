package com.catechese.controller;

import com.catechese.model.Classe;
import com.catechese.model.Etudiant;
import com.catechese.model.Note;
import com.catechese.service.ClasseService;
import com.catechese.service.EtudiantService;
import com.catechese.service.NoteService;
import com.catechese.utils.NoteExportUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/admin/notes")
public class NoteController {
    
    @Autowired
    private NoteService noteService;
    
    @Autowired
    private ClasseService classeService;
    
    @Autowired
    private EtudiantService etudiantService;
    
    @Autowired
    private NoteExportUtil noteExportUtil;
    
    @GetMapping("/classe/selection")
    public String showClasseSelection(Model model) {
        model.addAttribute("classes", classeService.findAll());
        model.addAttribute("trimestres", List.of(1, 2, 3));
        model.addAttribute("anneesScolaires", noteService.getAvailableAnneesScolaires());
        model.addAttribute("currentAnnee", noteService.getCurrentAnneeScolaire());
        return "admin/notes/classe-selection";
    }
    
    // Méthode pour gérer les query parameters (depuis le formulaire de sélection)
    @GetMapping("/classe")
    public String showNotesByClasseWithParams(@RequestParam Integer classeId,
                                              @RequestParam(defaultValue = "1") int trimestre,
                                              @RequestParam(required = false) String anneeScolaire,
                                              Model model) {
        if (anneeScolaire == null || anneeScolaire.isEmpty()) {
            anneeScolaire = noteService.getCurrentAnneeScolaire();
        }
        
        Optional<Classe> classeOpt = classeService.findById(classeId);
        if (!classeOpt.isPresent()) {
            return "redirect:/admin/notes/classe/selection";
        }
        
        Classe classe = classeOpt.get();
        List<Etudiant> etudiants = classe.getEtudiants();
        
        // Sort students alphabetically
        etudiants.sort((e1, e2) -> {
            int nomCompare = e1.getNom().compareToIgnoreCase(e2.getNom());
            if (nomCompare != 0) return nomCompare;
            return e1.getPrenom().compareToIgnoreCase(e2.getPrenom());
        });
        
        Map<Integer, Note> notesMap = noteService.getNotesMapForClasse(classeId, trimestre, anneeScolaire);
        
        model.addAttribute("classe", classe);
        model.addAttribute("etudiants", etudiants);
        model.addAttribute("notesMap", notesMap);
        model.addAttribute("trimestre", trimestre);
        model.addAttribute("trimestres", List.of(1, 2, 3));
        model.addAttribute("anneeScolaire", anneeScolaire);
        model.addAttribute("anneesScolaires", noteService.getAvailableAnneesScolaires());
        
        return "admin/notes/classe-notes";
    }
    
    // Méthode pour gérer les path variables (pour compatibilité)
    @GetMapping("/classe/{classeId}")
    public String showNotesByClasse(@PathVariable Integer classeId,
                                    @RequestParam(defaultValue = "1") int trimestre,
                                    @RequestParam(required = false) String anneeScolaire,
                                    Model model) {
        if (anneeScolaire == null || anneeScolaire.isEmpty()) {
            anneeScolaire = noteService.getCurrentAnneeScolaire();
        }
        
        Optional<Classe> classeOpt = classeService.findById(classeId);
        if (!classeOpt.isPresent()) {
            return "redirect:/admin/notes/classe/selection";
        }
        
        Classe classe = classeOpt.get();
        List<Etudiant> etudiants = classe.getEtudiants();
        
        // Sort students alphabetically
        etudiants.sort((e1, e2) -> {
            int nomCompare = e1.getNom().compareToIgnoreCase(e2.getNom());
            if (nomCompare != 0) return nomCompare;
            return e1.getPrenom().compareToIgnoreCase(e2.getPrenom());
        });
        
        Map<Integer, Note> notesMap = noteService.getNotesMapForClasse(classeId, trimestre, anneeScolaire);
        
        model.addAttribute("classe", classe);
        model.addAttribute("etudiants", etudiants);
        model.addAttribute("notesMap", notesMap);
        model.addAttribute("trimestre", trimestre);
        model.addAttribute("trimestres", List.of(1, 2, 3));
        model.addAttribute("anneeScolaire", anneeScolaire);
        model.addAttribute("anneesScolaires", noteService.getAvailableAnneesScolaires());
        
        return "admin/notes/classe-notes";
    }
    
    @PostMapping("/save")
    public String saveNotes(@RequestParam Integer classeId,
                            @RequestParam Integer trimestre,
                            @RequestParam String anneeScolaire,
                            @RequestParam Map<String, String> allParams,
                            Principal principal,
                            RedirectAttributes redirectAttributes) {
        
        Optional<Classe> classeOpt = classeService.findById(classeId);
        if (!classeOpt.isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Classe non trouvée");
            return "redirect:/admin/notes/classe/selection";
        }
        
        Classe classe = classeOpt.get();
        List<Note> notesToSave = new ArrayList<>();
        
        for (Etudiant etudiant : classe.getEtudiants()) {
            String samediKey = "noteSamedi_" + etudiant.getId();
            String dimancheKey = "noteDimanche_" + etudiant.getId();
            
            String samediStr = allParams.get(samediKey);
            String dimancheStr = allParams.get(dimancheKey);
            
            Note note;
            Optional<Note> existingNote = noteService.getNoteByEtudiantAndTrimestreAndAnnee(
                etudiant.getId(), trimestre, anneeScolaire);
            
            if (existingNote.isPresent()) {
                note = existingNote.get();
            } else {
                note = new Note();
                note.setEtudiant(etudiant);
                note.setClasse(classe);
                note.setTrimestre(trimestre);
                note.setAnneeScolaire(anneeScolaire);
            }
            
            if (samediStr != null && !samediStr.isEmpty()) {
                try {
                    double value = Double.parseDouble(samediStr);
                    note.setNoteSamedi(Math.min(value, 20.0));
                } catch (NumberFormatException e) {
                    note.setNoteSamedi(0.0);
                }
            } else {
                note.setNoteSamedi(0.0);
            }
            
            if (dimancheStr != null && !dimancheStr.isEmpty()) {
                try {
                    double value = Double.parseDouble(dimancheStr);
                    note.setNoteDimanche(Math.min(value, 20.0));
                } catch (NumberFormatException e) {
                    note.setNoteDimanche(0.0);
                }
            } else {
                note.setNoteDimanche(0.0);
            }
            
            note.setSaisiPar(principal.getName());
            notesToSave.add(note);
        }
        
        noteService.saveAllNotes(notesToSave);
        redirectAttributes.addFlashAttribute("success", "Notes enregistrées avec succès pour le " + getTrimestreNom(trimestre) + " trimestre");
        
        return "redirect:/admin/notes/classe?classeId=" + classeId + "&trimestre=" + trimestre + "&anneeScolaire=" + anneeScolaire;
    }
    
    private String getTrimestreNom(int trimestre) {
        switch (trimestre) {
            case 1: return "1er";
            case 2: return "2ème";
            case 3: return "3ème";
            default: return trimestre + "ème";
        }
    }
    
    // Export methods
    @GetMapping("/export/pdf/classe/{classeId}")
    public void exportPdf(@PathVariable Integer classeId,
                          @RequestParam(defaultValue = "1") int trimestre,
                          @RequestParam(required = false) String anneeScolaire,
                          HttpServletResponse response) throws Exception {
        
        if (anneeScolaire == null || anneeScolaire.isEmpty()) {
            anneeScolaire = noteService.getCurrentAnneeScolaire();
        }
        
        Optional<Classe> classeOpt = classeService.findById(classeId);
        if (!classeOpt.isPresent()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        
        List<Note> notes = noteService.getNotesByClasseAndTrimestreAndAnnee(classeId, trimestre, anneeScolaire);
        String title = "Notes - " + classeOpt.get().getNomC() + " - " + getTrimestreNom(trimestre) + " trimestre " + anneeScolaire;
        
        noteExportUtil.exportNotesToPdf(notes, classeOpt.get(), trimestre, anneeScolaire, response, title);
    }
    
    @GetMapping("/export/excel/classe/{classeId}")
    public void exportExcel(@PathVariable Integer classeId,
                            @RequestParam(defaultValue = "1") int trimestre,
                            @RequestParam(required = false) String anneeScolaire,
                            HttpServletResponse response) throws Exception {
        
        if (anneeScolaire == null || anneeScolaire.isEmpty()) {
            anneeScolaire = noteService.getCurrentAnneeScolaire();
        }
        
        Optional<Classe> classeOpt = classeService.findById(classeId);
        if (!classeOpt.isPresent()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        
        List<Note> notes = noteService.getNotesByClasseAndTrimestreAndAnnee(classeId, trimestre, anneeScolaire);
        String title = "Notes_" + classeOpt.get().getNomC() + "_T" + trimestre + "_" + anneeScolaire;
        
        noteExportUtil.exportNotesToExcel(notes, classeOpt.get(), trimestre, anneeScolaire, response, title);
    }
    
    // Ajouter cette méthode pour l'API AJAX
@GetMapping("/api/classe/{classeId}")
@ResponseBody
public List<Map<String, Object>> getNotesApi(@PathVariable Integer classeId,
                                              @RequestParam(defaultValue = "1") int trimestre,
                                              @RequestParam(required = false) String anneeScolaire) {
    if (anneeScolaire == null || anneeScolaire.isEmpty()) {
        anneeScolaire = noteService.getCurrentAnneeScolaire();
    }
    
    List<Note> notes = noteService.getNotesByClasseAndTrimestreAndAnnee(classeId, trimestre, anneeScolaire);
    List<Map<String, Object>> result = new ArrayList<>();
    
    for (Note note : notes) {
        Map<String, Object> noteMap = new HashMap<>();
        noteMap.put("etudiantId", note.getEtudiant().getId());
        noteMap.put("noteSamedi", note.getNoteSamedi());
        noteMap.put("noteDimanche", note.getNoteDimanche());
        noteMap.put("totalNote", note.getTotalNote());
        result.add(noteMap);
    }
    
    return result;
}
    
    @GetMapping("/export/word/classe/{classeId}")
    public void exportWord(@PathVariable Integer classeId,
                           @RequestParam(defaultValue = "1") int trimestre,
                           @RequestParam(required = false) String anneeScolaire,
                           HttpServletResponse response) throws Exception {
        
        if (anneeScolaire == null || anneeScolaire.isEmpty()) {
            anneeScolaire = noteService.getCurrentAnneeScolaire();
        }
        
        Optional<Classe> classeOpt = classeService.findById(classeId);
        if (!classeOpt.isPresent()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        
        List<Note> notes = noteService.getNotesByClasseAndTrimestreAndAnnee(classeId, trimestre, anneeScolaire);
        String title = "Notes_" + classeOpt.get().getNomC() + "_T" + trimestre + "_" + anneeScolaire;
        
        noteExportUtil.exportNotesToWord(notes, classeOpt.get(), trimestre, anneeScolaire, response, title);
    }
}