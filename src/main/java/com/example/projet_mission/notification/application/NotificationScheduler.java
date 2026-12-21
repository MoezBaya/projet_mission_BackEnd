package com.example.projet_mission.notification.application;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.projet_mission.notification.application.dto.AlerteDto;

/**
 * Transforme les alertes d'échéance en notifications. La clé de déduplication
 * de chaque alerte garantit qu'un palier (J-30, J-15, J-7, expiré) n'est notifié
 * qu'une fois par destinataire, même si la vérification tourne tous les jours.
 */
@Component
public class NotificationScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificationScheduler.class);

    private final AlerteService alerteService;
    private final NotificationPublisher publisher;
    private final boolean verifierAuDemarrage;

    public NotificationScheduler(AlerteService alerteService,
                                 NotificationPublisher publisher,
                                 @Value("${app.notification.verifier-au-demarrage:true}") boolean verifierAuDemarrage) {
        this.alerteService = alerteService;
        this.publisher = publisher;
        this.verifierAuDemarrage = verifierAuDemarrage;
    }

    @Scheduled(cron = "${app.notification.expiration-cron:0 0 7 * * *}")
    public void verifierExpirations() {
        try {
            int creees = 0;
            for (AlerteDto a : alerteService.lister()) {
                List<Long> chauffeur = a.utilisateurId() != null ? List.of(a.utilisateurId()) : List.of();
                creees += publisher.notifierPersonnel(
                        a.typeNotification(), a.gravite(), a.message(),
                        a.vehiculeId() != null ? "VEHICULE" : "CHAUFFEUR",
                        a.vehiculeId() != null ? a.vehiculeId() : a.chauffeurId(),
                        a.cle(), null, chauffeur);
            }
            log.info("Vérification des échéances terminée : {} notification(s) créée(s)", creees);
        } catch (RuntimeException e) {
            log.error("Vérification des échéances en échec", e);
        }
    }

    /** Les alertes existent dès le démarrage, sans attendre la prochaine exécution planifiée. */
    @EventListener(ApplicationReadyEvent.class)
    public void verifierAuDemarrage() {
        if (verifierAuDemarrage) {
            verifierExpirations();
        }
    }
}
