package com.catechese.repository;

import com.catechese.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    List<Notification> findByTargetRoleAndReadFalseOrderByCreatedAtDesc(String role);
    List<Notification> findByTargetUserIdAndReadFalseOrderByCreatedAtDesc(Long userId);
    Page<Notification> findByTargetRoleOrderByCreatedAtDesc(String role, Pageable pageable);
    Page<Notification> findByTargetUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    @Query("SELECT n FROM Notification n WHERE (n.targetRole = :role OR n.targetUserId = :userId) ORDER BY n.createdAt DESC")
    Page<Notification> findAllForUser(@Param("role") String role, @Param("userId") Long userId, Pageable pageable);
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE (n.targetRole = :role OR n.targetUserId = :userId) AND n.read = false")
    long countUnreadForUser(@Param("role") String role, @Param("userId") Long userId);
    
    void deleteByCreatedAtBefore(LocalDateTime date);
}
