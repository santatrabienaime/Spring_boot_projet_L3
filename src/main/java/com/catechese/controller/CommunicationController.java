package com.catechese.controller;

import com.catechese.service.CommunicationService;
import com.catechese.service.EtudiantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/communication")
public class CommunicationController {
    
    @Autowired
    private CommunicationService communicationService;
    
    @Autowired
    private EtudiantService etudiantService;
    
    @GetMapping
    public String showCommunicationPage(Model model) {
        return "admin/communication/index";
    }
    
    // Ohatra: mandefa SMS fitsapana
@GetMapping("/test-sms")
@ResponseBody
public String testSms() {
    communicationService.testConnection();
    communicationService.sendSms("0386873819", "Test SMS from Catéchèse App");
    return "SMS test envoyé! Vérifiez la console.";
}
@GetMapping("/test-email")
@ResponseBody
public String testEmail() {
    try {
        communicationService.sendEmail(
            "razafindrazakasantatrabienaime@gmail.com",
            "Test de configuration email",
            "Ceci est un test de l'application Gestion Catéchèse.\n\nSi vous recevez cet email, la configuration est correcte."
        );
        return "Email de test envoyé! Vérifiez votre boîte de réception.";
    } catch (Exception e) {
        return "Erreur: " + e.getMessage();
    }
}
    
    @PostMapping("/api/send-sms")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> sendSms(@RequestBody Map<String, Object> payload) {
        String phone = (String) payload.get("phone");
        String message = (String) payload.get("message");
        @SuppressWarnings("unchecked")
        List<String> phones = (List<String>) payload.get("phones");
        
        // FANITSIANA: Maka ny classeId tsara
        Integer classeId = null;
        Object classeIdObj = payload.get("classeId");
        if (classeIdObj != null) {
            if (classeIdObj instanceof Number) {
                classeId = ((Number) classeIdObj).intValue();
            } else if (classeIdObj instanceof String) {
                try {
                    classeId = Integer.parseInt((String) classeIdObj);
                } catch (NumberFormatException e) {
                    classeId = null;
                }
            }
        }
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            if (classeId != null && classeId > 0) {
                communicationService.sendSmsToClasse(classeId, message);
                response.put("count", "classe");
                response.put("message", "SMS envoyés à la classe");
            } else if (phones != null && !phones.isEmpty()) {
                for (String p : phones) {
                    communicationService.sendSms(p, message);
                }
                response.put("count", phones.size());
                response.put("message", "SMS envoyés à " + phones.size() + " destinataires");
            } else if (phone != null && !phone.isEmpty()) {
                communicationService.sendSms(phone, message);
                response.put("count", 1);
                response.put("message", "SMS envoyé avec succès");
            } else {
                response.put("success", false);
                response.put("message", "Aucun destinataire spécifié");
                return ResponseEntity.badRequest().body(response);
            }
            response.put("success", true);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Erreur: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/api/send-email")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> sendEmail(@RequestBody Map<String, Object> payload) {
        String email = (String) payload.get("email");
        String subject = (String) payload.get("subject");
        String content = (String) payload.get("content");
        @SuppressWarnings("unchecked")
        List<String> emails = (List<String>) payload.get("emails");
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            if (emails != null && !emails.isEmpty()) {
                for (String e : emails) {
                    communicationService.sendEmail(e, subject, content);
                }
                response.put("count", emails.size());
                response.put("message", "Emails envoyés à " + emails.size() + " destinataires");
            } else if (email != null && !email.isEmpty()) {
                communicationService.sendEmail(email, subject, content);
                response.put("count", 1);
                response.put("message", "Email envoyé avec succès");
            } else {
                response.put("success", false);
                response.put("message", "Aucun destinataire spécifié");
                return ResponseEntity.badRequest().body(response);
            }
            response.put("success", true);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Erreur: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/api/send-bulk")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> sendBulk(@RequestBody Map<String, Object> payload) {
        String smsMessage = (String) payload.get("smsMessage");
        String emailSubject = (String) payload.get("emailSubject");
        String emailContent = (String) payload.get("emailContent");
        
        // FANITSIANA: Maka ny classeId tsara
        Integer classeId = null;
        Object classeIdObj = payload.get("classeId");
        if (classeIdObj != null) {
            if (classeIdObj instanceof Number) {
                classeId = ((Number) classeIdObj).intValue();
            } else if (classeIdObj instanceof String) {
                try {
                    classeId = Integer.parseInt((String) classeIdObj);
                } catch (NumberFormatException e) {
                    classeId = null;
                }
            }
        }
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            int smsCount = 0;
            int emailCount = 0;
            
            if (smsMessage != null && !smsMessage.trim().isEmpty()) {
                if (classeId != null && classeId > 0) {
                    communicationService.sendSmsToClasse(classeId, smsMessage);
                    smsCount = -1;
                } else {
                    communicationService.sendSmsToAllParents(smsMessage);
                    smsCount = -2;
                }
            }
            
            if (emailSubject != null && !emailSubject.trim().isEmpty() && 
                emailContent != null && !emailContent.trim().isEmpty()) {
                communicationService.sendEmailToCatechistes(emailSubject, emailContent);
                emailCount = -1;
            }
            
            if (smsMessage == null || smsMessage.trim().isEmpty()) {
                if (emailSubject == null || emailSubject.trim().isEmpty()) {
                    response.put("success", false);
                    response.put("message", "Au moins un message (SMS ou Email) est requis");
                    return ResponseEntity.badRequest().body(response);
                }
            }
            
            response.put("success", true);
            String msg = "";
            if (smsCount == -1) msg = "SMS envoyés à la classe";
            else if (smsCount == -2) msg = "SMS envoyés à tous les parents";
            else if (smsCount > 0) msg = "SMS envoyés à " + smsCount + " destinataires";
            
            if (emailCount == -1) msg += (msg.isEmpty() ? "" : " et ") + "Emails envoyés à tous les catéchistes";
            
            response.put("message", msg.isEmpty() ? "Diffusion envoyée avec succès" : msg);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Erreur: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
}
