package com.catechese.service;

import com.catechese.model.AuditLogEnhanced;
import com.catechese.model.AuditLogEnhanced.AuditStatus;
import com.catechese.repository.AuditLogEnhancedRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
public class AuditServiceEnhanced {
    
    private static final Logger logger = LoggerFactory.getLogger(AuditServiceEnhanced.class);
    
    @Autowired
    private AuditLogEnhancedRepository auditRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    /**
     * Enregistrement asynchrone d'un log d'audit
     */
    @Async
    @Transactional
    public CompletableFuture<Void> logAsync(String action, String entityType, Object entityId, 
                                              Object oldValue, Object newValue, String username, 
                                              String userRole, HttpServletRequest request) {
        log(action, entityType, entityId, oldValue, newValue, username, userRole, request);
        return CompletableFuture.completedFuture(null);
    }
    
    /**
     * Enregistrement d'un log d'audit standard
     */
    @Transactional
    public void log(String action, String entityType, Object entityId, 
                    Object oldValue, Object newValue, String username, 
                    String userRole, HttpServletRequest request) {
        
        AuditLogEnhanced log = new AuditLogEnhanced();
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId != null ? entityId.toString() : null);
        log.setUsername(username != null ? username : "SYSTEM");
        log.setUserRole(userRole != null ? userRole : "SYSTEM");
        log.setTimestamp(LocalDateTime.now());
        log.setStatus(AuditStatus.SUCCESS);
        
        // Sérialisation des valeurs
        try {
            if (oldValue != null) {
                log.setOldValue(objectMapper.writeValueAsString(oldValue));
            }
            if (newValue != null) {
                log.setNewValue(objectMapper.writeValueAsString(newValue));
            }
        } catch (Exception e) {
            logger.warn("Erreur lors de la sérialisation des valeurs: {}", e.getMessage());
            log.setOldValue(oldValue != null ? oldValue.toString() : null);
            log.setNewValue(newValue != null ? newValue.toString() : null);
        }
        
        // Informations de la requête
        if (request != null) {
            log.setIpAddress(getClientIp(request));
            log.setUserAgent(request.getHeader("User-Agent"));
            log.setRequestUrl(request.getRequestURI());
            log.setHttpMethod(request.getMethod());
        }
        
        auditRepository.save(log);
        logger.debug("Audit log créé: {} - {} - {}", action, username, entityType);
    }
    
    /**
     * Enregistrement d'un log d'erreur
     */
    @Transactional
    public void logError(String action, String entityType, Object entityId,
                         String username, String userRole, String errorMessage,
                         HttpServletRequest request) {
        
        AuditLogEnhanced log = new AuditLogEnhanced();
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId != null ? entityId.toString() : null);
        log.setUsername(username != null ? username : "SYSTEM");
        log.setUserRole(userRole != null ? userRole : "SYSTEM");
        log.setTimestamp(LocalDateTime.now());
        log.setStatus(AuditStatus.FAILURE);
        log.setErrorMessage(errorMessage);
        
        if (request != null) {
            log.setIpAddress(getClientIp(request));
            log.setUserAgent(request.getHeader("User-Agent"));
            log.setRequestUrl(request.getRequestURI());
            log.setHttpMethod(request.getMethod());
        }
        
        auditRepository.save(log);
        logger.error("Audit error: {} - {} - {}", action, username, errorMessage);
    }
    
    /**
     * Enregistrement d'un log avec durée d'exécution
     */
    @Transactional
    public void logWithDuration(String action, String entityType, Object entityId,
                                 String username, String userRole, long durationMs,
                                 HttpServletRequest request) {
        
        AuditLogEnhanced log = new AuditLogEnhanced();
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId != null ? entityId.toString() : null);
        log.setUsername(username != null ? username : "SYSTEM");
        log.setUserRole(userRole != null ? userRole : "SYSTEM");
        log.setTimestamp(LocalDateTime.now());
        log.setExecutionTimeMs(durationMs);
        log.setStatus(durationMs > 1000 ? AuditStatus.WARNING : AuditStatus.SUCCESS);
        
        if (request != null) {
            log.setIpAddress(getClientIp(request));
            log.setUserAgent(request.getHeader("User-Agent"));
            log.setRequestUrl(request.getRequestURI());
            log.setHttpMethod(request.getMethod());
        }
        
        auditRepository.save(log);
        
        if (durationMs > 1000) {
            logger.warn("Opération lente: {} - {}ms", action, durationMs);
        }
    }
    
    /**
     * Recherche de logs avec filtres
     */
    public Page<AuditLogEnhanced> searchLogs(String username, String action, 
                                              LocalDateTime startDate, LocalDateTime endDate,
                                              Pageable pageable) {
        if (username != null && !username.isEmpty()) {
            return auditRepository.findByUsernameOrderByTimestampDesc(username, pageable);
        } else if (action != null && !action.isEmpty()) {
            return auditRepository.findByActionContainingIgnoreCase(action, pageable);
        } else if (startDate != null && endDate != null) {
            return auditRepository.findByTimestampBetween(startDate, endDate, pageable);
        } else {
            return auditRepository.findAll(pageable);
        }
    }
    
    /**
     * Statistiques d'audit
     */
    public Map<String, Object> getAuditStats() {
        Map<String, Object> stats = new HashMap<>();
        
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        LocalDateTime monthAgo = LocalDateTime.now().minusDays(30);
        
        stats.put("totalLogs", auditRepository.count());
        stats.put("logsLastWeek", auditRepository.countByTimestampBetween(weekAgo, LocalDateTime.now()));
        stats.put("logsLastMonth", auditRepository.countByTimestampBetween(monthAgo, LocalDateTime.now()));
        stats.put("actionFrequency", auditRepository.getActionFrequency());
        stats.put("statusSummary", auditRepository.getStatusSummary());
        
        try {
            stats.put("topActiveUsers", auditRepository.getTopActiveUsers(monthAgo, LocalDateTime.now()));
        } catch (Exception e) {
            logger.warn("Impossible de récupérer les utilisateurs actifs: {}", e.getMessage());
            stats.put("topActiveUsers", List.of());
        }
        
        return stats;
    }
    
    /**
     * Activité d'un utilisateur spécifique
     */
    public Map<String, Object> getUserActivity(String username, LocalDateTime start, LocalDateTime end) {
        Map<String, Object> activity = new HashMap<>();
        Page<AuditLogEnhanced> logs = auditRepository.findByUsernameOrderByTimestampDesc(username, Pageable.ofSize(100));
        
        activity.put("totalActions", logs.getTotalElements());
        activity.put("recentActions", logs.getContent().stream().limit(10).toList());
        
        try {
            activity.put("actionBreakdown", auditRepository.getActionFrequency());
        } catch (Exception e) {
            activity.put("actionBreakdown", List.of());
        }
        
        return activity;
    }
    
    /**
     * Récupération de l'adresse IP du client
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
    
    /**
     * Nettoyage des anciens logs
     */
    @Transactional
    public void cleanupOldLogs(int daysToKeep) {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(daysToKeep);
        List<AuditLogEnhanced> oldLogs = auditRepository.findByTimestampBefore(cutoff);
        int count = oldLogs.size();
        
        if (!oldLogs.isEmpty()) {
            auditRepository.deleteAll(oldLogs);
            logger.info("Nettoyage des logs antérieurs à {} jours - {} logs supprimés", daysToKeep, count);
        } else {
            logger.debug("Aucun log à nettoyer avant {} jours", daysToKeep);
        }
    }
    
    /**
     * Suppression des logs par date (version alternative)
     */
    @Transactional
    public int deleteLogsBefore(LocalDateTime cutoff) {
        List<AuditLogEnhanced> oldLogs = auditRepository.findByTimestampBefore(cutoff);
        int count = oldLogs.size();
        if (!oldLogs.isEmpty()) {
            auditRepository.deleteAll(oldLogs);
            logger.info("Suppression de {} logs avant {}", count, cutoff);
        }
        return count;
    }
    
    /**
     * Enregistrement simplifié sans requête HTTP
     */
    @Transactional
    public void logSimple(String action, String username, String details) {
        AuditLogEnhanced log = new AuditLogEnhanced();
        log.setAction(action);
        log.setUsername(username != null ? username : "SYSTEM");
        log.setUserRole("SYSTEM");
        log.setTimestamp(LocalDateTime.now());
        log.setStatus(AuditStatus.SUCCESS);
        log.setOldValue(details);
        
        auditRepository.save(log);
        logger.debug("Audit simple: {} - {}", action, username);
    }
    
    /**
     * Enregistrement avec entité
     */
    @Transactional
    public void logEntity(String action, String entityType, Long entityId, 
                          String username, String details) {
        AuditLogEnhanced log = new AuditLogEnhanced();
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId != null ? entityId.toString() : null);
        log.setUsername(username != null ? username : "SYSTEM");
        log.setTimestamp(LocalDateTime.now());
        log.setStatus(AuditStatus.SUCCESS);
        log.setNewValue(details);
        
        auditRepository.save(log);
        logger.debug("Audit entity: {} - {} - {}", action, entityType, entityId);
    }
    
    /**
     * Enregistrement de log avec ancienne et nouvelle valeur
     */
    @Transactional
    public void logUpdate(String action, String entityType, Object entityId,
                          String oldValue, String newValue, String username) {
        AuditLogEnhanced log = new AuditLogEnhanced();
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId != null ? entityId.toString() : null);
        log.setUsername(username != null ? username : "SYSTEM");
        log.setTimestamp(LocalDateTime.now());
        log.setStatus(AuditStatus.SUCCESS);
        log.setOldValue(oldValue);
        log.setNewValue(newValue);
        
        auditRepository.save(log);
        logger.debug("Audit update: {} - {} - {}", action, entityType, entityId);
    }
    
    /**
     * Vérification de l'intégrité des logs
     */
    public boolean isAuditHealthy() {
        try {
            long count = auditRepository.count();
            logger.debug("Audit system healthy - total logs: {}", count);
            return true;
        } catch (Exception e) {
            logger.error("Audit system error: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Export des logs pour une période
     */
    public List<AuditLogEnhanced> exportLogs(LocalDateTime startDate, LocalDateTime endDate) {
        return auditRepository.findByTimestampBetween(startDate, endDate, Pageable.unpaged()).getContent();
    }
    
    /**
     * Compter les logs par action
     */
    public Map<String, Long> countByAction() {
        Map<String, Long> result = new HashMap<>();
        List<Object[]> actionFrequency = auditRepository.getActionFrequency();
        for (Object[] item : actionFrequency) {
            result.put((String) item[0], ((Number) item[1]).longValue());
        }
        return result;
    }
    
    /**
     * Compter les logs par statut
     */
    public Map<AuditStatus, Long> countByStatus() {
        Map<AuditStatus, Long> result = new HashMap<>();
        List<Object[]> statusSummary = auditRepository.getStatusSummary();
        for (Object[] item : statusSummary) {
            result.put((AuditStatus) item[0], ((Number) item[1]).longValue());
        }
        return result;
    }
}
