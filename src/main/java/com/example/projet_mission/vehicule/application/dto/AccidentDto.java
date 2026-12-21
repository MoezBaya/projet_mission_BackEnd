package com.example.projet_mission.vehicule.application.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.projet_mission.vehicule.domain.model.Accident;
import com.example.projet_mission.vehicule.domain.model.TypeAccident;

public record AccidentDto(
        Long id,
        TypeAccident type,
        String libelleType,
        String description,
        LocalDate dateAccident,
        String lieu,
        String constat,
        boolean responsable,
        String numeroDossier,
        String rapport,
        String assureur,
        BigDecimal montantDommages
) {
    public static AccidentDto from(Accident a) {
        return new AccidentDto(
                a.getId(),
                a.getType(),
                a.getType().getLibelle(),
                a.getDescription(),
                a.getDateAccident(),
                a.getLieu(),
                a.getConstat(),
                a.isResponsable(),
                a.getNumeroDossier(),
                a.getRapport(),
                a.getAssureur(),
                a.getMontantDommages());
    }
}
