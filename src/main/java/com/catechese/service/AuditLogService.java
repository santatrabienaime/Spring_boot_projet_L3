package com.catechese.service;

import com.catechese.model.AuditLog;
import com.catechese.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuditLogService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Transactional
    public void log(String action, String entityType, Long entityId, String username, String details, String ipAddress) {
        AuditLog log = new AuditLog();
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setUsername(username);
        log.setDetails(details);
        log.setIpAddress(ipAddress);
        log.setTimestamp(LocalDateTime.now());
        auditLogRepository.save(log);
    }

    @Transactional
    public void log(String action, String entityType, Long entityId, String username, String details) {
        log(action, entityType, entityId, username, details, null);
    }

    @Transactional
    public void log(String action, String username, String details) {
        log(action, null, null, username, details, null);
    }
}