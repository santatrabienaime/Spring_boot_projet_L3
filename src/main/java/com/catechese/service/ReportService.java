package com.catechese.service;

import com.catechese.model.CustomReport;
import com.catechese.repository.CustomReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ReportService {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Autowired
    private CustomReportRepository reportRepository;
    
    public List<Map<String, Object>> executeReport(CustomReport report, Map<String, Object> params) {
        String query = replaceParameters(report.getQuery(), params);
        return jdbcTemplate.queryForList(query);
    }
    
    public CustomReport saveReport(CustomReport report) {
        return reportRepository.save(report);
    }
    
    public List<CustomReport> getUserReports(String username) {
        return reportRepository.findByCreatedByOrIsPublicTrue(username);
    }
    
    public void deleteReport(Long id) {
        reportRepository.deleteById(id);
    }
    
    private String replaceParameters(String query, Map<String, Object> params) {
        String result = query;
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            result = result.replace(":" + entry.getKey(), entry.getValue().toString());
        }
        return result;
    }
}
