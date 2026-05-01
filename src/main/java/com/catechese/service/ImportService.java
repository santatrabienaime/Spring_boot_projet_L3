package com.catechese.service;

import com.catechese.model.Etudiant;
import com.catechese.model.Etudiant.Sexe;
import com.catechese.repository.ClasseRepository;
import com.catechese.repository.EtudiantRepository;
import com.catechese.repository.FikambananaRepository;
import com.catechese.repository.QuartierRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class ImportService {
    
    @Autowired
    private EtudiantRepository etudiantRepository;
    
    @Autowired
    private ClasseRepository classeRepository;
    
    @Autowired
    private QuartierRepository quartierRepository;
    
    @Autowired
    private FikambananaRepository fikambananaRepository;
    
    public ImportResult importEtudiantsFromExcel(MultipartFile file) throws Exception {
        List<Etudiant> etudiants = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        int successCount = 0;
        
        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // Skip header
                
                try {
                    Etudiant etudiant = new Etudiant();
                    
                    String nom = getCellString(row.getCell(0), formatter);
                    String prenom = getCellString(row.getCell(1), formatter);
                    String sexe = getCellString(row.getCell(2), formatter);
                    String dateNaissStr = getCellString(row.getCell(3), formatter);
                    String lieuNaiss = getCellString(row.getCell(4), formatter);
                    String adresse = getCellString(row.getCell(5), formatter);
                    String numActe = getCellString(row.getCell(6), formatter);
                    String telephone = getCellString(row.getCell(7), formatter);
                    String dateBaptemeStr = getCellString(row.getCell(8), formatter);
                    String classeNom = getCellString(row.getCell(9), formatter);
                    String quartierNom = getCellString(row.getCell(10), formatter);
                    String fikambananaNom = getCellString(row.getCell(11), formatter);
                    
                    if (nom == null || nom.isEmpty()) {
                        errors.add("Ligne " + (row.getRowNum() + 1) + ": Nom manquant");
                        continue;
                    }
                    if (prenom == null || prenom.isEmpty()) {
                        errors.add("Ligne " + (row.getRowNum() + 1) + ": Prénom manquant");
                        continue;
                    }
                    
                    etudiant.setNom(nom);
                    etudiant.setPrenom(prenom);
                    etudiant.setSexe("Homme".equalsIgnoreCase(sexe) ? Sexe.Homme : Sexe.Femme);
                    
                    if (dateNaissStr != null && !dateNaissStr.isEmpty()) {
                        try {
                            etudiant.setDateNaiss(LocalDate.parse(dateNaissStr, dateFormatter));
                        } catch (Exception e) {
                            errors.add("Ligne " + (row.getRowNum() + 1) + ": Format date naissance invalide");
                            continue;
                        }
                    }
                    
                    etudiant.setLieuNaiss(lieuNaiss != null ? lieuNaiss : "");
                    etudiant.setAdresse(adresse != null ? adresse : "");
                    etudiant.setNumActeNaiss(numActe != null ? numActe : "");
                    etudiant.setTelephoneParent(telephone != null ? telephone : "");
                    etudiant.setNomPB(""); // Valeur par défaut
                    
                    if (dateBaptemeStr != null && !dateBaptemeStr.isEmpty()) {
                        try {
                            etudiant.setDateBapteme(LocalDate.parse(dateBaptemeStr, dateFormatter));
                        } catch (Exception e) {
                            // Date invalide, ignorer
                        }
                    }
                    
                    // Associations - Utiliser findFirstByNomC ou autre méthode
                    if (classeNom != null && !classeNom.isEmpty()) {
                        classeRepository.findByNomC(classeNom).ifPresent(etudiant::setClasse);
                    }
                    if (quartierNom != null && !quartierNom.isEmpty()) {
                        quartierRepository.findByNomQuar(quartierNom).ifPresent(etudiant::setQuartier);
                    }
                    if (fikambananaNom != null && !fikambananaNom.isEmpty()) {
                        fikambananaRepository.findByNomFik(fikambananaNom).ifPresent(etudiant::setFikambanana);
                    }
                    
                    etudiants.add(etudiant);
                    successCount++;
                    
                } catch (Exception e) {
                    errors.add("Ligne " + (row.getRowNum() + 1) + ": " + e.getMessage());
                }
            }
        }
        
        if (!etudiants.isEmpty()) {
            etudiantRepository.saveAll(etudiants);
        }
        
        ImportResult result = new ImportResult();
        result.setTotal(etudiants.size() + errors.size());
        result.setSuccess(successCount);
        result.setErrors(errors);
        
        return result;
    }
    
    private String getCellString(Cell cell, DataFormatter formatter) {
        if (cell == null) return null;
        String value = formatter.formatCellValue(cell);
        return value != null && !value.isEmpty() ? value : null;
    }
    
    public static class ImportResult {
        private int total;
        private int success;
        private List<String> errors;
        
        public int getTotal() { return total; }
        public void setTotal(int total) { this.total = total; }
        public int getSuccess() { return success; }
        public void setSuccess(int success) { this.success = success; }
        public List<String> getErrors() { return errors; }
        public void setErrors(List<String> errors) { this.errors = errors; }
    }
}
