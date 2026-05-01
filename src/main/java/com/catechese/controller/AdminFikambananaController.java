package com.catechese.controller;

import com.catechese.model.Fikambanana;
import com.catechese.service.FikambananaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/fikambananas")
public class AdminFikambananaController {

    @Autowired
    private FikambananaService fikambananaService;

    @GetMapping
    public String list(Model model) {
        List<Fikambanana> fikambananas = fikambananaService.findAll();
        model.addAttribute("fikambananas", fikambananas);
        return "admin/fikambananas/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("fikambanana", new Fikambanana());
        return "admin/fikambananas/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Integer id, Model model) {
        Fikambanana fikambanana = fikambananaService.findById(id).orElseThrow(() -> new IllegalArgumentException("Fikambanana invalide"));
        model.addAttribute("fikambanana", fikambanana);
        return "admin/fikambananas/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Fikambanana fikambanana, RedirectAttributes redirectAttributes) {
        fikambananaService.save(fikambanana);
        redirectAttributes.addFlashAttribute("success", "Fikambanana enregistré avec succès.");
        return "redirect:/admin/fikambananas";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        fikambananaService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Fikambanana supprimé avec succès.");
        return "redirect:/admin/fikambananas";
    }
}