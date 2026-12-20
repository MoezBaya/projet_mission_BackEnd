package com.example.projet_mission.vehicule.application.command;

import java.time.LocalDate;

import com.example.projet_mission.vehicule.domain.model.TypeAccident;

import jakarta.validation.constraints.*;

public record AccidentCommand(
        @NotNull Long vehiculeId,
        @NotNull TypeAccident type,
        @NotBlank @Size(max = 500) String description,
        @NotNull LocalDate dateAccident,
        @NotBlank @Size(max = 200) String lieu,
        @Size(max = 500) String constat,
        boolean responsable,
        @Size(max = 50) String numeroDossier,
        @Size(max = 500) String rapport
) {}
