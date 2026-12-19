package com.example.projet_mission.vehicule.application.command;

public record ModifierVehiculeCommand(
        String marque, String modele, int capacite, long kilometrage
) {}
