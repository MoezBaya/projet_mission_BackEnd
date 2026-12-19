package com.example.projet_mission.chauffeur.infrastructure.web.dto;

import java.time.LocalDate;

import com.example.projet_mission.chauffeur.application.dto.PermisDataDto;

public record PermisExtractionResponse(
        String nom,
        String prenom,
        String cin,
        String numeroPermis,
        String categoriePermis,
        LocalDate dateExpirationPermis,
        boolean complet,
        String message
) {
    public static PermisExtractionResponse from(PermisDataDto dto) {
        String message = dto.complet()
                ? "Extraction réussie"
                : "Extraction partielle — vérifiez les champs";
        return new PermisExtractionResponse(
                dto.nom(),
                dto.prenom(),
                dto.cin(),
                dto.numeroPermis(),
                dto.categoriePermis(),
                dto.dateExpirationPermis(),
                dto.complet(),
                message);
    }
}
