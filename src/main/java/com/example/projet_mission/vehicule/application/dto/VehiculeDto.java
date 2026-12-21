package com.example.projet_mission.vehicule.application.dto;

import java.util.List;

import com.example.projet_mission.vehicule.domain.model.MarqueVehicule;
import com.example.projet_mission.vehicule.domain.model.ModeleVehicule;
import com.example.projet_mission.vehicule.domain.model.StatutVehicule;
import com.example.projet_mission.vehicule.domain.model.Vehicule;

public record VehiculeDto(
        Long id,
        String immatriculation,
        MarqueVehicule marque,
        ModeleVehicule modele,
        int capacite,
        long kilometrage,
        StatutVehicule statut,
        boolean disponible,
        boolean enRegle,
        boolean utilisable,
        List<DocumentDto> documents,
        List<EntretienDto> entretiens,
        List<AccidentDto> accidents
) {
    public static VehiculeDto from(Vehicule v) {
        return new VehiculeDto(
                v.getId(),
                v.getImmatriculation(),
                v.getMarque(),
                v.getModele(),
                v.getCapacite(),
                v.getKilometrage(),
                v.getStatut(),
                v.estDisponible(),
                v.estEnRegle(),
                v.estUtilisable(),
                v.getDocuments().stream().map(DocumentDto::from).toList(),
                v.historiqueEntretiens().stream().map(EntretienDto::from).toList(),
                v.historiqueAccidents().stream().map(AccidentDto::from).toList());
    }
}
