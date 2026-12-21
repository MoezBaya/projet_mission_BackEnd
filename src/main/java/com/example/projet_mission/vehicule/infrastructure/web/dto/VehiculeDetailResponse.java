package com.example.projet_mission.vehicule.infrastructure.web.dto;

import java.util.List;

import com.example.projet_mission.vehicule.application.dto.AccidentDto;
import com.example.projet_mission.vehicule.application.dto.EntretienDto;
import com.example.projet_mission.vehicule.application.dto.VehiculeDto;
import com.example.projet_mission.vehicule.domain.model.MarqueVehicule;
import com.example.projet_mission.vehicule.domain.model.ModeleVehicule;

public record VehiculeDetailResponse(
        Long id,
        String immatriculation,
        MarqueVehicule marque,
        ModeleVehicule modele,
        int capacite,
        long kilometrage,
        String statut,
        boolean disponible,
        boolean enRegle,
        boolean utilisable,
        List<DocumentResponse> documents,
        List<EntretienDto> entretiens,
        List<AccidentDto> accidents
) {
    public static VehiculeDetailResponse from(VehiculeDto v) {
        return new VehiculeDetailResponse(
                v.id(),
                v.immatriculation(),
                v.marque(),
                v.modele(),
                v.capacite(),
                v.kilometrage(),
                v.statut().name(),
                v.disponible(),
                v.enRegle(),
                v.utilisable(),
                v.documents().stream().map(DocumentResponse::from).toList(),
                v.entretiens(),
                v.accidents());
    }
}
