package com.example.projet_mission.chauffeur.infrastructure.web.dto;

import java.time.LocalDate;

import com.example.projet_mission.chauffeur.application.dto.ChauffeurDto;

/**
 * Réponse HTTP pour un chauffeur (liste et détail).
 *
 * <p>Projection du DTO application : aucune logique ici.
 * Le contrôleur expose ce DTO tel quel.</p>
 */
public record ChauffeurResponse(
        Long id,
        Long utilisateurId,
        String nom,
        String prenom,
        String email,
        String telephone,
        String numeroPermis,
        String categoriePermis,
        LocalDate dateExpirationPermis,
        boolean disponible,
        boolean permisValide,
        boolean permisExpireBientot,
        long joursRestantsPermis
) {
    public static ChauffeurResponse from(ChauffeurDto dto) {
        return new ChauffeurResponse(
                dto.id(),
                dto.utilisateurId(),
                dto.nom(),
                dto.prenom(),
                dto.email(),
                dto.telephone(),
                dto.numeroPermis(),
                dto.categoriePermis(),
                dto.dateExpirationPermis(),
                dto.disponible(),
                dto.permisValide(),
                dto.permisExpireBientot(),
                dto.joursRestantsPermis());
    }
}