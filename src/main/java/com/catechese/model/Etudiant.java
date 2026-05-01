package com.catechese.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "etudiant")
public class Etudiant {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "nom", length = 50, nullable = false)
    private String nom;
    
    @Column(name = "prenom", length = 50, nullable = false)
    private String prenom;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "sexe", nullable = false)
    private Sexe sexe;
    
    @Column(name = "date_naiss", nullable = false)
    private LocalDate dateNaiss;
    
    @Column(name = "lieu_naiss", length = 100, nullable = false)
    private String lieuNaiss;
    
    @Column(name = "adresse", columnDefinition = "TEXT", nullable = false)
    private String adresse;
    
    @Column(name = "num_acte_naiss", length = 50, nullable = false)
    private String numActeNaiss;
    
    @Column(name = "telephone_parent", length = 15, nullable = false)
    private String telephoneParent;
    
    @Column(name = "date_bapteme")
    private LocalDate dateBapteme;
    
    @Column(name = "nom_pb", length = 100, nullable = false)
    private String nomPB;
    
    // Nouveaux champs
    @Column(name = "nom_pere", length = 100)
    private String nomPere;
    
    @Column(name = "nom_mere", length = 100)
    private String nomMere;
    
    @Column(name = "nom_correspondant", length = 100)
    private String nomCorrespondant;
    
    @Column(name = "num_carte_chretien", length = 50)
    private String numCarteChretien;
    
    @Column(name = "date_inscription")
private LocalDateTime dateInscription;

// Getter et Setter
public LocalDateTime getDateInscription() { return dateInscription; }
public void setDateInscription(LocalDateTime dateInscription) { this.dateInscription = dateInscription; }

    @ManyToOne
    @JoinColumn(name = "IdC")
    private Classe classe;

    @ManyToOne
    @JoinColumn(name = "IdQ")
    private Quartier quartier;

    @ManyToOne
    @JoinColumn(name = "IdF")
    private Fikambanana fikambanana;

    public enum Sexe { 
        Homme, 
        Femme 
    }

    // Getters et Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    
    public Sexe getSexe() { return sexe; }
    public void setSexe(Sexe sexe) { this.sexe = sexe; }
    
    public LocalDate getDateNaiss() { return dateNaiss; }
    public void setDateNaiss(LocalDate dateNaiss) { this.dateNaiss = dateNaiss; }
    
    public String getLieuNaiss() { return lieuNaiss; }
    public void setLieuNaiss(String lieuNaiss) { this.lieuNaiss = lieuNaiss; }
    
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    
    public String getNumActeNaiss() { return numActeNaiss; }
    public void setNumActeNaiss(String numActeNaiss) { this.numActeNaiss = numActeNaiss; }
    
    public String getTelephoneParent() { return telephoneParent; }
    public void setTelephoneParent(String telephoneParent) { this.telephoneParent = telephoneParent; }
    
    public LocalDate getDateBapteme() { return dateBapteme; }
    public void setDateBapteme(LocalDate dateBapteme) { this.dateBapteme = dateBapteme; }
    
    public String getNomPB() { return nomPB; }
    public void setNomPB(String nomPB) { this.nomPB = nomPB; }
    
    public String getNomPere() { return nomPere; }
    public void setNomPere(String nomPere) { this.nomPere = nomPere; }
    
    public String getNomMere() { return nomMere; }
    public void setNomMere(String nomMere) { this.nomMere = nomMere; }
    
    public String getNomCorrespondant() { return nomCorrespondant; }
    public void setNomCorrespondant(String nomCorrespondant) { this.nomCorrespondant = nomCorrespondant; }
    
    public String getNumCarteChretien() { return numCarteChretien; }
    public void setNumCarteChretien(String numCarteChretien) { this.numCarteChretien = numCarteChretien; }
    
    public Classe getClasse() { return classe; }
    public void setClasse(Classe classe) { this.classe = classe; }
    
    public Quartier getQuartier() { return quartier; }
    public void setQuartier(Quartier quartier) { this.quartier = quartier; }
    
    public Fikambanana getFikambanana() { return fikambanana; }
    public void setFikambanana(Fikambanana fikambanana) { this.fikambanana = fikambanana; }
}
