package com.catechese.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "quartier")
public class Quartier {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IdQ") private Integer idQ;
    @Column(name = "NomQuar") private String nomQuar;
    @Column(name = "NomPQ") private String nomPQ;
    @Column(name = "TelPQ") private String telPQ;
    @Column(name = "NomVQ") private String nomVQ;
    @Column(name = "TelVQ") private String telVQ;
    @OneToMany(mappedBy = "quartier") private List<Etudiant> etudiants;

    // getters/setters
    public Integer getIdQ() { return idQ; }
    public void setIdQ(Integer idQ) { this.idQ = idQ; }
    public String getNomQuar() { return nomQuar; }
    public void setNomQuar(String nomQuar) { this.nomQuar = nomQuar; }
    public String getNomPQ() { return nomPQ; }
    public void setNomPQ(String nomPQ) { this.nomPQ = nomPQ; }
    public String getTelPQ() { return telPQ; }
    public void setTelPQ(String telPQ) { this.telPQ = telPQ; }
    public String getNomVQ() { return nomVQ; }
    public void setNomVQ(String nomVQ) { this.nomVQ = nomVQ; }
    public String getTelVQ() { return telVQ; }
    public void setTelVQ(String telVQ) { this.telVQ = telVQ; }
    public List<Etudiant> getEtudiants() { return etudiants; }
    public void setEtudiants(List<Etudiant> etudiants) { this.etudiants = etudiants; }
}