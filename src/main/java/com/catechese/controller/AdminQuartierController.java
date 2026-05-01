package com.catechese.controller;

import com.catechese.model.Quartier;
import com.catechese.service.QuartierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/quartiers")
public class AdminQuartierController {

    @Autowired
    private QuartierService quartierService;

    @GetMapping
    public String listQuartiers(Model model) {
        List<Quartier> quartiers = quartierService.findAll();
        model.addAttribute("quartiers", quartiers);
        return "admin/quartiers/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("quartier", new Quartier());
        return "admin/quartiers/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Integer id, Model model) {
        Quartier quartier = quartierService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Quartier invalide"));
        model.addAttribute("quartier", quartier);
        return "admin/quartiers/form";
    }

    @PostMapping("/save")
    public String saveQuartier(@ModelAttribute Quartier quartier, RedirectAttributes redirectAttributes) {
        quartierService.save(quartier);
        redirectAttributes.addFlashAttribute("success", "Quartier enregistré avec succès.");
        return "redirect:/admin/quartiers";
    }

    @GetMapping("/delete/{id}")
    public String deleteQuartier(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        quartierService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Quartier supprimé avec succès.");
        return "redirect:/admin/quartiers";
    }
}