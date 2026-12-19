package com.example.projet_mission.chauffeur.application.dto;

import java.time.LocalDate;

import com.example.projet_mission.chauffeur.domain.model.PermisData;

public record PermisDataDto(
        String nom,
        String prenom,
        String cin,
        String numeroPermis,
        String categoriePermis,
        LocalDate dateExpirationPermis,
        boolean complet
) {
    public static PermisDataDto from(PermisData d) {
        return new PermisDataDto(
                d.getNom(),
                d.getPrenom(),
                d.getCin(),
                d.getNumeroPermis(),
                d.getCategoriePermis(),
                d.getDateExpirationPermis(),
                d.estComplet());
    }
}
