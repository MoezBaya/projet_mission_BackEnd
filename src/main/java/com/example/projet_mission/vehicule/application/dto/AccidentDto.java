package com.example.projet_mission.vehicule.application.dto;

import java.time.LocalDate;

import com.example.projet_mission.vehicule.domain.model.Accident;
import com.example.projet_mission.vehicule.domain.model.TypeAccident;

public record AccidentDto(
        Long id,
        Long vehiculeId,
        TypeAccident type,
        String libelleType,
        String description,
        LocalDate dateAccident,
        String lieu,
        String constat,
        boolean responsable,
        String numeroDossier,
        String rapport
) {
    public static AccidentDto from(Accident a) {
        return new AccidentDto(
                a.getId(),
                a.getVehiculeId(),
                a.getType(),
                a.getType().getLibelle(),
                a.getDescription(),
                a.getDateAccident(),
                a.getLieu(),
                a.getConstat(),
                a.isResponsable(),
                a.getNumeroDossier(),
                a.getRapport());
    }
}
