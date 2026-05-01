// DataInitializer.java
package com.catechese.config;

import com.catechese.model.*;
import com.catechese.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private EtudiantRepository etudiantRepository;
    
    @Autowired
    private ClasseRepository classeRepository;
    
    @Autowired
    private QuartierRepository quartierRepository;
    
    @Autowired
    private FikambananaRepository fikambananaRepository;

    @Override
    public void run(String... args) throws Exception {
        // Créer des classes si la base est vide
        if (classeRepository.count() == 0) {
            Classe classe1 = new Classe();
            classe1.setNomC("Santatra A");
            classeRepository.save(classe1);
            
            Classe classe2 = new Classe();
            classe2.setNomC("Santatra B");
            classeRepository.save(classe2);
        }
        
        // Créer des quartiers
        if (quartierRepository.count() == 0) {
            Quartier quartier1 = new Quartier();
            quartier1.setNomQuar("Ambatovolo");
            quartierRepository.save(quartier1);
            
            Quartier quartier2 = new Quartier();
            quartier2.setNomQuar("Ambatolampy");
            quartierRepository.save(quartier2);
        }
        
        // Créer des fikambananas
        if (fikambananaRepository.count() == 0) {
            Fikambanana fik1 = new Fikambanana();
            fik1.setNomFik("FET");
            fikambananaRepository.save(fik1);
            
            Fikambanana fik2 = new Fikambanana();
            fik2.setNomFik("SDS");
            fikambananaRepository.save(fik2);
        }
        
        // Créer des étudiants de test
        if (etudiantRepository.count() == 0) {
            Classe classe = classeRepository.findAll().get(0);
            Quartier quartier = quartierRepository.findAll().get(0);
            
            for (int i = 1; i <= 10; i++) {
                Etudiant etudiant = new Etudiant();
                etudiant.setNom("Nom" + i);
                etudiant.setPrenom("Prenom" + i);
                etudiant.setSexe(i % 2 == 0 ? Etudiant.Sexe.Homme : Etudiant.Sexe.Femme);
                etudiant.setDateNaiss(LocalDate.of(2010 + (i % 10), 1, 1));
                etudiant.setLieuNaiss("Antananarivo");
                etudiant.setAdresse("Adresse " + i);
                etudiant.setNumActeNaiss("ACTE" + i);
                etudiant.setTelephoneParent("03400000" + i);
                etudiant.setNomPB("Parrain " + i);
                etudiant.setClasse(classe);
                etudiant.setQuartier(quartier);
                etudiantRepository.save(etudiant);
            }
        }
        
        System.out.println("✅ Données de test initialisées avec succès!");
    }
}
