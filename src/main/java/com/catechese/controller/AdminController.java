package com.catechese.controller;

import com.catechese.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private EtudiantService etudiantService;

    @Autowired
    private ClasseService classeService;

    @Autowired
    private FikambananaService fikambananaService;
    
    @Autowired
    private QuartierService quartierService;
    
    @Autowired
    private UserService userService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Statistiques de répartition
        List<Object[]> statsSexe = etudiantService.countBySexe();
        List<Object[]> statsClasses = etudiantService.countByClasse();
        List<Object[]> statsQuartiers = etudiantService.countByQuartier();
        List<Object[]> statsFikambananas = etudiantService.countByFikambanana();
        List<Object[]> statsAge = etudiantService.countByAgeGroup();

        model.addAttribute("statsSexe", statsSexe);
        model.addAttribute("statsClasses", statsClasses);
        model.addAttribute("statsQuartiers", statsQuartiers);
        model.addAttribute("statsFikambananas", statsFikambananas);
        model.addAttribute("statsAge", statsAge);
        
        // Statistiques rapides
        long totalEtudiants = etudiantService.findAll().size();
        long nonBaptisesCount = etudiantService.findNonBaptised().size();
        long totalClasses = classeService.findAll().size();
        long totalFikambananas = fikambananaService.findAll().size();
        long totalQuartiers = quartierService.findAll().size();
        long totalCatechistes = userService.findAllCatechistes().size();
        
        model.addAttribute("totalEtudiants", totalEtudiants);
        model.addAttribute("nonBaptisesCount", nonBaptisesCount);
        model.addAttribute("totalClasses", totalClasses);
        model.addAttribute("totalFikambananas", totalFikambananas);
        model.addAttribute("totalQuartiers", totalQuartiers);
        model.addAttribute("totalCatechistes", totalCatechistes);
        
        return "admin/dashboard";
    }
}