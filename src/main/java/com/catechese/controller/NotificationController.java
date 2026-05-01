package com.catechese.controller;

import com.catechese.model.User;
import com.catechese.service.NotificationService;
import com.catechese.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/notifications")
public class NotificationController {
    
    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping
    public String getNotifications(@RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "20") int size,
                                   Model model,
                                   Principal principal) {
        User user = userService.findByEmail(principal.getName());
        String role = user.getRole().name();
        
        var notifications = notificationService.getUserNotifications(
            user.getId(), role, PageRequest.of(page, size));
        
        model.addAttribute("notifications", notifications);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", notifications.getTotalPages());
        model.addAttribute("totalItems", notifications.getTotalElements());
        
        return "notifications/list";
    }
    
    @PostMapping("/{id}/read")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> markAsRead(@PathVariable Long id, Principal principal) {
        User user = userService.findByEmail(principal.getName());
        notificationService.markAsRead(id, user.getId());
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("unreadCount", notificationService.countUnread(user.getId(), user.getRole().name()));
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/read-all")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> markAllAsRead(Principal principal) {
        User user = userService.findByEmail(principal.getName());
        notificationService.markAllAsReadForUser(user.getId(), user.getRole().name());
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("unreadCount", 0);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/unread/count")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getUnreadCount(Principal principal) {
        User user = userService.findByEmail(principal.getName());
        long count = notificationService.countUnread(user.getId(), user.getRole().name());
        
        Map<String, Object> response = new HashMap<>();
        response.put("unreadCount", count);
        return ResponseEntity.ok(response);
    }
}
