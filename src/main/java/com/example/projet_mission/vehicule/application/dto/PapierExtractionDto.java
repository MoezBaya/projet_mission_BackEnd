package com.example.projet_mission.vehicule.application.dto;

import java.util.List;

import com.example.projet_mission.vehicule.domain.model.PapierData;

/**
 * Résultat de l'analyse d'une photo de papier. {@code fichier} est le nom du
 * fichier conservé : il est enregistré avec le document, l'entretien ou l'accident.
 */
public record PapierExtractionDto(
        String fichier,
        String typePapier,
        PapierData donnees,
        List<String> champsExtraits,
        double confiance,
        boolean lectureDisponible,
        String message
) {}
