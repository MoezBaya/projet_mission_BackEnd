package com.example.projet_mission.notification.application;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.projet_mission.chauffeur.domain.model.Chauffeur;
import com.example.projet_mission.chauffeur.domain.port.ChauffeurRepository;
import com.example.projet_mission.notification.application.command.CreerNotificationCommand;
import com.example.projet_mission.notification.domain.model.TypeNotification;
import com.example.projet_mission.vehicule.domain.model.Document;
import com.example.projet_mission.vehicule.domain.model.Vehicule;
import com.example.projet_mission.vehicule.domain.port.VehiculeRepository;

@Component
public class NotificationScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificationScheduler.class);

    private final NotificationService notificationService;
    private final ChauffeurRepository chauffeurRepository;
    private final VehiculeRepository vehiculeRepository;

    public NotificationScheduler(NotificationService notificationService,
                                 ChauffeurRepository chauffeurRepository,
                                 VehiculeRepository vehiculeRepository) {
        this.notificationService = notificationService;
        this.chauffeurRepository = chauffeurRepository;
        this.vehiculeRepository = vehiculeRepository;
    }

    /**
     * Vérifie les expirations chaque jour à 02h00.
     */
    @Scheduled(cron = "0 0 2 * * *")
    public void verifierExpirations() {
        verifierPermisChauffeurs();
        verifierDocumentsVehicules();
    }

    private void verifierPermisChauffeurs() {
        List<Chauffeur> chauffeurs = chauffeurRepository.findAll();
        for (Chauffeur c : chauffeurs) {
            if (c.permisExpireBientot(30) && !c.permisValide()) {
                // Permis déjà expiré
                creerNotification(c.getUtilisateurId(), TypeNotification.PERMIS_EXPIRE,
                        "Le permis de " + c.getNumeroPermis() + " est expiré");
            } else if (c.permisExpireBientot(30)) {
                creerNotification(c.getUtilisateurId(), TypeNotification.PERMIS_EXPIRE_BIENTOT,
                        "Le permis " + c.getNumeroPermis() + " expire le " + c.getDateExpirationPermis());
            }
        }
    }

    private void verifierDocumentsVehicules() {
        List<Vehicule> vehicules = vehiculeRepository.findAll();
        for (Vehicule v : vehicules) {
            for (Document d : v.getDocuments()) {
                if (d.estExpire()) {
                    creerNotification(null, TypeNotification.DOCUMENT_VEHICULE_EXPIRE,
                            "Le document " + d.getType() + " du véhicule " + v.getImmatriculation() + " est expiré");
                } else if (d.expireBientot(30)) {
                    creerNotification(null, TypeNotification.DOCUMENT_VEHICULE_EXPIRE_BIENTOT,
                            "Le document " + d.getType() + " du véhicule " + v.getImmatriculation()
                                    + " expire le " + d.getDateExpiration());
                }
            }
        }
    }

    private void creerNotification(Long destinataireId, TypeNotification type, String message) {
        if (destinataireId == null) {
            log.warn("Notification sans destinataire : {}", message);
            return;
        }
        notificationService.creer(new CreerNotificationCommand(destinataireId, type, message));
    }
}
