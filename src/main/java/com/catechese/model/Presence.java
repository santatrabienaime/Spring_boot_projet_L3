// Presence.java - Version corrigée (sans enum interne)
package com.catechese.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "presences")
public class Presence {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;
    
    @Column(name = "date_presence", nullable = false)
    private LocalDate datePresence;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PresenceStatus status;
    
    @Column(name = "motif", length = 255)
    private String motif;
    
    @Column(name = "heure_arrivee")
    private LocalDateTime heureArrivee;
    
    @Column(name = "saisi_par", length = 100)
    private String saisiPar;
    
    @Column(name = "date_saisie")
    private LocalDateTime dateSaisie;
    
    @Column(name = "derniere_modification")
    private LocalDateTime derniereModification;
    
    // Constructeurs
    public Presence() {}
    
    public Presence(Etudiant etudiant, LocalDate datePresence, PresenceStatus status, String saisiPar) {
        this.etudiant = etudiant;
        this.datePresence = datePresence;
        this.status = status;
        this.saisiPar = saisiPar;
        this.dateSaisie = LocalDateTime.now();
    }
    
    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Etudiant getEtudiant() { return etudiant; }
    public void setEtudiant(Etudiant etudiant) { this.etudiant = etudiant; }
    
    public LocalDate getDatePresence() { return datePresence; }
    public void setDatePresence(LocalDate datePresence) { this.datePresence = datePresence; }
    
    public PresenceStatus getStatus() { return status; }
    public void setStatus(PresenceStatus status) { this.status = status; }
    
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }
    
    public LocalDateTime getHeureArrivee() { return heureArrivee; }
    public void setHeureArrivee(LocalDateTime heureArrivee) { this.heureArrivee = heureArrivee; }
    
    public String getSaisiPar() { return saisiPar; }
    public void setSaisiPar(String saisiPar) { this.saisiPar = saisiPar; }
    
    public LocalDateTime getDateSaisie() { return dateSaisie; }
    public void setDateSaisie(LocalDateTime dateSaisie) { this.dateSaisie = dateSaisie; }
    
    public LocalDateTime getDerniereModification() { return derniereModification; }
    public void setDerniereModification(LocalDateTime derniereModification) { this.derniereModification = derniereModification; }
}
