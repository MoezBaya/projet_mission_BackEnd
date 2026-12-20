package com.example.projet_mission.notification.application;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.projet_mission.chauffeur.domain.model.Chauffeur;
import com.example.projet_mission.chauffeur.domain.port.ChauffeurRepository;
import com.example.projet_mission.notification.domain.model.TypeNotification;
import com.example.projet_mission.notification.domain.port.NotificationRepository;
import com.example.projet_mission.notification.domain.model.Notification;
import com.example.projet_mission.vehicule.domain.model.Document;
import com.example.projet_mission.vehicule.domain.model.Vehicule;
import com.example.projet_mission.vehicule.domain.port.VehiculeRepository;

@Component
public class NotificationScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificationScheduler.class);

    private final NotificationRepository notificationRepository;
    private final ChauffeurRepository chauffeurRepository;
    private final VehiculeRepository vehiculeRepository;

    public NotificationScheduler(NotificationRepository notificationRepository,
                                 ChauffeurRepository chauffeurRepository,
                                 VehiculeRepository vehiculeRepository) {
        this.notificationRepository = notificationRepository;
        this.chauffeurRepository = chauffeurRepository;
        this.vehiculeRepository = vehiculeRepository;
    }


    @Scheduled(cron = "0 0 2 * * *")
    public void verifierExpirations() {
        LocalDate aujourdHui = LocalDate.now();

        verifierPermisChauffeurs(aujourdHui);
        verifierDocumentsVehicules(aujourdHui);
    }

    private void verifierPermisChauffeurs(LocalDate aujourdHui) {
        List<Chauffeur> chauffeurs = chauffeurRepository.findAll(Pageable.unpaged()).getContent();
        for (Chauffeur c : chauffeurs) {
            if (c.permisValide() && c.permisExpireBientot(30)) {
                creerNotification(
                        c.getUtilisateurId(),
                        TypeNotification.PERMIS_EXPIRE_BIENTOT,
                        "Le permis " + c.getNumeroPermis()
                                + " expire le " + c.getDateExpirationPermis());
            } else if (!c.permisValide()) {
                creerNotification(
                        c.getUtilisateurId(),
                        TypeNotification.PERMIS_EXPIRE,
                        "Le permis " + c.getNumeroPermis() + " est expiré");
            }
        }
    }

    private void verifierDocumentsVehicules(LocalDate aujourdHui) {
        List<Vehicule> vehicules = vehiculeRepository.findAll();
        for (Vehicule v : vehicules) {
            for (Document d : v.getDocuments()) {
                if (d.estExpire()) {
                    creerNotification(
                            null,
                            TypeNotification.DOCUMENT_VEHICULE_EXPIRE,
                            "Le document " + d.getType()
                                    + " du véhicule " + v.getImmatriculation() + " est expiré");
                } else if (d.expireBientot(30)) {
                    creerNotification(
                            null,
                            TypeNotification.DOCUMENT_VEHICULE_EXPIRE_BIENTOT,
                            "Le document " + d.getType()
                                    + " du véhicule " + v.getImmatriculation()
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
        // Vérifier si une notification identique existe déjà (non lue)
        List<Notification> existantes = notificationRepository
                .findByDestinataireIdAndLueFalse(destinataireId);
        boolean dejaPresente = existantes.stream()
                .anyMatch(n -> n.getType() == type && n.getMessage().equals(message));
        if (dejaPresente) {
            log.debug("Notification déjà présente : {}", message);
            return;
        }

        Notification notification = new Notification(destinataireId, type, message);
        notificationRepository.save(notification);
    }
}
