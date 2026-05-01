package com.catechese.service;

import com.catechese.model.Notification;
import com.catechese.model.Role;
import com.catechese.model.User;
import com.catechese.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private UserService userService;
    
    @Transactional
    public Notification sendToRole(String title, String message, Notification.NotificationType type, Role targetRole) {
        return sendToRole(title, message, type, targetRole, null, null);
    }
    
    @Transactional
    public Notification sendToRole(String title, String message, Notification.NotificationType type, 
                                   Role targetRole, String actionUrl, String actionText) {
        Notification notification = new Notification();
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setTargetRole(targetRole.name());
        notification.setCreatedAt(LocalDateTime.now());
        notification.setActionUrl(actionUrl);
        notification.setActionText(actionText);
        return notificationRepository.save(notification);
    }
    
    @Transactional
    public Notification sendToUser(String title, String message, Notification.NotificationType type, Long userId) {
        return sendToUser(title, message, type, userId, null, null);
    }
    
    @Transactional
    public Notification sendToUser(String title, String message, Notification.NotificationType type, 
                                   Long userId, String actionUrl, String actionText) {
        Notification notification = new Notification();
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setTargetUserId(userId);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setActionUrl(actionUrl);
        notification.setActionText(actionText);
        return notificationRepository.save(notification);
    }
    
    @Transactional
    public void sendToAllAdmins(String title, String message, Notification.NotificationType type) {
        List<User> admins = userService.findAllAdmins();
        for (User admin : admins) {
            sendToUser(title, message, type, admin.getId());
        }
    }
    
    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (notification != null && (notification.getTargetUserId() == null || 
            notification.getTargetUserId().equals(userId))) {
            notification.setRead(true);
            notification.setReadAt(LocalDateTime.now());
            notificationRepository.save(notification);
        }
    }
    
    @Transactional
    public void markAllAsReadForUser(Long userId, String role) {
        List<Notification> notifications = notificationRepository.findByTargetRoleAndReadFalseOrderByCreatedAtDesc(role);
        for (Notification n : notifications) {
            n.setRead(true);
            n.setReadAt(LocalDateTime.now());
        }
        notificationRepository.saveAll(notifications);
    }
    
    public Page<Notification> getUserNotifications(Long userId, String role, Pageable pageable) {
        return notificationRepository.findAllForUser(role, userId, pageable);
    }
    
    public long countUnread(Long userId, String role) {
        return notificationRepository.countUnreadForUser(role, userId);
    }
    
    @Transactional
    public void cleanupOldNotifications(int daysToKeep) {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(daysToKeep);
        notificationRepository.deleteByCreatedAtBefore(cutoff);
    }
}
