package com.catechese.controller;

import com.catechese.dto.UserRegistrationDto;
import com.catechese.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/inscription")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new UserRegistrationDto());
        return "inscription";
    }

    @PostMapping("/inscription")
    public String registerUser(@Valid @ModelAttribute("user") UserRegistrationDto userDto,
                               BindingResult result,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "inscription";
        }
        try {
            userService.registerNewUser(userDto);
            redirectAttributes.addFlashAttribute("successMessage", "Votre compte a été créé. Vous pouvez maintenant vous connecter.");
            return "redirect:/login";
        } catch (RuntimeException e) {
            result.rejectValue("email", "error.user", e.getMessage());
            return "inscription";
        }
    }

    @GetMapping("/confirm")
    public String confirmRegistration(@RequestParam("token") String token,
                                      RedirectAttributes redirectAttributes) {
        boolean verified = userService.verifyUser(token);
        if (verified) {
            redirectAttributes.addFlashAttribute("successMessage", "Votre compte a été activé. Vous pouvez maintenant vous connecter.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Lien de validation invalide ou expiré.");
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}