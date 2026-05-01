package com.catechese.controller;

import com.catechese.service.BackupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin/backup")
public class BackupController {
    
    @Autowired
    private BackupService backupService;
    
    @GetMapping
    public String showBackupPage(Model model) {
        model.addAttribute("backups", backupService.listBackups());
        return "admin/backup/index";
    }
    
    @PostMapping("/create")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createBackup() {
        Map<String, Object> response = new HashMap<>();
        try {
            backupService.performBackup();
            response.put("success", true);
            response.put("message", "Backup créé avec succès");
            response.put("backups", backupService.listBackups());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Erreur: " + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/list")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> listBackups() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("backups", backupService.listBackups());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/download/{filename}")
    public ResponseEntity<byte[]> downloadBackup(@PathVariable String filename) throws Exception {
        Path path = Paths.get("./backups/" + filename);
        byte[] content = Files.readAllBytes(path);
        
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(content);
    }
    
    @PostMapping("/restore")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> restoreBackup(@RequestParam String filename) {
        Map<String, Object> response = new HashMap<>();
        try {
            backupService.restoreBackup("./backups/" + filename);
            response.put("success", true);
            response.put("message", "Restauration effectuée avec succès");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Erreur: " + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/upload")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> uploadBackup(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String filename = "uploaded_" + timestamp + ".sql.gz";
            Path path = Paths.get("./backups/" + filename);
            Files.write(path, file.getBytes());
            
            response.put("success", true);
            response.put("message", "Backup uploadé avec succès");
            response.put("backups", backupService.listBackups());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Erreur: " + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }
}
