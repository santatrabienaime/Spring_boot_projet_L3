package com.catechese.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notes")
public class Note {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @ManyToOne
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;
    
    @ManyToOne
    @JoinColumn(name = "classe_id", nullable = false)
    private Classe classe;
    
    @Column(name = "note_samedi")
    private Double noteSamedi = 0.0;
    
    @Column(name = "note_dimanche")
    private Double noteDimanche = 0.0;
    
    @Column(name = "trimestre", nullable = false)
    private Integer trimestre;
    
    @Column(name = "annee_scolaire", nullable = false, length = 9)
    private String anneeScolaire;
    
    @Column(name = "date_saisie")
    private LocalDateTime dateSaisie;
    
    @Column(name = "saisi_par", length = 100)
    private String saisiPar;
    
    public Double getTotalNote() {
        Double samedi = noteSamedi != null ? noteSamedi : 0.0;
        Double dimanche = noteDimanche != null ? noteDimanche : 0.0;
        return (samedi + dimanche) / 2;
    }
    
    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public Etudiant getEtudiant() { return etudiant; }
    public void setEtudiant(Etudiant etudiant) { this.etudiant = etudiant; }
    
    public Classe getClasse() { return classe; }
    public void setClasse(Classe classe) { this.classe = classe; }
    
    public Double getNoteSamedi() { return noteSamedi; }
    public void setNoteSamedi(Double noteSamedi) { this.noteSamedi = noteSamedi; }
    
    public Double getNoteDimanche() { return noteDimanche; }
    public void setNoteDimanche(Double noteDimanche) { this.noteDimanche = noteDimanche; }
    
    public Integer getTrimestre() { return trimestre; }
    public void setTrimestre(Integer trimestre) { this.trimestre = trimestre; }
    
    public String getAnneeScolaire() { return anneeScolaire; }
    public void setAnneeScolaire(String anneeScolaire) { this.anneeScolaire = anneeScolaire; }
    
    public LocalDateTime getDateSaisie() { return dateSaisie; }
    public void setDateSaisie(LocalDateTime dateSaisie) { this.dateSaisie = dateSaisie; }
    
    public String getSaisiPar() { return saisiPar; }
    public void setSaisiPar(String saisiPar) { this.saisiPar = saisiPar; }
}
