package com.example.projet_mission.shared.domain.event;

/**
 * Événement publié par les modules métier à chaque ajout, modification ou
 * suppression importante. Le module notification l'écoute pour prévenir le
 * personnel, sans que les modules métier le connaissent.
 *
 * @param code           nom d'un TypeNotification
 * @param referenceType  type de l'objet concerné (VEHICULE, CHAUFFEUR...)
 * @param referenceId    identifiant de l'objet concerné
 */
public record ActiviteEvenement(
        String code,
        Gravite gravite,
        String message,
        String referenceType,
        Long referenceId
) {}
