package com.catechese.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "fikambanana")
public class Fikambanana {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IdF") private Integer idF;
    @Column(name = "NomFik") private String nomFik;
    @Column(name = "NomResp") private String nomResp;
    @Column(name = "TelResp") private String telResp;
    @Column(name = "NomResp2") private String nomResp2;
    @Column(name = "TelResp2") private String telResp2;
    @OneToMany(mappedBy = "fikambanana") private List<Etudiant> etudiants;

    // getters/setters
    public Integer getIdF() { return idF; }
    public void setIdF(Integer idF) { this.idF = idF; }
    public String getNomFik() { return nomFik; }
    public void setNomFik(String nomFik) { this.nomFik = nomFik; }
    public String getNomResp() { return nomResp; }
    public void setNomResp(String nomResp) { this.nomResp = nomResp; }
    public String getTelResp() { return telResp; }
    public void setTelResp(String telResp) { this.telResp = telResp; }
    public String getNomResp2() { return nomResp2; }
    public void setNomResp2(String nomResp2) { this.nomResp2 = nomResp2; }
    public String getTelResp2() { return telResp2; }
    public void setTelResp2(String telResp2) { this.telResp2 = telResp2; }
    public List<Etudiant> getEtudiants() { return etudiants; }
    public void setEtudiants(List<Etudiant> etudiants) { this.etudiants = etudiants; }
}