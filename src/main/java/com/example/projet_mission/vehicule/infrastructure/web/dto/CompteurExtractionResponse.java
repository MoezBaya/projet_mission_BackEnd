package com.example.projet_mission.vehicule.infrastructure.web.dto;

import com.example.projet_mission.vehicule.application.dto.CompteurDataDto;

public record CompteurExtractionResponse(
        Long kilometrage,
        double confiance,
        boolean complet,
        String message
) {
    public static CompteurExtractionResponse from(CompteurDataDto dto) {
        return new CompteurExtractionResponse(
                dto.kilometrage(),
                dto.confiance(),
                dto.complet(),
                dto.message());
    }
}
