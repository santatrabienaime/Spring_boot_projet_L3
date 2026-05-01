package com.catechese.service;

import com.catechese.model.Etudiant;
import com.catechese.model.Notification;
import com.catechese.model.Role;
import com.catechese.model.User;
import com.catechese.repository.EtudiantRepository;
import com.catechese.repository.UserRepository;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class CommunicationService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private EtudiantRepository etudiantRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    @Value("${spring.mail.username:}")
    private String fromEmail;
    
    @Value("${admin.email:admin@catechese.com}")
    private String adminEmail;
    
    @Value("${sms.simulation:true}")
    private boolean smsSimulation;
    
    @Value("${email.simulation:true}")
    private boolean emailSimulation;
    
    // Twilio configuration
    @Value("${twilio.account.sid:}")
    private String twilioAccountSid;
    
    @Value("${twilio.auth.token:}")
    private String twilioAuthToken;
    
    @Value("${twilio.phone.number:}")
    private String twilioPhoneNumber;
    
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    
    @PostConstruct
    public void init() {
        System.out.println("\n📧📱 SERVICE DE COMMUNICATION INITIALISÉ");
        System.out.println("=========================================");
        System.out.println("📧 Email: " + (fromEmail != null && !fromEmail.isEmpty() ? fromEmail : "Non configuré"));
        System.out.println("📧 Email mode: " + (emailSimulation ? "SIMULATION" : "RÉEL"));
        
        if (!smsSimulation && twilioAccountSid != null && !twilioAccountSid.isEmpty()) {
            try {
                Twilio.init(twilioAccountSid, twilioAuthToken);
                System.out.println("📱 Twilio: INITIALISÉ AVEC SUCCÈS");
                System.out.println("📱 Numéro Twilio: " + twilioPhoneNumber);
            } catch (Exception e) {
                System.err.println("❌ Twilio initialization failed: " + e.getMessage());
                smsSimulation = true;
                System.out.println("📱 SMS mode: SIMULATION (fallback)");
            }
        } else {
            System.out.println("📱 SMS mode: " + (smsSimulation ? "SIMULATION" : "RÉEL (mais non configuré)"));
        }
        System.out.println("=========================================\n");
    }
    
    /**
     * Format ny numero ho +261XXXXXXXXX ho an'i Madagascar
     * Ny numéro Twilio dia +261332559767
     */
    private String formatPhoneNumber(String phone) {
        if (phone == null) return "";
        String cleaned = phone.replaceAll("[^0-9]", "");
        if (cleaned.isEmpty()) return "";
        
        // Madagascar format
        if (cleaned.length() == 9 && cleaned.startsWith("0")) {
            return "+261" + cleaned.substring(1);
        } else if (cleaned.length() == 10 && cleaned.startsWith("0")) {
            return "+261" + cleaned.substring(2);
        } else if (cleaned.length() == 12 && cleaned.startsWith("261")) {
            return "+" + cleaned;
        } else if (cleaned.length() == 13 && cleaned.startsWith("261")) {
            return "+" + cleaned;
        } else if (cleaned.length() == 9) {
            return "+261" + cleaned;
        }
        return "+" + cleaned;
    }
    
    /**
     * Mamantatra ny operator an'ny numero (Madagascar)
     */
    private String detectOperator(String phoneNumber) {
        String cleaned = phoneNumber.replaceAll("[^0-9]", "");
        if (cleaned.length() >= 9) {
            if (cleaned.startsWith("0") && cleaned.length() > 9) {
                cleaned = cleaned.substring(1);
            }
            if (cleaned.startsWith("32") || cleaned.startsWith("33") || cleaned.startsWith("34")) {
                return "ORANGE";
            } else if (cleaned.startsWith("38") || cleaned.startsWith("39")) {
                return "TELMA";
            } else if (cleaned.startsWith("37")) {
                return "AIRTEL";
            } else if (cleaned.startsWith("31")) {
                return "BLUELINE";
            }
        }
        return "UNKNOWN";
    }
    
    /**
     * Mandefa SMS (RÉEL amin'ny Twilio na SIMULATION)
     * Numéro Twilio: +261332559767
     */
    public void sendSms(String phoneNumber, String message) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            System.err.println("❌ Numéro de téléphone invalide");
            return;
        }
        
        String formattedPhone = formatPhoneNumber(phoneNumber);
        String operator = detectOperator(phoneNumber);
        
        // SIMULATION MODE
        if (smsSimulation) {
            System.out.println("╔══════════════════════════════════════════════════════════════╗");
            System.out.println("║                    📱 SMS SIMULATION                         ║");
            System.out.println("╠══════════════════════════════════════════════════════════════╣");
            System.out.println("║ 📞 Numéro: " + String.format("%-40s", phoneNumber) + "║");
            System.out.println("║ 📡 Opérateur: " + String.format("%-39s", operator) + "║");
            System.out.println("║ 💬 Message: " + String.format("%-40s", 
                message.length() > 40 ? message.substring(0, 37) + "..." : message) + "║");
            System.out.println("╚══════════════════════════════════════════════════════════════╝");
            return;
        }
        
        // MODE RÉEL - Twilio
        try {
            if (twilioAccountSid == null || twilioAccountSid.isEmpty()) {
                throw new Exception("Twilio non configuré - Account SID manque");
            }
            if (twilioAuthToken == null || twilioAuthToken.isEmpty()) {
                throw new Exception("Twilio non configuré - Auth Token manque");
            }
            if (twilioPhoneNumber == null || twilioPhoneNumber.isEmpty()) {
                throw new Exception("Twilio non configuré - Numéro téléphone manque");
            }
            
            // Ataovy azo antoka fa ny numéro Twilio dia ao amin'ny format mety
            String fromNumber = twilioPhoneNumber;
            if (!fromNumber.startsWith("+")) {
                fromNumber = "+" + fromNumber;
            }
            
            // Ataovy azo antoka fa ny numéro alefa dia ao amin'ny format mety
            String toNumber = formattedPhone;
            if (!toNumber.startsWith("+")) {
                toNumber = "+" + toNumber;
            }
            
            System.out.println("📱 Envoi SMS via Twilio...");
            System.out.println("   From: " + fromNumber);
            System.out.println("   To: " + toNumber);
            
            Message.creator(
                new PhoneNumber(toNumber),
                new PhoneNumber(fromNumber),
                message
            ).create();
            
            System.out.println("╔══════════════════════════════════════════════════════════════╗");
            System.out.println("║                    ✅ SMS ENVOYÉ (TWILIO)                    ║");
            System.out.println("╠══════════════════════════════════════════════════════════════╣");
            System.out.println("║ 📞 De: " + String.format("%-41s", fromNumber) + "║");
            System.out.println("║ 📞 À: " + String.format("%-42s", toNumber) + "║");
            System.out.println("║ 📡 Opérateur: " + String.format("%-39s", operator) + "║");
            System.out.println("║ 💬 Message: " + String.format("%-40s", 
                message.length() > 40 ? message.substring(0, 37) + "..." : message) + "║");
            System.out.println("╚══════════════════════════════════════════════════════════════╝");
            
        } catch (Exception e) {
            System.err.println("❌ Erreur envoi SMS via Twilio: " + e.getMessage());
            e.printStackTrace();
            // Fallback simulation
            System.out.println("[SMS SIMULATION - FALLBACK] À " + phoneNumber + ": " + message);
        }
    }
    
    /**
     * Mandefa email (RÉEL na SIMULATION)
     */
    public void sendEmail(String to, String subject, String content) {
        if (emailSimulation) {
            // SIMULATION MODE
            System.out.println("╔══════════════════════════════════════════════════════════════╗");
            System.out.println("║                    📧 EMAIL SIMULATION                       ║");
            System.out.println("╠══════════════════════════════════════════════════════════════╣");
            System.out.println("║ 📧 À: " + String.format("%-43s", to) + "║");
            System.out.println("║ 📝 Sujet: " + String.format("%-41s", 
                subject.length() > 41 ? subject.substring(0, 38) + "..." : subject) + "║");
            System.out.println("║ 💬 Message: " + String.format("%-40s", 
                content.length() > 40 ? content.substring(0, 37) + "..." : content) + "║");
            System.out.println("╚══════════════════════════════════════════════════════════════╝");
            return;
        }
        
        // MODE RÉEL - Gmail
        try {
            if (fromEmail == null || fromEmail.isEmpty()) {
                throw new Exception("Email non configuré");
            }
            
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);
            message.setFrom(fromEmail);
            mailSender.send(message);
            
            System.out.println("╔══════════════════════════════════════════════════════════════╗");
            System.out.println("║                    ✅ EMAIL ENVOYÉ (GMAIL)                   ║");
            System.out.println("╠══════════════════════════════════════════════════════════════╣");
            System.out.println("║ 📧 À: " + String.format("%-43s", to) + "║");
            System.out.println("║ 📝 Sujet: " + String.format("%-41s", 
                subject.length() > 41 ? subject.substring(0, 38) + "..." : subject) + "║");
            System.out.println("╚══════════════════════════════════════════════════════════════╝");
            
        } catch (Exception e) {
            System.err.println("❌ Erreur envoi email: " + e.getMessage());
            System.out.println("[EMAIL SIMULATION - FALLBACK] À " + to + ": " + subject);
        }
    }
    
    /**
     * Mandefa SMS amin'ny ray aman-dreny rehetra
     */
    public void sendSmsToAllParents(String message) {
        List<Etudiant> etudiants = etudiantRepository.findAll();
        int count = 0;
        
        System.out.println("\n👨‍👩‍👧‍👦 Envoi SMS à tous les parents (" + etudiants.size() + " étudiants)...\n");
        
        for (Etudiant e : etudiants) {
            if (e.getTelephoneParent() != null && !e.getTelephoneParent().isEmpty()) {
                sendSms(e.getTelephoneParent(), message);
                count++;
                try { Thread.sleep(1000); } catch (Exception ignored) {}
            }
        }
        
        System.out.println("\n✅ SMS envoyés à " + count + " parents\n");
    }
    
    /**
     * Mandefa SMS amin'ny kilasy iray
     */
    public void sendSmsToClasse(Integer classeId, String message) {
        List<Etudiant> etudiants = etudiantRepository.findAllByClasseId(classeId);
        int count = 0;
        
        if (etudiants.isEmpty()) {
            System.out.println("⚠️ Aucun étudiant dans cette classe");
            return;
        }
        
        System.out.println("\n📚 Envoi SMS à la classe (ID: " + classeId + ", " + etudiants.size() + " étudiants)...\n");
        
        for (Etudiant e : etudiants) {
            if (e.getTelephoneParent() != null && !e.getTelephoneParent().isEmpty()) {
                sendSms(e.getTelephoneParent(), message);
                count++;
                try { Thread.sleep(1000); } catch (Exception ignored) {}
            }
        }
        
        System.out.println("\n✅ SMS envoyés à " + count + " parents de la classe\n");
    }
    
    /**
     * Mandefa SMS amin'ny catéchistes
     */
    public void sendSmsToCatechistes(String message) {
        List<User> catechistes = userRepository.findByRole(Role.CATECHISTE);
        int count = 0;
        
        System.out.println("\n👨‍🏫 Envoi SMS aux catéchistes (" + catechistes.size() + " catéchistes)...\n");
        
        for (User c : catechistes) {
            if (c.getTelephone() != null && !c.getTelephone().isEmpty()) {
                sendSms(c.getTelephone(), message);
                count++;
                try { Thread.sleep(1000); } catch (Exception ignored) {}
            }
        }
        
        System.out.println("\n✅ SMS envoyés à " + count + " catéchistes\n");
    }
    
    /**
     * Mandefa email amin'ny catéchistes
     */
    public void sendEmailToCatechistes(String subject, String content) {
        List<User> catechistes = userRepository.findByRole(Role.CATECHISTE);
        
        System.out.println("\n📧 Envoi email aux catéchistes (" + catechistes.size() + " catéchistes)...\n");
        
        for (User c : catechistes) {
            sendEmail(c.getEmail(), subject, content);
            try { Thread.sleep(500); } catch (Exception ignored) {}
        }
        
        System.out.println("\n✅ Emails envoyés à " + catechistes.size() + " catéchistes\n");
    }
    
    /**
     * Notification d'absence
     */
    public void notifyAbsence(Etudiant etudiant, LocalDate date, String username) {
        String subject = "⚠️ Absence non justifiée";
        String content = "L'étudiant " + etudiant.getNom() + " " + etudiant.getPrenom() + 
                         " est absent sans motif le " + date.format(DATE_FORMAT) + ".";
        
        notificationService.sendToUser(subject, content, Notification.NotificationType.WARNING, null);
        
        if (etudiant.getTelephoneParent() != null && !etudiant.getTelephoneParent().isEmpty()) {
            String smsMessage = "📚 Catéchèse: Absence de " + etudiant.getPrenom() + 
                               " le " + date.format(DATE_FORMAT);
            sendSms(etudiant.getTelephoneParent(), smsMessage);
        }
    }
    
    /**
     * Rappel de cours
     */
    public void sendClassReminder(Integer classeId, String title, String date, String time, String location) {
        String message = "📖 RAPPEL DE COURS 📖\n" +
                        "🏫 " + title + "\n" +
                        "📅 " + date + "\n" +
                        "⏰ " + time + "\n" +
                        "📍 " + location;
        sendSmsToClasse(classeId, message);
    }
    
    /**
     * Fitsapana ny fifandraisana Twilio
     */
    public void testConnection() {
        System.out.println("\n🔍 TEST DE CONNEXION DES SERVICES\n");
        System.out.println("┌─────────────────────────────────────────────────────────────────┐");
        System.out.println("│ 📧 EMAIL                                                        │");
        System.out.println("├─────────────────────────────────────────────────────────────────┤");
        System.out.println("│ Compte: " + String.format("%-54s", 
            (fromEmail != null && !fromEmail.isEmpty() ? fromEmail : "Non configuré")) + "│");
        System.out.println("│ Mode: " + String.format("%-57s", 
            (emailSimulation ? "SIMULATION" : "RÉEL (Gmail)")) + "│");
        System.out.println("├─────────────────────────────────────────────────────────────────┤");
        System.out.println("│ 📱 SMS (Twilio)                                                 │");
        System.out.println("├─────────────────────────────────────────────────────────────────┤");
        System.out.println("│ Mode: " + String.format("%-57s", 
            (smsSimulation ? "SIMULATION" : "RÉEL (Twilio)")) + "│");
        if (!smsSimulation) {
            System.out.println("│ Account SID: " + String.format("%-50s", twilioAccountSid) + "│");
            System.out.println("│ Auth Token: " + String.format("%-51s", "********") + "│");
            System.out.println("│ Numéro Twilio: " + String.format("%-48s", twilioPhoneNumber) + "│");
        }
        System.out.println("├─────────────────────────────────────────────────────────────────┤");
        System.out.println("│ 📡 Opérateurs supportés (Madagascar)                            │");
        System.out.println("├─────────────────────────────────────────────────────────────────┤");
        System.out.println("│ • ORANGE   : 032, 033, 034                                      │");
        System.out.println("│ • TELMA    : 038, 039                                           │");
        System.out.println("│ • AIRTEL   : 037                                                │");
        System.out.println("│ • BLUELINE : 031                                                │");
        System.out.println("└─────────────────────────────────────────────────────────────────┘\n");
    }
}
