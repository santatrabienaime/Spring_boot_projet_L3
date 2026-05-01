package com.catechese.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

@Service
public class BackupService {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Value("${backup.directory:./backups}")
    private String backupDirectory;
    
    @Value("${backup.retention-days:30}")
    private int retentionDays;
    
    @Value("${backup.enabled:false}")
    private boolean backupEnabled;
    
    /**
     * Sauvegarde manuelle
     */
    public void performBackup() {
        if (!backupEnabled) {
            System.out.println("📁 Backup automatique désactivé");
            return;
        }
        
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String backupFileName = backupDirectory + "/backup_" + timestamp + ".sql";
            
            new File(backupDirectory).mkdirs();
            
            // Exporter via JDBC
            exportViaJDBC(backupFileName);
            
            // Compresser le fichier
            compressFile(backupFileName);
            
            System.out.println("✅ Backup créé avec succès: " + backupFileName + ".gz");
            cleanupOldBackups();
            
        } catch (Exception e) {
            System.err.println("❌ Erreur backup: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Restauration d'un backup
     */
    public void restoreBackup(String backupFilePath) throws Exception {
        System.out.println("🔄 Restauration du backup: " + backupFilePath);
        
        // Décompresser le fichier
        String sqlContent = decompressGzipFile(backupFilePath);
        
        // Exécuter le script SQL
        try {
            // Diviser le script en commandes individuelles
            String[] commands = sqlContent.split(";");
            for (String command : commands) {
                String trimmed = command.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("--")) {
                    try {
                        jdbcTemplate.execute(trimmed);
                    } catch (Exception e) {
                        System.err.println("Erreur lors de l'exécution: " + e.getMessage());
                        // Continuer malgré les erreurs
                    }
                }
            }
            System.out.println("✅ Restauration complétée depuis: " + backupFilePath);
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la restauration: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Export des tables via JDBC
     */
    private void exportViaJDBC(String fileName) throws Exception {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println("-- Backup généré le " + LocalDateTime.now());
            writer.println("-- Application: Gestion Catéchèse");
            writer.println();
            
            // Liste des tables à exporter
            String[] tables = {"users", "etudiant", "classes", "quartier", "fikambanana", "notes", "presences", "audit_logs", "notifications"};
            
            for (String table : tables) {
                exportTableData(writer, table);
            }
        }
    }
    
    /**
     * Export des données d'une table
     */
    private void exportTableData(PrintWriter writer, String tableName) {
        try {
            // Vérifier si la table existe
            List<String> tables = jdbcTemplate.queryForList(
                "SELECT table_name FROM information_schema.tables WHERE table_name = ?", 
                String.class, tableName);
            
            if (tables.isEmpty()) {
                writer.println("-- Table " + tableName + " n'existe pas");
                writer.println();
                return;
            }
            
            writer.println("-- Table: " + tableName);
            writer.println("DELETE FROM " + tableName + ";");
            writer.println();
            
            // Récupérer toutes les données
            List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT * FROM " + tableName);
            
            if (rows.isEmpty()) {
                writer.println("-- Aucune donnée dans " + tableName);
                writer.println();
                return;
            }
            
            // Construire les INSERTs
            for (Map<String, Object> row : rows) {
                StringBuilder columns = new StringBuilder();
                StringBuilder values = new StringBuilder();
                
                for (Map.Entry<String, Object> entry : row.entrySet()) {
                    if (columns.length() > 0) {
                        columns.append(", ");
                        values.append(", ");
                    }
                    columns.append(entry.getKey());
                    values.append(formatValue(entry.getValue()));
                }
                
                writer.println("INSERT INTO " + tableName + " (" + columns + ") VALUES (" + values + ");");
            }
            writer.println();
            
        } catch (Exception e) {
            writer.println("-- Erreur export " + tableName + ": " + e.getMessage());
            writer.println();
        }
    }
    
    /**
     * Formater une valeur pour SQL
     */
    private String formatValue(Object value) {
        if (value == null) {
            return "NULL";
        }
        if (value instanceof String) {
            return "'" + ((String) value).replace("'", "''") + "'";
        }
        if (value instanceof LocalDateTime) {
            return "'" + ((LocalDateTime) value).toString() + "'";
        }
        if (value instanceof LocalDate) {
            return "'" + ((LocalDate) value).toString() + "'";
        }
        if (value instanceof Boolean) {
            return ((Boolean) value) ? "TRUE" : "FALSE";
        }
        if (value instanceof Enum) {
            return "'" + ((Enum<?>) value).name() + "'";
        }
        return value.toString();
    }
    
    /**
     * Compression d'un fichier
     */
    private void compressFile(String fileName) throws IOException {
        try (FileInputStream fis = new FileInputStream(fileName);
             GZIPOutputStream gzos = new GZIPOutputStream(new FileOutputStream(fileName + ".gz"))) {
            byte[] buffer = new byte[8192];
            int length;
            while ((length = fis.read(buffer)) > 0) {
                gzos.write(buffer, 0, length);
            }
        }
        // Supprimer le fichier non compressé
        new File(fileName).delete();
    }
    
    /**
     * Décompression d'un fichier gzip
     */
    private String decompressGzipFile(String filePath) throws Exception {
        StringBuilder content = new StringBuilder();
        try (GZIPInputStream gis = new GZIPInputStream(new FileInputStream(filePath));
             InputStreamReader isr = new InputStreamReader(gis);
             BufferedReader br = new BufferedReader(isr)) {
            
            String line;
            while ((line = br.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }
    
    /**
     * Liste des backups disponibles
     */
    public List<String> listBackups() {
        List<String> backups = new ArrayList<>();
        File dir = new File(backupDirectory);
        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles((d, name) -> name.endsWith(".sql.gz"));
            if (files != null) {
                Arrays.sort(files, Comparator.comparing(File::lastModified).reversed());
                for (File f : files) {
                    backups.add(f.getName());
                }
            }
        }
        return backups;
    }
    
    /**
     * Nettoyage des anciens backups
     */
    private void cleanupOldBackups() {
        File dir = new File(backupDirectory);
        if (dir.exists() && dir.isDirectory()) {
            long cutoff = System.currentTimeMillis() - (retentionDays * 24L * 60L * 60L * 1000L);
            File[] files = dir.listFiles((d, name) -> name.endsWith(".sql.gz"));
            if (files != null) {
                for (File f : files) {
                    if (f.lastModified() < cutoff) {
                        boolean deleted = f.delete();
                        if (deleted) {
                            System.out.println("🗑️ Ancien backup supprimé: " + f.getName());
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Sauvegarde programmée (tous les jours à 2h)
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void scheduledBackup() {
        if (backupEnabled) {
            System.out.println("📁 Backup automatique programmé: " + LocalDateTime.now());
            performBackup();
        }
    }
}
