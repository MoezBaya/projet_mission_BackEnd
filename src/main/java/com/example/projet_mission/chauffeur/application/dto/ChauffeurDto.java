package com.example.projet_mission.chauffeur.application.dto;

import java.time.LocalDate;

import com.example.projet_mission.chauffeur.domain.model.Chauffeur;

public record ChauffeurDto(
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
    public static ChauffeurDto from(Chauffeur c, String nom, String prenom,
                                    String email, String telephone) {
        return new ChauffeurDto(
                c.getId(),
                c.getUtilisateurId(),
                nom,
                prenom,
                email,
                telephone,
                c.getNumeroPermis(),
                c.getCategoriePermis(),
                c.getDateExpirationPermis(),
                c.isDisponible(),
                c.permisValide(),
                c.permisExpireBientot(30),
                c.joursRestantsPermis());
    }
}
