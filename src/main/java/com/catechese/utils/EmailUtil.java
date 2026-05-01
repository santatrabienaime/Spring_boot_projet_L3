package com.catechese.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailUtil {

    @Autowired
    private JavaMailSender mailSender;

    public void sendVerificationEmail(String to, String token) {
        String subject = "Confirmation d'inscription - Gestion Catéchèse";
        String confirmationUrl = "http://localhost:8080/confirm?token=" + token;
        String message = "Bonjour,\n\nVeuillez cliquer sur le lien suivant pour valider votre inscription :\n" + confirmationUrl +
                "\n\nCe lien expirera dans 24 heures.\n\nCordialement,\nL'équipe Catéchèse";

        SimpleMailMessage email = new SimpleMailMessage();
        email.setTo(to);
        email.setSubject(subject);
        email.setText(message);
        mailSender.send(email);
    }
}