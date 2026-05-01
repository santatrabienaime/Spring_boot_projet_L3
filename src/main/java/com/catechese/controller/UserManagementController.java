package com.catechese.controller;

import com.catechese.dto.UserRegistrationDto;
import com.catechese.model.Role;
import com.catechese.model.User;
import com.catechese.service.ClasseService;
import com.catechese.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/utilisateurs")
public class UserManagementController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private ClasseService classeService;

    @GetMapping
    public String listUtilisateurs(Model model) {
        List<User> admins = userService.findAllAdmins();
        List<User> catechistes = userService.findAllCatechistes();
        
        model.addAttribute("admins", admins);
        model.addAttribute("catechistes", catechistes);
        return "admin/utilisateurs/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        System.out.println("=== showAddForm called ==="); // Debug
        UserRegistrationDto userDto = new UserRegistrationDto();
        userDto.setRole(Role.CATECHISTE);
        model.addAttribute("user", userDto);
        model.addAttribute("classes", classeService.findAll());
        model.addAttribute("roles", Role.values());
        System.out.println("Classes size: " + classeService.findAll().size()); // Debug
        return "admin/utilisateurs/form";
    }

    @PostMapping("/save")
    public String saveUtilisateur(@ModelAttribute("user") UserRegistrationDto userDto,
                                  RedirectAttributes redirectAttributes) {
        System.out.println("=== saveUtilisateur called ==="); // Debug
        System.out.println("FullName: " + userDto.getFullName()); // Debug
        System.out.println("Email: " + userDto.getEmail()); // Debug
        System.out.println("Role: " + userDto.getRole()); // Debug
        try {
            userService.registerNewUser(userDto);
            redirectAttributes.addFlashAttribute("success", "Utilisateur créé avec succès.");
        } catch (Exception e) {
            e.printStackTrace(); // Affiche l'erreur dans la console
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/utilisateurs";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        User user = userService.findById(id);
        if (user == null) {
            return "redirect:/admin/utilisateurs";
        }
        
        UserRegistrationDto userDto = new UserRegistrationDto();
        userDto.setId(user.getId());
        userDto.setFullName(user.getFullName());
        userDto.setEmail(user.getEmail());
        userDto.setTelephone(user.getTelephone());
        userDto.setSpecialite(user.getSpecialite());
        userDto.setRole(user.getRole());
        if (user.getClasseAttribuee() != null) {
            userDto.setClasseId(user.getClasseAttribuee().getIdC());
        }
        
        model.addAttribute("user", userDto);
        model.addAttribute("userId", id);
        model.addAttribute("classes", classeService.findAll());
        model.addAttribute("roles", Role.values());
        return "admin/utilisateurs/form";
    }

    @PostMapping("/update/{id}")
    public String updateUtilisateur(@PathVariable Long id,
                                    @ModelAttribute("user") UserRegistrationDto userDto,
                                    RedirectAttributes redirectAttributes) {
        try {
            User existingUser = userService.findById(id);
            if (existingUser == null) {
                redirectAttributes.addFlashAttribute("error", "Utilisateur non trouvé.");
                return "redirect:/admin/utilisateurs";
            }
            
            existingUser.setFullName(userDto.getFullName());
            existingUser.setEmail(userDto.getEmail());
            existingUser.setTelephone(userDto.getTelephone());
            existingUser.setSpecialite(userDto.getSpecialite());
            existingUser.setRole(userDto.getRole());
            
            if (userDto.getClasseId() != null && userDto.getClasseId() > 0) {
                existingUser.setClasseAttribuee(classeService.findById(userDto.getClasseId()).orElse(null));
            } else {
                existingUser.setClasseAttribuee(null);
            }
            
            if (userDto.getPassword() != null && !userDto.getPassword().isEmpty()) {
                existingUser.setPassword(userService.encodePassword(userDto.getPassword()));
            }
            
            userService.save(existingUser);
            redirectAttributes.addFlashAttribute("success", "Utilisateur modifié avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/utilisateurs";
    }

    @GetMapping("/delete/{id}")
    public String deleteUtilisateur(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findById(id);
            if (user != null && user.getRole() == Role.ADMIN) {
                List<User> admins = userService.findAllAdmins();
                if (admins.size() <= 1) {
                    redirectAttributes.addFlashAttribute("error", "Impossible de supprimer le dernier administrateur.");
                    return "redirect:/admin/utilisateurs";
                }
            }
            userService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Utilisateur supprimé.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Impossible de supprimer cet utilisateur.");
        }
        return "redirect:/admin/utilisateurs";
    }
    
    @GetMapping("/toggle/{id}")
    public String toggleEnable(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        User user = userService.findById(id);
        if (user != null) {
            if (user.getRole() == Role.ADMIN) {
                List<User> admins = userService.findAllAdmins();
                long enabledAdmins = admins.stream().filter(User::isEnabled).count();
                if (user.isEnabled() && enabledAdmins <= 1) {
                    redirectAttributes.addFlashAttribute("error", "Impossible de désactiver le dernier administrateur actif.");
                    return "redirect:/admin/utilisateurs";
                }
            }
            user.setEnabled(!user.isEnabled());
            userService.save(user);
            redirectAttributes.addFlashAttribute("success", "Statut modifié.");
        }
        return "redirect:/admin/utilisateurs";
    }
    
    @GetMapping("/change-role/{id}")
    public String changeRole(@PathVariable Long id, 
                             @RequestParam Role newRole,
                             RedirectAttributes redirectAttributes) {
        User user = userService.findById(id);
        if (user != null) {
            if (user.getRole() == Role.ADMIN && newRole != Role.ADMIN) {
                List<User> admins = userService.findAllAdmins();
                if (admins.size() <= 1) {
                    redirectAttributes.addFlashAttribute("error", "Impossible de changer le rôle du dernier administrateur.");
                    return "redirect:/admin/utilisateurs";
                }
            }
            user.setRole(newRole);
            if (newRole == Role.CATECHISTE && user.getClasseAttribuee() == null) {
                redirectAttributes.addFlashAttribute("warning", "Le catéchiste n'a pas de classe attribuée. Veuillez en assigner une.");
            }
            userService.save(user);
            redirectAttributes.addFlashAttribute("success", "Rôle modifié avec succès.");
        }
        return "redirect:/admin/utilisateurs";
    }
}
