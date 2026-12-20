package com.example.projet_mission.vehicule.infrastructure.web.dto;

import com.example.projet_mission.vehicule.application.dto.VehiculeDto;

public record VehiculeResponse(
        Long id,
        String immatriculation,
        String marque,
        String modele,
        int capacite,
        long kilometrage,
        String statut
) {
    public static VehiculeResponse from(VehiculeDto v) {
        return new VehiculeResponse(
                v.id(),
                v.immatriculation(),
                v.marque().name(),
                v.modele().name(),
                v.capacite(),
                v.kilometrage(),
                v.statut().name());
    }
}
