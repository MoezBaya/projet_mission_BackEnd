package com.example.projet_mission.vehicule.application.command;

import java.time.LocalDate;

import com.example.projet_mission.vehicule.domain.model.TypeDocument;

public record DocumentCommand(
        Long vehiculeId,
        TypeDocument type,
        String numero,
        LocalDate dateEmission,
        LocalDate dateExpiration,
        String fichier
) {}
