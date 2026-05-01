// PresenceService.java - Version corrigée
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
import java.util.List;
import java.util.Optional;

@Service
public class PresenceService {

    @Autowired
    private PresenceRepository presenceRepository;

    @Autowired
    private EtudiantService etudiantService;

    @Autowired
    private NotificationService notificationService;

    @Transactional
    public Presence markPresence(Integer etudiantId, LocalDate date, PresenceStatus status, 
                                  String motif, String username) {
        Optional<Etudiant> etudiantOpt = etudiantService.findById(etudiantId);
        if (etudiantOpt.isEmpty()) {
            throw new IllegalArgumentException("Étudiant non trouvé avec l'ID: " + etudiantId);
        }
        
        Etudiant etudiant = etudiantOpt.get();
        
        Optional<Presence> existingPresence = presenceRepository.findByEtudiantAndDatePresence(etudiant, date);
        
        Presence presence;
        if (existingPresence.isPresent()) {
            presence = existingPresence.get();
            presence.setStatus(status);
            presence.setMotif(motif);
            presence.setDerniereModification(LocalDateTime.now());
        } else {
            presence = new Presence();
            presence.setEtudiant(etudiant);
            presence.setDatePresence(date);
            presence.setStatus(status);
            presence.setMotif(motif);
            presence.setDateSaisie(LocalDateTime.now());
        }
        
        presence.setSaisiPar(username);
        
        if (status == PresenceStatus.PRESENT || status == PresenceStatus.RETARD) {
            presence.setHeureArrivee(LocalDateTime.now());
        }
        
        Presence saved = presenceRepository.save(presence);
        
        if (status == PresenceStatus.ABSENT && (motif == null || motif.trim().isEmpty())) {
            notificationService.sendToRole(
                "Absence non justifiée",
                "L'étudiant " + etudiant.getNom() + " " + etudiant.getPrenom() + 
                " est absent sans motif le " + date.toString(),
                com.catechese.model.Notification.NotificationType.WARNING,
                com.catechese.model.Role.ADMIN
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

    public Optional<Presence> getPresenceByEtudiantAndDate(Integer etudiantId, LocalDate date) {
        Optional<Etudiant> etudiant = etudiantService.findById(etudiantId);
        if (etudiant.isPresent()) {
            return presenceRepository.findByEtudiantAndDatePresence(etudiant.get(), date);
        }
        return Optional.empty();
    }

    public List<Presence> getPresencesByEtudiant(Integer etudiantId) {
        Optional<Etudiant> etudiant = etudiantService.findById(etudiantId);
        if (etudiant.isPresent()) {
            return presenceRepository.findByEtudiantOrderByDatePresenceDesc(etudiant.get());
        }
        return List.of();
    }

    public List<Presence> getPresencesByClasseAndDateRange(Integer classeId, LocalDate startDate, LocalDate endDate) {
        return presenceRepository.findByDateRangeAndClasse(startDate, endDate, classeId);
    }

    public List<Presence> getPresencesByDate(LocalDate date) {
        return presenceRepository.findByDatePresence(date);
    }

    public List<Presence> getPresencesByClasseAndDate(Integer classeId, LocalDate date) {
        return presenceRepository.findByDateRangeAndClasse(date, date, classeId);
    }

    public double getAttendanceRate(Integer etudiantId, LocalDate startDate, LocalDate endDate) {
        Optional<Etudiant> etudiantOpt = etudiantService.findById(etudiantId);
        if (etudiantOpt.isEmpty()) return 0;
        
        List<Presence> presences = presenceRepository.findByEtudiantAndDatePresenceBetween(
            etudiantOpt.get(), startDate, endDate);
        
        if (presences.isEmpty()) return 0;
        
        long presentCount = presences.stream()
            .filter(p -> p.getStatus() == PresenceStatus.PRESENT || p.getStatus() == PresenceStatus.RETARD)
            .count();
        
        return (presentCount * 100.0) / presences.size();
    }

    public double getClasseAttendanceRate(Integer classeId, LocalDate startDate, LocalDate endDate) {
        List<Presence> presences = presenceRepository.findByDateRangeAndClasse(startDate, endDate, classeId);
        
        if (presences.isEmpty()) return 0;
        
        long presentCount = presences.stream()
            .filter(p -> p.getStatus() == PresenceStatus.PRESENT || p.getStatus() == PresenceStatus.RETARD)
            .count();
        
        return (presentCount * 100.0) / presences.size();
    }

    public PresenceStats getPresenceStatsForDate(LocalDate date, Integer classeId) {
        List<Presence> presences;
        if (classeId != null) {
            presences = presenceRepository.findByDateRangeAndClasse(date, date, classeId);
        } else {
            presences = presenceRepository.findByDatePresence(date);
        }
        
        PresenceStats stats = new PresenceStats();
        stats.setTotal(presences.size());
        stats.setPresent(presences.stream().filter(p -> p.getStatus() == PresenceStatus.PRESENT).count());
        stats.setAbsent(presences.stream().filter(p -> p.getStatus() == PresenceStatus.ABSENT).count());
        stats.setRetard(presences.stream().filter(p -> p.getStatus() == PresenceStatus.RETARD).count());
        stats.setExcuse(presences.stream().filter(p -> p.getStatus() == PresenceStatus.EXCUSE).count());
        
        return stats;
    }

    @Transactional
    public void deletePresence(Long id) {
        presenceRepository.deleteById(id);
    }

    @Transactional
    public void updateAbsenceMotif(Long presenceId, String motif) {
        presenceRepository.findById(presenceId).ifPresent(presence -> {
            presence.setMotif(motif);
            presence.setDerniereModification(LocalDateTime.now());
            presenceRepository.save(presence);
        });
    }

    public static class PresenceStats {
        private long total;
        private long present;
        private long absent;
        private long retard;
        private long excuse;

        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }
        
        public long getPresent() { return present; }
        public void setPresent(long present) { this.present = present; }
        
        public long getAbsent() { return absent; }
        public void setAbsent(long absent) { this.absent = absent; }
        
        public long getRetard() { return retard; }
        public void setRetard(long retard) { this.retard = retard; }
        
        public long getExcuse() { return excuse; }
        public void setExcuse(long excuse) { this.excuse = excuse; }
        
        public double getPresenceRate() {
            return total > 0 ? ((present + retard) * 100.0) / total : 0;
        }
    }
}
