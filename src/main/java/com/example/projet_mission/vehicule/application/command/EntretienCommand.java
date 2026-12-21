package com.example.projet_mission.vehicule.application.command;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.projet_mission.vehicule.domain.model.TypeEntretien;

import jakarta.validation.constraints.*;

public record EntretienCommand(
        @NotNull TypeEntretien type,
        @NotBlank @Size(max = 500) String description,
        @NotNull LocalDate dateEntretien,
        @Min(0) long kilometrage,
        @Size(max = 100) String garage,
        @Size(max = 500) String facture,
        @DecimalMin("0.0") @Digits(integer = 9, fraction = 3) BigDecimal montant,
        @Size(max = 50) String numeroFacture
) {}
