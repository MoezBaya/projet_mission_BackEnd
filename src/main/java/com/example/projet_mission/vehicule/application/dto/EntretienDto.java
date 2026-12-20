package com.example.projet_mission.vehicule.application.dto;

import java.time.LocalDate;

import com.example.projet_mission.vehicule.domain.model.Entretien;
import com.example.projet_mission.vehicule.domain.model.TypeEntretien;

public record EntretienDto(
        Long id,
        Long vehiculeId,
        TypeEntretien type,
        String libelleType,
        String description,
        LocalDate dateEntretien,
        long kilometrage,
        String garage,
        String facture
) {
    public static EntretienDto from(Entretien e) {
        return new EntretienDto(
                e.getId(),
                e.getVehiculeId(),
                e.getType(),
                e.getType().getLibelle(),
                e.getDescription(),
                e.getDateEntretien(),
                e.getKilometrage(),
                e.getGarage(),
                e.getFacture());
    }
}
