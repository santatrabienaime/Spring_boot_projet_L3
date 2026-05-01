package com.catechese.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/aide")
public class AideController {

    @GetMapping
    public String showAide(Model model) {
        return "admin/aide";
    }
    
    @GetMapping("/faq")
    public String showFaq(Model model) {
        return "admin/aide_faq";
    }
    
    @GetMapping("/manuel")
    public String showManuel(Model model) {
        return "admin/aide_manuel";
    }
}