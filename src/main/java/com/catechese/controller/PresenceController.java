package com.catechese.controller;

import com.catechese.model.Etudiant;
import com.catechese.model.Role;
import com.catechese.model.User;
import com.catechese.service.*;
import com.catechese.utils.PresenceExportUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/admin/presence")
public class PresenceController {

    @Autowired
    private EtudiantService etudiantService;

    @Autowired
    private ClasseService classeService;

    @Autowired
    private QuartierService quartierService;

    @Autowired
    private FikambananaService fikambananaService;

    @Autowired
    private PresenceExportUtil presenceExportUtil;
    
    @Autowired
    private UserService userService;

    @GetMapping
    public String showPresenceForm(Model model, Principal principal) {
        User currentUser = userService.findByEmail(principal.getName());
        
        model.addAttribute("classes", classeService.findAll());
        model.addAttribute("quartiers", quartierService.findAll());
        model.addAttribute("fikambananas", fikambananaService.findAll());
        
        if (currentUser.getRole() == Role.CATECHISTE && currentUser.getClasseAttribuee() != null) {
            model.addAttribute("classeRestreinte", true);
            model.addAttribute("classeParDefaut", currentUser.getClasseAttribuee().getIdC());
        }
        
        return "admin/presence/form";
    }

    private List<Etudiant> getEtudiantsByFiltre(Integer classeId, Integer quartierId, Integer fikambananaId, Principal principal) {
        User currentUser = userService.findByEmail(principal.getName());
        
        // Priorité: classe du catechiste si présent
        if (currentUser.getRole() == Role.CATECHISTE && currentUser.getClasseAttribuee() != null) {
            return etudiantService.findAllByClasse(currentUser.getClasseAttribuee().getIdC());
        }
        
        if (classeId != null && classeId > 0) {
            return etudiantService.findAllByClasse(classeId);
        } else if (quartierId != null && quartierId > 0) {
            return etudiantService.findAllByQuartier(quartierId);
        } else if (fikambananaId != null && fikambananaId > 0) {
            return etudiantService.findAllByFikambanana(fikambananaId);
        } else {
            return etudiantService.findAll();
        }
    }

    @GetMapping("/pdf")
    public void exportPdf(@RequestParam(required = false) Integer classeId,
                          @RequestParam(required = false) Integer quartierId,
                          @RequestParam(required = false) Integer fikambananaId,
                          @RequestParam(defaultValue = "1") int mois,
                          @RequestParam(defaultValue = "2026") int annee,
                          HttpServletResponse response,
                          Principal principal) throws Exception {
        
        List<Etudiant> etudiants = getEtudiantsByFiltre(classeId, quartierId, fikambananaId, principal);
        
        List<Etudiant> sortedList = etudiants.stream()
                .sorted(Comparator.comparing(Etudiant::getNom, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Etudiant::getPrenom, String.CASE_INSENSITIVE_ORDER))
                .toList();
        
        String titre = construireTitre(classeId, quartierId, fikambananaId, mois, annee, principal);
        
        String nomClasse = "";
        String nomQuartier = "";
        String nomFikambanana = "";
        
        User currentUser = userService.findByEmail(principal.getName());
        if (currentUser.getRole() == Role.CATECHISTE && currentUser.getClasseAttribuee() != null) {
            nomClasse = currentUser.getClasseAttribuee().getNomC();
        } else {
            if (classeId != null && classeId > 0) {
                nomClasse = classeService.findById(classeId).map(c -> c.getNomC()).orElse("");
            }
            if (quartierId != null && quartierId > 0) {
                nomQuartier = quartierService.findById(quartierId).map(q -> q.getNomQuar()).orElse("");
            }
            if (fikambananaId != null && fikambananaId > 0) {
                nomFikambanana = fikambananaService.findById(fikambananaId).map(f -> f.getNomFik()).orElse("");
            }
        }
        
        presenceExportUtil.exportPresenceToPdf(sortedList, response, titre, mois, annee, 
                classeId, quartierId, fikambananaId, nomClasse, nomQuartier, nomFikambanana);
    }

    @GetMapping("/excel")
    public void exportExcel(@RequestParam(required = false) Integer classeId,
                            @RequestParam(required = false) Integer quartierId,
                            @RequestParam(required = false) Integer fikambananaId,
                            @RequestParam(defaultValue = "1") int mois,
                            @RequestParam(defaultValue = "2026") int annee,
                            HttpServletResponse response,
                            Principal principal) throws Exception {
        
        List<Etudiant> etudiants = getEtudiantsByFiltre(classeId, quartierId, fikambananaId, principal);
        
        List<Etudiant> sortedList = etudiants.stream()
                .sorted(Comparator.comparing(Etudiant::getNom, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Etudiant::getPrenom, String.CASE_INSENSITIVE_ORDER))
                .toList();
        
        String titre = construireTitre(classeId, quartierId, fikambananaId, mois, annee, principal);
        
        String nomClasse = "";
        String nomQuartier = "";
        String nomFikambanana = "";
        
        User currentUser = userService.findByEmail(principal.getName());
        if (currentUser.getRole() == Role.CATECHISTE && currentUser.getClasseAttribuee() != null) {
            nomClasse = currentUser.getClasseAttribuee().getNomC();
        } else {
            if (classeId != null && classeId > 0) {
                nomClasse = classeService.findById(classeId).map(c -> c.getNomC()).orElse("");
            }
            if (quartierId != null && quartierId > 0) {
                nomQuartier = quartierService.findById(quartierId).map(q -> q.getNomQuar()).orElse("");
            }
            if (fikambananaId != null && fikambananaId > 0) {
                nomFikambanana = fikambananaService.findById(fikambananaId).map(f -> f.getNomFik()).orElse("");
            }
        }
        
        presenceExportUtil.exportPresenceToExcel(sortedList, response, titre, mois, annee,
                classeId, quartierId, fikambananaId, nomClasse, nomQuartier, nomFikambanana);
    }

    @GetMapping("/word")
    public void exportWord(@RequestParam(required = false) Integer classeId,
                           @RequestParam(required = false) Integer quartierId,
                           @RequestParam(required = false) Integer fikambananaId,
                           @RequestParam(defaultValue = "1") int mois,
                           @RequestParam(defaultValue = "2026") int annee,
                           HttpServletResponse response,
                           Principal principal) throws Exception {
        
        List<Etudiant> etudiants = getEtudiantsByFiltre(classeId, quartierId, fikambananaId, principal);
        
        List<Etudiant> sortedList = etudiants.stream()
                .sorted(Comparator.comparing(Etudiant::getNom, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Etudiant::getPrenom, String.CASE_INSENSITIVE_ORDER))
                .toList();
        
        String titre = construireTitre(classeId, quartierId, fikambananaId, mois, annee, principal);
        
        String nomClasse = "";
        String nomQuartier = "";
        String nomFikambanana = "";
        
        User currentUser = userService.findByEmail(principal.getName());
        if (currentUser.getRole() == Role.CATECHISTE && currentUser.getClasseAttribuee() != null) {
            nomClasse = currentUser.getClasseAttribuee().getNomC();
        } else {
            if (classeId != null && classeId > 0) {
                nomClasse = classeService.findById(classeId).map(c -> c.getNomC()).orElse("");
            }
            if (quartierId != null && quartierId > 0) {
                nomQuartier = quartierService.findById(quartierId).map(q -> q.getNomQuar()).orElse("");
            }
            if (fikambananaId != null && fikambananaId > 0) {
                nomFikambanana = fikambananaService.findById(fikambananaId).map(f -> f.getNomFik()).orElse("");
            }
        }
        
        presenceExportUtil.exportPresenceToWord(sortedList, response, titre, mois, annee,
                classeId, quartierId, fikambananaId, nomClasse, nomQuartier, nomFikambanana);
    }

    private String construireTitre(Integer classeId, Integer quartierId, Integer fikambananaId, int mois, int annee, Principal principal) {
        String moisNom = getMoisNom(mois);
        String filtre = "";
        
        User currentUser = userService.findByEmail(principal.getName());
        if (currentUser.getRole() == Role.CATECHISTE && currentUser.getClasseAttribuee() != null) {
            filtre = " - Classe: " + currentUser.getClasseAttribuee().getNomC();
        } else {
            if (classeId != null && classeId > 0) {
                String nomClasse = classeService.findById(classeId).map(c -> c.getNomC()).orElse("");
                filtre = " - Classe: " + nomClasse;
            } else if (quartierId != null && quartierId > 0) {
                String nomQuartier = quartierService.findById(quartierId).map(q -> q.getNomQuar()).orElse("");
                filtre = " - Quartier: " + nomQuartier;
            } else if (fikambananaId != null && fikambananaId > 0) {
                String nomFik = fikambananaService.findById(fikambananaId).map(f -> f.getNomFik()).orElse("");
                filtre = " - Fikambanana: " + nomFik;
            }
        }
        
        return "Fiche de présence" + filtre + " - " + moisNom + " " + annee;
    }

    private String getMoisNom(int mois) {
        String[] moisNoms = {"Janvier", "Février", "Mars", "Avril", "Mai", "Juin", 
                             "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"};
        return moisNoms[mois - 1];
    }
}