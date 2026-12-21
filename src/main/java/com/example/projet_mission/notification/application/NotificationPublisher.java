package com.example.projet_mission.notification.application;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.example.projet_mission.identity.domain.model.Role;
import com.example.projet_mission.identity.domain.model.Utilisateur;
import com.example.projet_mission.identity.domain.port.UtilisateurRepository;
import com.example.projet_mission.notification.domain.model.Notification;
import com.example.projet_mission.notification.domain.model.TypeNotification;
import com.example.projet_mission.notification.domain.port.NotificationRepository;
import com.example.projet_mission.shared.domain.event.Gravite;

/**
 * Crée les notifications destinées au personnel (directeur, directeur logistique,
 * chef de parc). Chaque appel est une transaction à part : un échec de
 * notification ne doit jamais annuler l'action métier qui l'a provoquée.
 */
@Service
public class NotificationPublisher {

    private final NotificationRepository repository;
    private final UtilisateurRepository utilisateurRepository;

    public NotificationPublisher(NotificationRepository repository,
                                 UtilisateurRepository utilisateurRepository) {
        this.repository = repository;
        this.utilisateurRepository = utilisateurRepository;
    }

    /**
     * @param cleDedup       si non null, la notification n'est créée qu'une fois par destinataire
     * @param exclureId      utilisateur à ne pas notifier (l'auteur de l'action), peut être null
     * @param destinatairesEnPlus utilisateurs supplémentaires hors personnel (ex. le chauffeur concerné)
     * @return nombre de notifications créées
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public int notifierPersonnel(TypeNotification type, Gravite gravite, String message,
                                 String referenceType, Long referenceId, String cleDedup,
                                 Long exclureId, Collection<Long> destinatairesEnPlus) {
        Set<Long> destinataires = new LinkedHashSet<>();
        for (Utilisateur u : utilisateurRepository.findAllByRoleNot(Role.CHAUFFEUR)) {
            destinataires.add(u.getId());
        }
        if (destinatairesEnPlus != null) {
            destinataires.addAll(destinatairesEnPlus);
        }
        if (exclureId != null) {
            destinataires.remove(exclureId);
        }

        int creees = 0;
        for (Long destinataireId : destinataires) {
            if (destinataireId == null) continue;
            if (cleDedup != null && repository.existsByDestinataireIdAndCleDedup(destinataireId, cleDedup)) {
                continue;
            }
            repository.save(new Notification(destinataireId, type, message, gravite,
                    referenceType, referenceId, cleDedup));
            creees++;
        }
        return creees;
    }
}
