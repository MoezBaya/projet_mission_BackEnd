package com.example.projet_mission.chauffeur.application.dto;

import java.time.LocalDate;

import com.example.projet_mission.chauffeur.domain.model.Chauffeur;

/**
 * DTO de sortie du service.
 * Contient les champs calculés (permisValide, permisExpireBientot).
 */
public record ChauffeurDto(
        Long id,
        String nom,
        String prenom,
        String cin,
        String email,
        String telephone,
        String numeroPermis,
        LocalDate dateExpirationPermis,
        boolean permisValide,
        boolean permisExpireBientot
) {
    public static ChauffeurDto from(Chauffeur c) {
        return new ChauffeurDto(
                c.getId(),
                c.getNom(),
                c.getPrenom(),
                c.getCin(),
                c.getEmail(),
                c.getTelephone(),
                c.getNumeroPermis(),
                c.getDateExpirationPermis(),
                c.estPermisValide(),
                c.permisExpireBientot(30));
    }
}
