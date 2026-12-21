package com.example.projet_mission.vehicule.infrastructure.web.dto;

import java.time.LocalDate;

import com.example.projet_mission.vehicule.application.dto.DocumentDto;

public record DocumentResponse(
        Long id,
        String type,
        String libelleType,
        String numero,
        LocalDate dateEmission,
        LocalDate dateExpiration,
        String fichier,
        String organisme,
        boolean expire,
        boolean expireBientot,
        Long joursRestants,
        String niveauAlerte
) {
    public static DocumentResponse from(DocumentDto d) {
        return new DocumentResponse(
                d.id(),
                d.type().name(),
                d.libelleType(),
                d.numero(),
                d.dateEmission(),
                d.dateExpiration(),
                d.fichier(),
                d.organisme(),
                d.expire(),
                d.expireBientot(),
                d.joursRestants(),
                d.niveauAlerte().name());
    }
}
