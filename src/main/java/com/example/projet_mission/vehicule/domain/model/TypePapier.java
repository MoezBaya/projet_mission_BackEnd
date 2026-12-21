package com.example.projet_mission.vehicule.domain.model;

import java.util.List;

/**
 * Type de papier photographié dont on veut extraire les informations.
 * Pour chaque type, la liste des champs attendus sert à mesurer la confiance
 * de l'extraction.
 */
public enum TypePapier {
    CARTE_GRISE(List.of("immatriculation", "numeroChassis", "dateEmission")),
    ASSURANCE(List.of("numero", "organisme", "dateEmission", "dateExpiration")),
    VIGNETTE(List.of("numero", "dateEmission", "dateExpiration", "montant")),
    CONTROLE_TECHNIQUE(List.of("numero", "dateEmission", "dateExpiration")),
    PERMIS(List.of("numero", "dateEmission", "dateExpiration")),
    AUTRE(List.of("dateEmission", "dateExpiration")),
    FACTURE_ENTRETIEN(List.of("numeroFacture", "dateEvenement", "montant", "garage")),
    CONSTAT_ACCIDENT(List.of("dateEvenement", "lieu", "numeroDossier", "organisme")),
    RAPPORT_ACCIDENT(List.of("dateEvenement", "lieu", "numeroDossier", "organisme"));

    private final List<String> champsAttendus;

    TypePapier(List<String> champsAttendus) {
        this.champsAttendus = champsAttendus;
    }

    public List<String> champsAttendus() {
        return champsAttendus;
    }
}
