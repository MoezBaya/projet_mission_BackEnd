package com.example.projet_mission.vehicule.application.command;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.projet_mission.vehicule.domain.model.TypeAccident;

import jakarta.validation.constraints.*;

public record AccidentCommand(
        @NotNull TypeAccident type,
        @NotBlank @Size(max = 500) String description,
        @NotNull @PastOrPresent LocalDate dateAccident,
        @NotBlank @Size(max = 200) String lieu,
        @Size(max = 500) String constat,
        boolean responsable,
        @Size(max = 50) String numeroDossier,
        @Size(max = 500) String rapport,
        @Size(max = 100) String assureur,
        @DecimalMin("0.0") @Digits(integer = 9, fraction = 3) BigDecimal montantDommages
) {}
