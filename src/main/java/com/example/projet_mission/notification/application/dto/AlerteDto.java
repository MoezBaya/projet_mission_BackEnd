package com.example.projet_mission.notification.application.dto;

import java.time.LocalDate;

import com.example.projet_mission.notification.domain.model.TypeNotification;
import com.example.projet_mission.shared.domain.event.Gravite;

/**
 * Alerte d'échéance calculée en direct (document, permis, entretien, papier manquant).
 * Indépendante de l'état lu / non lu des notifications.
 */
public record AlerteDto(
        String cle,
        String categorie,
        Gravite gravite,
        String niveau,
        String titre,
        String message,
        Long vehiculeId,
        String immatriculation,
        Long chauffeurId,
        Long utilisateurId,
        LocalDate echeance,
        Long joursRestants,
        TypeNotification typeNotification
) {}
