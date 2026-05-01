// RealTimePresenceController.java (version simplifiée utilisant PresenceService)
package com.catechese.controller;

import com.catechese.model.Presence;
import com.catechese.model.PresenceStatus;
import com.catechese.service.PresenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/presence/realtime")
public class RealTimePresenceController {
    
    @Autowired
    private PresenceService presenceService;
    
    @GetMapping
    public String showRealTimePresence(@RequestParam(required = false) Integer classeId,
                                        @RequestParam(required = false) LocalDate date,
                                        Model model) {
        if (date == null) date = LocalDate.now();
        
        model.addAttribute("date", date);
        model.addAttribute("classeId", classeId);
        model.addAttribute("summary", presenceService.getPresenceStatsForDate(date, classeId));
        
        return "admin/presence/realtime";
    }
    
    @PostMapping("/api/mark")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> markPresence(@RequestBody Map<String, Object> payload,
                                                             Principal principal) {
        Integer etudiantId = (Integer) payload.get("etudiantId");
        String dateStr = (String) payload.get("date");
        String statusStr = (String) payload.get("status");
        String motif = (String) payload.get("motif");
        
        LocalDate date = dateStr != null ? LocalDate.parse(dateStr) : LocalDate.now();
        PresenceStatus status = PresenceStatus.valueOf(statusStr);
        
        Presence presence = presenceService.markPresence(etudiantId, date, status, motif, principal.getName());
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Présence enregistrée");
        response.put("presence", presence);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/api/bulk")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> markBulkPresence(@RequestBody Map<String, Object> payload,
                                                                 Principal principal) {
        @SuppressWarnings("unchecked")
        List<Integer> etudiantIds = (List<Integer>) payload.get("etudiantIds");
        String dateStr = (String) payload.get("date");
        String statusStr = (String) payload.get("status");
        
        LocalDate date = dateStr != null ? LocalDate.parse(dateStr) : LocalDate.now();
        PresenceStatus status = PresenceStatus.valueOf(statusStr);
        
        presenceService.markBulkPresence(etudiantIds, date, status, principal.getName());
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Présences enregistrées");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/api/summary")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getSummary(@RequestParam(required = false) Integer classeId,
                                                           @RequestParam(required = false) LocalDate date) {
        if (date == null) date = LocalDate.now();
        PresenceService.PresenceStats stats = presenceService.getPresenceStatsForDate(date, classeId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("total", stats.getTotal());
        response.put("present", stats.getPresent());
        response.put("absent", stats.getAbsent());
        response.put("retard", stats.getRetard());
        response.put("excuse", stats.getExcuse());
        response.put("presenceRate", stats.getPresenceRate());
        
        return ResponseEntity.ok(response);
    }
}
