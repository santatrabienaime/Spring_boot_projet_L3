package com.catechese.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class InscriptionRequest {
    
    @NotBlank(message = "Nom est obligatoire")
    @Size(min = 2, max = 50)
    private String nom;
    
    @NotBlank(message = "Prénom est obligatoire")
    @Size(min = 2, max = 50)
    private String prenom;
    
    @NotBlank(message = "Sexe est obligatoire")
    private String sexe;
    
    @NotNull(message = "Date de naissance est obligatoire")
    private LocalDate dateNaiss;
    
    @NotBlank(message = "Lieu de naissance est obligatoire")
    private String lieuNaiss;
    
    @NotBlank(message = "Adresse est obligatoire")
    private String adresse;
    
    @NotBlank(message = "Numéro d'acte de naissance est obligatoire")
    private String numActeNaiss;
    
    @NotBlank(message = "Téléphone parent est obligatoire")
    @Pattern(regexp = "(032|033|034|038|039)[0-9]{7}|[0-9]{9}", message = "Format téléphone invalide")
    private String telephoneParent;
    
    @NotBlank(message = "Nom du parrain/marraine est obligatoire")
    private String nomPB;
    
    private LocalDate dateBapteme;
    private String nomPere;
    private String nomMere;
    private String nomCorrespondant;
    
    @NotNull(message = "Classe est obligatoire")
    private Integer classeId;
    
    private Integer quartierId;
    private Integer fikambananaId;
    
    @Email(message = "Email invalide")
    private String emailParent;
    
    private String notes;
    
    // Getters et Setters
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    
    public String getSexe() { return sexe; }
    public void setSexe(String sexe) { this.sexe = sexe; }
    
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
    
    public String getNomPB() { return nomPB; }
    public void setNomPB(String nomPB) { this.nomPB = nomPB; }
    
    public LocalDate getDateBapteme() { return dateBapteme; }
    public void setDateBapteme(LocalDate dateBapteme) { this.dateBapteme = dateBapteme; }
    
    public String getNomPere() { return nomPere; }
    public void setNomPere(String nomPere) { this.nomPere = nomPere; }
    
    public String getNomMere() { return nomMere; }
    public void setNomMere(String nomMere) { this.nomMere = nomMere; }
    
    public String getNomCorrespondant() { return nomCorrespondant; }
    public void setNomCorrespondant(String nomCorrespondant) { this.nomCorrespondant = nomCorrespondant; }
    
    public Integer getClasseId() { return classeId; }
    public void setClasseId(Integer classeId) { this.classeId = classeId; }
    
    public Integer getQuartierId() { return quartierId; }
    public void setQuartierId(Integer quartierId) { this.quartierId = quartierId; }
    
    public Integer getFikambananaId() { return fikambananaId; }
    public void setFikambananaId(Integer fikambananaId) { this.fikambananaId = fikambananaId; }
    
    public String getEmailParent() { return emailParent; }
    public void setEmailParent(String emailParent) { this.emailParent = emailParent; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
