// AdminClasseController.java
package com.catechese.controller;

import com.catechese.model.Classe;
import com.catechese.service.ClasseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/classes")
public class AdminClasseController {

    @Autowired
    private ClasseService classeService;

    @GetMapping
    public String listClasses(Model model) {
        List<Classe> classes = classeService.findAll();
        model.addAttribute("classes", classes);
        return "admin/classes/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("classe", new Classe());
        return "admin/classes/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Integer id, Model model) {
        Classe classe = classeService.findById(id).orElseThrow(() -> new IllegalArgumentException("Classe invalide"));
        model.addAttribute("classe", classe);
        return "admin/classes/form";
    }

    @PostMapping("/save")
    public String saveClasse(@ModelAttribute Classe classe, RedirectAttributes redirectAttributes) {
        classeService.save(classe);
        redirectAttributes.addFlashAttribute("success", "Classe enregistrée avec succès.");
        return "redirect:/admin/classes";
    }

    @GetMapping("/delete/{id}")
    public String deleteClasse(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        classeService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Classe supprimée avec succès.");
        return "redirect:/admin/classes";
    }
}