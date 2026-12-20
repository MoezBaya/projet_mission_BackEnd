package com.example.projet_mission.chauffeur.application.command;

import java.time.LocalDate;

import jakarta.validation.constraints.*;


public record ChauffeurCommand(
        @NotNull(message = "L'identifiant utilisateur est obligatoire")
        Long utilisateurId,

        @NotBlank(message = "Le numéro de permis est obligatoire")
        @Size(max = 30)
        String numeroPermis,

        @NotBlank(message = "La catégorie de permis est obligatoire")
        @Size(max = 10)
        String categoriePermis,

        @NotNull(message = "La date du permis est obligatoire")
        LocalDate dateExpirationPermis
) {}
