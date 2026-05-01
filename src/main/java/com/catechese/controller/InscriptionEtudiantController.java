package com.catechese.controller;

import com.catechese.dto.InscriptionRequest;
import com.catechese.model.*;
import com.catechese.service.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/inscription-etudiant")
public class InscriptionEtudiantController {
    
    @Autowired
    private EtudiantService etudiantService;
    
    @Autowired
    private ClasseService classeService;
    
    @Autowired
    private QuartierService quartierService;
    
    @Autowired
    private FikambananaService fikambananaService;
    
    @Autowired
    private CommunicationService communicationService;
    
    @GetMapping
    public String showInscriptionForm(Model model) {
        model.addAttribute("inscription", new InscriptionRequest());
        model.addAttribute("classes", classeService.findAll());
        model.addAttribute("quartiers", quartierService.findAll());
        model.addAttribute("fikambananas", fikambananaService.findAll());
        return "inscription-etudiant/form";
    }
    
    @PostMapping("/submit")
    public String submitInscription(@Valid @ModelAttribute("inscription") InscriptionRequest request,
                                     BindingResult result,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            model.addAttribute("classes", classeService.findAll());
            model.addAttribute("quartiers", quartierService.findAll());
            model.addAttribute("fikambananas", fikambananaService.findAll());
            return "inscription-etudiant/form";
        }
        
        try {
            Etudiant etudiant = new Etudiant();
            etudiant.setNom(request.getNom().toUpperCase());
            etudiant.setPrenom(capitalize(request.getPrenom()));
            etudiant.setSexe("Homme".equalsIgnoreCase(request.getSexe()) ? Etudiant.Sexe.Homme : Etudiant.Sexe.Femme);
            etudiant.setDateNaiss(request.getDateNaiss());
            etudiant.setLieuNaiss(capitalize(request.getLieuNaiss()));
            etudiant.setAdresse(request.getAdresse());
            etudiant.setNumActeNaiss(request.getNumActeNaiss());
            etudiant.setTelephoneParent(request.getTelephoneParent());
            etudiant.setDateBapteme(request.getDateBapteme());
            etudiant.setNomPB(capitalize(request.getNomPB()));
            etudiant.setNomPere(capitalize(request.getNomPere()));
            etudiant.setNomMere(capitalize(request.getNomMere()));
            etudiant.setNomCorrespondant(capitalize(request.getNomCorrespondant()));
            etudiant.setDateInscription(LocalDateTime.now());
            
            // Associations
            classeService.findById(request.getClasseId()).ifPresent(etudiant::setClasse);
            if (request.getQuartierId() != null && request.getQuartierId() > 0) {
                quartierService.findById(request.getQuartierId()).ifPresent(etudiant::setQuartier);
            }
            if (request.getFikambananaId() != null && request.getFikambananaId() > 0) {
                fikambananaService.findById(request.getFikambananaId()).ifPresent(etudiant::setFikambanana);
            }
            
            etudiantService.save(etudiant);
            
            // Envoi de confirmation
            if (request.getEmailParent() != null && !request.getEmailParent().isEmpty()) {
                String subject = "Confirmation d'inscription - Catéchèse";
                String content = String.format("""
                    Bonjour,
                    
                    Votre enfant %s %s a bien été inscrit(e) à la catéchèse.
                    
                    Classe: %s
                    Date d'inscription: %s
                    
                    Cordialement,
                    L'équipe de catéchèse
                    """,
                    etudiant.getNom(), etudiant.getPrenom(),
                    etudiant.getClasse() != null ? etudiant.getClasse().getNomC() : "À déterminer",
                    LocalDateTime.now().toLocalDate()
                );
                communicationService.sendEmail(request.getEmailParent(), subject, content);
            }
            
            // SMS de confirmation
            String smsMessage = String.format("✅ Inscription confirmee: %s %s - Classe: %s",
                etudiant.getPrenom(), etudiant.getNom(),
                etudiant.getClasse() != null ? etudiant.getClasse().getNomC() : "A determiner"
            );
            communicationService.sendSms(request.getTelephoneParent(), smsMessage);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Inscription de " + etudiant.getPrenom() + " " + etudiant.getNom() + " reussie !");
            
            return "redirect:/inscription-etudiant/success";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de l'inscription: " + e.getMessage());
            return "redirect:/inscription-etudiant";
        }
    }
    
    @GetMapping("/success")
    public String showSuccess() {
        return "inscription-etudiant/success";
    }
    
    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        String[] words = str.toLowerCase().split(" ");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (word.length() > 0) {
                result.append(word.substring(0, 1).toUpperCase())
                      .append(word.substring(1))
                      .append(" ");
            }
        }
        return result.toString().trim();
    }
}
