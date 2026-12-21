package com.example.projet_mission.vehicule.application.command;

import java.time.LocalDate;

import com.example.projet_mission.vehicule.domain.model.TypeDocument;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DocumentCommand(
        @NotNull TypeDocument type,
        @Size(max = 100) String numero,
        @NotNull LocalDate dateEmission,
        LocalDate dateExpiration,
        @Size(max = 500) String fichier,
        @Size(max = 100) String organisme
) {}
