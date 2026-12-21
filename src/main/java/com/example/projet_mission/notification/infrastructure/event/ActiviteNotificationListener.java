package com.example.projet_mission.notification.infrastructure.event;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.example.projet_mission.identity.infrastructure.security.CustomUserDetails;
import com.example.projet_mission.notification.application.NotificationPublisher;
import com.example.projet_mission.notification.domain.model.TypeNotification;
import com.example.projet_mission.shared.domain.event.ActiviteEvenement;

/**
 * Transforme chaque événement d'activité (ajout, modification, suppression)
 * en notification pour le personnel, une fois l'action validée en base.
 * L'auteur de l'action n'est pas notifié de sa propre action.
 */
@Component
public class ActiviteNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(ActiviteNotificationListener.class);

    private final NotificationPublisher publisher;

    public ActiviteNotificationListener(NotificationPublisher publisher) {
        this.publisher = publisher;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void surActivite(ActiviteEvenement evenement) {
        try {
            TypeNotification type = TypeNotification.valueOf(evenement.code());

            Long auteurId = null;
            String message = evenement.message();
            Authentication authentification = SecurityContextHolder.getContext().getAuthentication();
            if (authentification != null && authentification.getPrincipal() instanceof CustomUserDetails utilisateur) {
                auteurId = utilisateur.getUtilisateurId();
                message = message + " — par " + utilisateur.getEmail();
            }

            publisher.notifierPersonnel(type, evenement.gravite(), message,
                    evenement.referenceType(), evenement.referenceId(), null, auteurId, List.of());
        } catch (RuntimeException e) {
            log.warn("Notification d'activité impossible ({}) : {}", evenement.code(), e.toString());
        }
    }
}
