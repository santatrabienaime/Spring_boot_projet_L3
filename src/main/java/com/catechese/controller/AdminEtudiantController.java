package com.catechese.controller;

import com.catechese.model.*;
import com.catechese.service.*;
import com.catechese.utils.ExportUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;

@Controller
@RequestMapping("/admin/etudiants")
public class AdminEtudiantController {

    @Autowired
    private EtudiantService etudiantService;

    @Autowired
    private ClasseService classeService;

    @Autowired
    private QuartierService quartierService;

    @Autowired
    private FikambananaService fikambananaService;

    @Autowired
    private ExportUtil exportUtil;
    
    @Autowired
    private UserService userService;

    @GetMapping
    public String listEtudiants(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) String prenom,
            @RequestParam(required = false) Integer classeId,
            @RequestParam(required = false) Integer quartierId,
            @RequestParam(required = false) Integer fikambananaId,
            Model model,
            Principal principal) {
        
        User currentUser = userService.findByEmail(principal.getName());
        
        if (currentUser.getRole() == Role.CATECHISTE && currentUser.getClasseAttribuee() != null) {
            classeId = currentUser.getClasseAttribuee().getIdC();
            model.addAttribute("classeRestreinte", true);
            model.addAttribute("nomClasse", currentUser.getClasseAttribuee().getNomC());
        }

        Page<Etudiant> etudiantPage = etudiantService.search(nom, prenom, classeId, quartierId, fikambananaId, PageRequest.of(page, size));

        model.addAttribute("etudiantPage", etudiantPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", etudiantPage.getTotalPages());
        model.addAttribute("totalItems", etudiantPage.getTotalElements());
        model.addAttribute("nom", nom);
        model.addAttribute("prenom", prenom);
        model.addAttribute("classeId", classeId);
        model.addAttribute("quartierId", quartierId);
        model.addAttribute("fikambananaId", fikambananaId);

        model.addAttribute("classes", classeService.findAll());
        model.addAttribute("quartiers", quartierService.findAll());
        model.addAttribute("fikambananas", fikambananaService.findAll());

        return "admin/etudiants/list";
    }

    @GetMapping("/non-baptises")
    public String listNonBaptises(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer classeId,
            Model model,
            Principal principal) {
        
        User currentUser = userService.findByEmail(principal.getName());
        
        if (currentUser.getRole() == Role.CATECHISTE && currentUser.getClasseAttribuee() != null) {
            classeId = currentUser.getClasseAttribuee().getIdC();
            model.addAttribute("classeRestreinte", true);
        }
        
        List<Etudiant> etudiants;
        String titre = "Liste des étudiants non baptisés";
        
        if (classeId != null && classeId > 0) {
            etudiants = etudiantService.findNonBaptisedByClasse(classeId);
            Classe classe = classeService.findById(classeId).orElse(null);
            if (classe != null) {
                titre += " - Classe: " + classe.getNomC();
            }
        } else {
            etudiants = etudiantService.findNonBaptised();
        }
        
        int start = page * size;
        int end = Math.min(start + size, etudiants.size());
        List<Etudiant> pageContent = start < etudiants.size() ? etudiants.subList(start, end) : List.of();
        
        Page<Etudiant> etudiantPage = new PageImpl<>(pageContent, PageRequest.of(page, size), etudiants.size());
        
        model.addAttribute("etudiantPage", etudiantPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", (int) Math.ceil((double) etudiants.size() / size));
        model.addAttribute("totalItems", etudiants.size());
        model.addAttribute("classeId", classeId);
        model.addAttribute("classes", classeService.findAll());
        model.addAttribute("titre", titre);
        
        return "admin/etudiants/non-baptises";
    }

    @GetMapping("/add")
    public String showAddForm(Model model, Principal principal) {
        model.addAttribute("etudiant", new Etudiant());
        model.addAttribute("classes", classeService.findAll());
        model.addAttribute("quartiers", quartierService.findAll());
        model.addAttribute("fikambananas", fikambananaService.findAll());
        
        User currentUser = userService.findByEmail(principal.getName());
        if (currentUser.getRole() == Role.CATECHISTE && currentUser.getClasseAttribuee() != null) {
            model.addAttribute("classeParDefaut", currentUser.getClasseAttribuee());
        }
        
        return "admin/etudiants/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Integer id, Model model, Principal principal) {
        Etudiant etudiant = etudiantService.findById(id).orElseThrow(() -> new IllegalArgumentException("Étudiant invalide"));
        model.addAttribute("etudiant", etudiant);
        model.addAttribute("classes", classeService.findAll());
        model.addAttribute("quartiers", quartierService.findAll());
        model.addAttribute("fikambananas", fikambananaService.findAll());
        
        User currentUser = userService.findByEmail(principal.getName());
        if (currentUser.getRole() == Role.CATECHISTE && currentUser.getClasseAttribuee() != null) {
            model.addAttribute("classeRestreinte", true);
        }
        
        return "admin/etudiants/form";
    }

    // AJOUT - Endpoint pour l'ajout
    @PostMapping("/save")
    public String saveEtudiant(@ModelAttribute Etudiant etudiant,
                               @RequestParam(value = "classeId", required = false) Integer classeId,
                               @RequestParam(value = "quartierId", required = false) Integer quartierId,
                               @RequestParam(value = "fikambananaId", required = false) Integer fikambananaId,
                               @RequestParam(value = "dateNaiss", required = false) String dateNaissStr,
                               @RequestParam(value = "dateBapteme", required = false) String dateBaptemeStr,
                               RedirectAttributes redirectAttributes,
                               Principal principal) {
        
        User currentUser = userService.findByEmail(principal.getName());
        
        try {
            if (dateNaissStr != null && !dateNaissStr.isEmpty()) {
                etudiant.setDateNaiss(LocalDate.parse(dateNaissStr));
            }
        } catch (Exception e) {}
        
        try {
            if (dateBaptemeStr != null && !dateBaptemeStr.isEmpty()) {
                etudiant.setDateBapteme(LocalDate.parse(dateBaptemeStr));
            }
        } catch (Exception e) {}
        
        if (classeId != null && classeId > 0) {
            etudiant.setClasse(classeService.findById(classeId).orElse(null));
        } else if (currentUser.getRole() == Role.CATECHISTE && currentUser.getClasseAttribuee() != null) {
            etudiant.setClasse(currentUser.getClasseAttribuee());
        } else {
            etudiant.setClasse(null);
        }
        
        if (quartierId != null && quartierId > 0) {
            etudiant.setQuartier(quartierService.findById(quartierId).orElse(null));
        } else {
            etudiant.setQuartier(null);
        }
        
        if (fikambananaId != null && fikambananaId > 0) {
            etudiant.setFikambanana(fikambananaService.findById(fikambananaId).orElse(null));
        } else {
            etudiant.setFikambanana(null);
        }
        
        etudiantService.save(etudiant);
        redirectAttributes.addFlashAttribute("success", "Étudiant enregistré avec succès.");
        return "redirect:/admin/etudiants";
    }

    // AJOUT - Endpoint pour la modification (FANITSIA IZAO NO ZAVA-DEHIBE)
    @PostMapping("/update/{id}")
    public String updateEtudiant(@PathVariable Integer id,
                                 @ModelAttribute Etudiant etudiant,
                                 @RequestParam(value = "classeId", required = false) Integer classeId,
                                 @RequestParam(value = "quartierId", required = false) Integer quartierId,
                                 @RequestParam(value = "fikambananaId", required = false) Integer fikambananaId,
                                 @RequestParam(value = "dateNaiss", required = false) String dateNaissStr,
                                 @RequestParam(value = "dateBapteme", required = false) String dateBaptemeStr,
                                 RedirectAttributes redirectAttributes,
                                 Principal principal) {
        
        User currentUser = userService.findByEmail(principal.getName());
        
        // Vérifier que l'étudiant existe
        Etudiant existingEtudiant = etudiantService.findById(id).orElse(null);
        if (existingEtudiant == null) {
            redirectAttributes.addFlashAttribute("error", "Étudiant non trouvé.");
            return "redirect:/admin/etudiants";
        }
        
        // Vérifier les droits pour les catéchistes
        if (currentUser.getRole() == Role.CATECHISTE && currentUser.getClasseAttribuee() != null) {
            if (existingEtudiant.getClasse() == null || 
                !existingEtudiant.getClasse().getIdC().equals(currentUser.getClasseAttribuee().getIdC())) {
                redirectAttributes.addFlashAttribute("error", "Vous n'avez pas le droit de modifier cet étudiant.");
                return "redirect:/admin/etudiants";
            }
        }
        
        try {
            if (dateNaissStr != null && !dateNaissStr.isEmpty()) {
                etudiant.setDateNaiss(LocalDate.parse(dateNaissStr));
            } else {
                etudiant.setDateNaiss(existingEtudiant.getDateNaiss());
            }
        } catch (Exception e) {}
        
        try {
            if (dateBaptemeStr != null && !dateBaptemeStr.isEmpty()) {
                etudiant.setDateBapteme(LocalDate.parse(dateBaptemeStr));
            } else {
                etudiant.setDateBapteme(existingEtudiant.getDateBapteme());
            }
        } catch (Exception e) {}
        
        // Gestion des associations
        if (classeId != null && classeId > 0) {
            etudiant.setClasse(classeService.findById(classeId).orElse(null));
        } else if (currentUser.getRole() == Role.CATECHISTE && currentUser.getClasseAttribuee() != null) {
            etudiant.setClasse(currentUser.getClasseAttribuee());
        } else {
            etudiant.setClasse(null);
        }
        
        if (quartierId != null && quartierId > 0) {
            etudiant.setQuartier(quartierService.findById(quartierId).orElse(null));
        } else {
            etudiant.setQuartier(null);
        }
        
        if (fikambananaId != null && fikambananaId > 0) {
            etudiant.setFikambanana(fikambananaService.findById(fikambananaId).orElse(null));
        } else {
            etudiant.setFikambanana(null);
        }
        
        // Garder l'ID existant
        etudiant.setId(id);
        
        etudiantService.save(etudiant);
        redirectAttributes.addFlashAttribute("success", "Étudiant modifié avec succès.");
        return "redirect:/admin/etudiants";
    }

    @GetMapping("/delete/{id}")
    public String deleteEtudiant(@PathVariable Integer id, RedirectAttributes redirectAttributes, Principal principal) {
        User currentUser = userService.findByEmail(principal.getName());
        Etudiant etudiant = etudiantService.findById(id).orElse(null);
        
        if (currentUser.getRole() == Role.CATECHISTE && etudiant != null && etudiant.getClasse() != null) {
            if (!etudiant.getClasse().getIdC().equals(currentUser.getClasseAttribuee().getIdC())) {
                redirectAttributes.addFlashAttribute("error", "Vous n'avez pas le droit de supprimer cet étudiant.");
                return "redirect:/admin/etudiants";
            }
        }
        
        etudiantService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Étudiant supprimé avec succès.");
        return "redirect:/admin/etudiants";
    }
    
    @GetMapping("/api/classes")
@ResponseBody
public ResponseEntity<List<Map<String, Object>>> getClassesForApi() {
    List<Map<String, Object>> result = new ArrayList<>();
    for (Classe c : classeService.findAll()) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", c.getIdC());
        map.put("nom", c.getNomC());
        result.add(map);
    }
    return ResponseEntity.ok(result);
}

    // Exports
    @GetMapping("/export/pdf")
    public void exportPdf(@RequestParam(required = false) String nom,
                          @RequestParam(required = false) String prenom,
                          @RequestParam(required = false) Integer classeId,
                          @RequestParam(required = false) Integer quartierId,
                          @RequestParam(required = false) Integer fikambananaId,
                          HttpServletResponse response,
                          Principal principal) throws Exception {
        
        User currentUser = userService.findByEmail(principal.getName());
        if (currentUser.getRole() == Role.CATECHISTE && currentUser.getClasseAttribuee() != null) {
            classeId = currentUser.getClasseAttribuee().getIdC();
        }
        
        List<Etudiant> etudiants = etudiantService.search(nom, prenom, classeId, quartierId, fikambananaId, PageRequest.of(0, Integer.MAX_VALUE)).getContent();
        String title = "Liste des étudiants - Gestion Catéchèse";
        exportUtil.exportToPdf(etudiants, response, title);
    }

    @GetMapping("/export/excel")
    public void exportExcel(@RequestParam(required = false) String nom,
                            @RequestParam(required = false) String prenom,
                            @RequestParam(required = false) Integer classeId,
                            @RequestParam(required = false) Integer quartierId,
                            @RequestParam(required = false) Integer fikambananaId,
                            HttpServletResponse response,
                            Principal principal) throws Exception {
        
        User currentUser = userService.findByEmail(principal.getName());
        if (currentUser.getRole() == Role.CATECHISTE && currentUser.getClasseAttribuee() != null) {
            classeId = currentUser.getClasseAttribuee().getIdC();
        }
        
        List<Etudiant> etudiants = etudiantService.search(nom, prenom, classeId, quartierId, fikambananaId, PageRequest.of(0, Integer.MAX_VALUE)).getContent();
        String title = "Liste des étudiants - Gestion Catéchèse";
        exportUtil.exportToExcel(etudiants, response, title);
    }

    @GetMapping("/export/word")
    public void exportWord(@RequestParam(required = false) String nom,
                           @RequestParam(required = false) String prenom,
                           @RequestParam(required = false) Integer classeId,
                           @RequestParam(required = false) Integer quartierId,
                           @RequestParam(required = false) Integer fikambananaId,
                           HttpServletResponse response,
                           Principal principal) throws Exception {
        
        User currentUser = userService.findByEmail(principal.getName());
        if (currentUser.getRole() == Role.CATECHISTE && currentUser.getClasseAttribuee() != null) {
            classeId = currentUser.getClasseAttribuee().getIdC();
        }
        
        List<Etudiant> etudiants = etudiantService.search(nom, prenom, classeId, quartierId, fikambananaId, PageRequest.of(0, Integer.MAX_VALUE)).getContent();
        String title = "Liste des étudiants - Gestion Catéchèse";
        exportUtil.exportToWord(etudiants, response, title);
    }
    
    @GetMapping("/export/pdf/non-baptises")
    public void exportNonBaptisesPdf(@RequestParam(required = false) Integer classeId, 
                                      HttpServletResponse response,
                                      Principal principal) throws Exception {
        
        User currentUser = userService.findByEmail(principal.getName());
        if (currentUser.getRole() == Role.CATECHISTE && currentUser.getClasseAttribuee() != null) {
            classeId = currentUser.getClasseAttribuee().getIdC();
        }
        
        List<Etudiant> etudiants;
        String titre = "Liste des étudiants non baptisés";
        
        if (classeId != null && classeId > 0) {
            etudiants = etudiantService.findNonBaptisedByClasse(classeId);
            Classe classe = classeService.findById(classeId).orElse(null);
            if (classe != null) {
                titre += " - Classe: " + classe.getNomC();
            }
        } else {
            etudiants = etudiantService.findNonBaptised();
        }
        
        exportUtil.exportToPdf(etudiants, response, titre);
    }

    @GetMapping("/export/excel/non-baptises")
    public void exportNonBaptisesExcel(@RequestParam(required = false) Integer classeId,
                                        HttpServletResponse response,
                                        Principal principal) throws Exception {
        
        User currentUser = userService.findByEmail(principal.getName());
        if (currentUser.getRole() == Role.CATECHISTE && currentUser.getClasseAttribuee() != null) {
            classeId = currentUser.getClasseAttribuee().getIdC();
        }
        
        List<Etudiant> etudiants;
        String titre = "Liste des étudiants non baptisés";
        
        if (classeId != null && classeId > 0) {
            etudiants = etudiantService.findNonBaptisedByClasse(classeId);
            Classe classe = classeService.findById(classeId).orElse(null);
            if (classe != null) {
                titre += " - Classe: " + classe.getNomC();
            }
        } else {
            etudiants = etudiantService.findNonBaptised();
        }
        
        exportUtil.exportToExcel(etudiants, response, titre);
    }

    @GetMapping("/export/word/non-baptises")
    public void exportNonBaptisesWord(@RequestParam(required = false) Integer classeId,
                                       HttpServletResponse response,
                                       Principal principal) throws Exception {
        
        User currentUser = userService.findByEmail(principal.getName());
        if (currentUser.getRole() == Role.CATECHISTE && currentUser.getClasseAttribuee() != null) {
            classeId = currentUser.getClasseAttribuee().getIdC();
        }
        
        List<Etudiant> etudiants;
        String titre = "Liste des étudiants non baptisés";
        
        if (classeId != null && classeId > 0) {
            etudiants = etudiantService.findNonBaptisedByClasse(classeId);
            Classe classe = classeService.findById(classeId).orElse(null);
            if (classe != null) {
                titre += " - Classe: " + classe.getNomC();
            }
        } else {
            etudiants = etudiantService.findNonBaptised();
        }
        
        exportUtil.exportToWord(etudiants, response, titre);
    }
}
