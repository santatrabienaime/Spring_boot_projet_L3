package com.catechese.service;

import com.catechese.model.Etudiant;
import com.catechese.model.Presence;
import com.catechese.model.PresenceStatus;
import com.catechese.repository.PresenceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RealTimePresenceService {
    
    @Autowired
    private PresenceRepository presenceRepository;
    
    @Autowired
    private EtudiantService etudiantService;
    
    @Autowired
    private NotificationService notificationService;
    
    @Transactional
    public Presence markPresence(Integer etudiantId, LocalDate date, PresenceStatus status, 
                                  String motif, String username) {
        Etudiant etudiant = etudiantService.findById(etudiantId)
            .orElseThrow(() -> new IllegalArgumentException("Étudiant non trouvé"));
        
        Presence presence = presenceRepository.findByEtudiantAndDatePresence(etudiant, date)
            .orElse(new Presence());
        
        presence.setEtudiant(etudiant);
        presence.setDatePresence(date);
        presence.setStatus(status);
        presence.setMotif(motif);
        presence.setHeureArrivee(status == PresenceStatus.PRESENT || status == PresenceStatus.RETARD ? 
            LocalDateTime.now() : presence.getHeureArrivee());
        presence.setSaisiPar(username);
        
        if (presence.getId() == null) {
            presence.setDateSaisie(LocalDateTime.now());
        } else {
            presence.setDerniereModification(LocalDateTime.now());
        }
        
        Presence saved = presenceRepository.save(presence);
        
        // Notification pour absence non justifiée
        if (status == PresenceStatus.ABSENT && (motif == null || motif.isEmpty())) {
            notificationService.sendToUser(
                "Absence non justifiée",
                "L'étudiant " + etudiant.getNom() + " " + etudiant.getPrenom() + 
                " est absent sans motif le " + date.toString(),
                com.catechese.model.Notification.NotificationType.WARNING,
                null
            );
        }
        
        return saved;
    }
    
    @Transactional
    public void markBulkPresence(List<Integer> etudiantIds, LocalDate date, 
                                  PresenceStatus status, String username) {
        for (Integer id : etudiantIds) {
            markPresence(id, date, status, null, username);
        }
    }
    
    public Map<String, Object> getTodaySummary(Integer classeId) {
        Map<String, Object> summary = new HashMap<>();
        LocalDate today = LocalDate.now();
        
        List<Presence> presences;
        if (classeId != null) {
            presences = presenceRepository.findByDateRangeAndClasse(today, today, classeId);
        } else {
            presences = presenceRepository.findByDatePresence(today);
        }
        
        long total = presences.size();
        long present = presences.stream().filter(p -> p.getStatus() == PresenceStatus.PRESENT).count();
        long absent = presences.stream().filter(p -> p.getStatus() == PresenceStatus.ABSENT).count();
        long retard = presences.stream().filter(p -> p.getStatus() == PresenceStatus.RETARD).count();
        long excuse = presences.stream().filter(p -> p.getStatus() == PresenceStatus.EXCUSE).count();
        
        summary.put("total", total);
        summary.put("present", present);
        summary.put("absent", absent);
        summary.put("retard", retard);
        summary.put("excuse", excuse);
        summary.put("presenceRate", total > 0 ? (present + retard) * 100.0 / total : 0);
        
        return summary;
    }
    
    public Map<Etudiant, Presence> getPresenceForDate(LocalDate date, Integer classeId) {
        List<Presence> presences;
        if (classeId != null) {
            presences = presenceRepository.findByDateRangeAndClasse(date, date, classeId);
        } else {
            presences = presenceRepository.findByDatePresence(date);
        }
        
        return presences.stream().collect(Collectors.toMap(Presence::getEtudiant, p -> p));
    }
}
