package com.example.projet_mission.vehicule.application.command;

import java.time.LocalDate;

import com.example.projet_mission.vehicule.domain.model.TypeEntretien;

import jakarta.validation.constraints.*;

public record EntretienCommand(
        @NotNull Long vehiculeId,
        @NotNull TypeEntretien type,
        @NotBlank @Size(max = 500) String description,
        @NotNull LocalDate dateEntretien,
        @Min(0) long kilometrage,
        @Size(max = 100) String garage,
        @Size(max = 500) String facture
) {}
