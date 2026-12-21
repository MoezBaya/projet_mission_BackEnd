package com.example.projet_mission.vehicule.application.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.projet_mission.vehicule.domain.model.Entretien;
import com.example.projet_mission.vehicule.domain.model.TypeEntretien;

public record EntretienDto(
        Long id,
        TypeEntretien type,
        String libelleType,
        String description,
        LocalDate dateEntretien,
        long kilometrage,
        String garage,
        String facture,
        BigDecimal montant,
        String numeroFacture,
        LocalDate prochaineEcheance
) {
    public static EntretienDto from(Entretien e) {
        return new EntretienDto(
                e.getId(),
                e.getType(),
                e.getType().getLibelle(),
                e.getDescription(),
                e.getDateEntretien(),
                e.getKilometrage(),
                e.getGarage(),
                e.getFacture(),
                e.getMontant(),
                e.getNumeroFacture(),
                e.prochaineEcheance());
    }
}
