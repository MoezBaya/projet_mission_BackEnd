package com.example.projet_mission.vehicule.application.command;

import com.example.projet_mission.vehicule.domain.model.MarqueVehicule;
import com.example.projet_mission.vehicule.domain.model.ModeleVehicule;

/** Données descriptives d'un véhicule, utilisées à la création comme à la modification. */
public record VehiculeCommand(
        String immatriculation,
        MarqueVehicule marque,
        ModeleVehicule modele,
        int capacite,
        long kilometrage
) {}
