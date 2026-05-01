// GestionCatecheseApplication.java
package com.catechese;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@SpringBootApplication
@EnableCaching
@EnableScheduling
@EnableAsync
public class GestionCatecheseApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionCatecheseApplication.class, args);
    }

    @Bean
    public CommandLineRunner commandLineRunner() {
        return args -> {
            System.out.println("\n" +
                "╔══════════════════════════════════════════════════════════════════════════════╗\n" +
                "║                                                                              ║\n" +
                "║   🎓 APPLICATION DE GESTION DE CATÉCHÈSE v2.0 🎓                             ║\n" +
                "║                                                                              ║\n" +
                "║   ✅ Application démarrée avec succès !                                      ║\n" +
                "║   🌐 Accédez à l'application : http://localhost:8080                        ║\n" +
                "║   🔑 Page de connexion : http://localhost:8080/login                        ║\n" +
                "║   📝 Page d'inscription : http://localhost:8080/inscription                 ║\n" +
                "║                                                                              ║\n" +
                "║   👤 Compte administrateur par défaut :                                      ║\n" +
                "║      Email: admin@catechese.com                                             ║\n" +
                "║      Mot de passe: admin123                                                 ║\n" +
                "║                                                                              ║\n" +
                "║   🚀 L'application est prête à être utilisée !                              ║\n" +
                "║   📅 " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) + " ║\n" +
                "║                                                                              ║\n" +
                "╚══════════════════════════════════════════════════════════════════════════════╝\n");
        };
    }
}
