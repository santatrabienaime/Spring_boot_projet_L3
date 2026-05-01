// Classe.java - Modifier la relation
package com.catechese.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "classes")
public class Classe {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IdC") 
    private Integer idC;
    
    @Column(name = "NomC") 
    private String nomC;
    
    @Column(name = "NomProf") 
    private String nomProf;
    @Column(name = "NomProf2") 
    private String nomProf2;
    @Column(name = "NomProf3") 
    private String nomProf3;
    @Column(name = "NomProf4") 
    private String nomProf4;
    @Column(name = "TelProf") 
    private String telProf;
    @Column(name = "TelProf2") 
    private String telProf2;
    @Column(name = "TelProf3") 
    private String telProf3;
    @Column(name = "TelProf4") 
    private String telProf4;
    
    // Changer FetchType.EAGER pour charger automatiquement les étudiants
    @OneToMany(mappedBy = "classe", fetch = FetchType.EAGER)
    private List<Etudiant> etudiants;

    // Getters et Setters
    public Integer getIdC() { return idC; }
    public void setIdC(Integer idC) { this.idC = idC; }
    public String getNomC() { return nomC; }
    public void setNomC(String nomC) { this.nomC = nomC; }
    public String getNomProf() { return nomProf; }
    public void setNomProf(String nomProf) { this.nomProf = nomProf; }
    public String getNomProf2() { return nomProf2; }
    public void setNomProf2(String nomProf2) { this.nomProf2 = nomProf2; }
    public String getNomProf3() { return nomProf3; }
    public void setNomProf3(String nomProf3) { this.nomProf3 = nomProf3; }
    public String getNomProf4() { return nomProf4; }
    public void setNomProf4(String nomProf4) { this.nomProf4 = nomProf4; }
    public String getTelProf() { return telProf; }
    public void setTelProf(String telProf) { this.telProf = telProf; }
    public String getTelProf2() { return telProf2; }
    public void setTelProf2(String telProf2) { this.telProf2 = telProf2; }
    public String getTelProf3() { return telProf3; }
    public void setTelProf3(String telProf3) { this.telProf3 = telProf3; }
    public String getTelProf4() { return telProf4; }
    public void setTelProf4(String telProf4) { this.telProf4 = telProf4; }
    public List<Etudiant> getEtudiants() { return etudiants; }
    public void setEtudiants(List<Etudiant> etudiants) { this.etudiants = etudiants; }
}
