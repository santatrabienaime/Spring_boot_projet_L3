package com.catechese.service;

import com.catechese.model.CourseSchedule;
import com.catechese.repository.CourseScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class CourseScheduleService {
    
    @Autowired
    private CourseScheduleRepository scheduleRepository;
    
    @Autowired
    private CommunicationService communicationService;
    
    @Transactional
    public CourseSchedule save(CourseSchedule schedule) {
        boolean isNew = schedule.getId() == null;
        CourseSchedule saved = scheduleRepository.save(schedule);
        
        if (isNew) {
            // Envoyer une notification aux parents
            communicationService.sendClassReminder(
                saved.getClasse().getIdC(),
                saved.getTitle(),
                saved.getDate().toString(),
                saved.getStartTime() != null ? saved.getStartTime().toString() : "",
                saved.getLocation()
            );
        }
        
        return saved;
    }
    
    public List<CourseSchedule> getByClasse(Integer classeId) {
        return scheduleRepository.findByClasseIdCOrderByDateAsc(classeId);
    }
    
    public List<CourseSchedule> getUpcoming(LocalDate from, int limit) {
        return scheduleRepository.findTopNByDateAfterOrderByDateAsc(from, limit);
    }
    
    public List<CourseSchedule> getByDateRange(LocalDate start, LocalDate end) {
        return scheduleRepository.findByDateBetweenOrderByDateAsc(start, end);
    }
    
    @Transactional
    public void cancelSchedule(Long id) {
        scheduleRepository.findById(id).ifPresent(schedule -> {
            schedule.setCancelled(true);
            scheduleRepository.save(schedule);
            
            // Notification d'annulation
            communicationService.sendSmsToClasse(
                schedule.getClasse().getIdC(),
                "ANNULATION: Le cours '" + schedule.getTitle() + "' du " + schedule.getDate() + " est annulé."
            );
        });
    }
    
    public boolean hasConflict(Integer classeId, LocalDate date, 
                                java.time.LocalTime startTime, java.time.LocalTime endTime) {
        return scheduleRepository.hasConflict(classeId, date, startTime, endTime);
    }
    
    @Transactional
    public void cleanupOldSchedules() {
        scheduleRepository.deleteByDateBefore(LocalDate.now().minusMonths(6));
    }
}
