package com.catechese.dto;

import com.catechese.model.Role;

public class UserRegistrationDto {
    
    private Long id;
    private String fullName;
    private String email;
    private String password;
    private String telephone;
    private String specialite;
    private Role role;
    private Integer classeId;
    
    public UserRegistrationDto() {}
    
    // Getters
    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getTelephone() { return telephone; }
    public String getSpecialite() { return specialite; }
    public Role getRole() { return role; }
    public Integer getClasseId() { return classeId; }
    
    // Setters
    public void setId(Long id) { this.id = id; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }
    public void setRole(Role role) { this.role = role; }
    public void setClasseId(Integer classeId) { this.classeId = classeId; }
}
