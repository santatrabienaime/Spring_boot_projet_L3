// AdvancedAnalyticsController.java
package com.catechese.controller;

import com.catechese.service.DashboardAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

@Controller
@RequestMapping("/admin/analytics")
public class AdvancedAnalyticsController {
    
    @Autowired
    private DashboardAnalyticsService analyticsService;
    
    @GetMapping
    @Transactional(readOnly = true)
    public String showAnalytics(Model model) {
        model.addAttribute("stats", analyticsService.getAdvancedStats());
        return "admin/analytics/dashboard";
    }
    
    @GetMapping("/api/stats")
    @ResponseBody
    @Transactional(readOnly = true)
    public Map<String, Object> getStats() {
        return analyticsService.getAdvancedStats();
    }
}
