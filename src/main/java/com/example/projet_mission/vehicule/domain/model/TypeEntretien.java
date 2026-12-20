package com.example.projet_mission.vehicule.domain.model;

import lombok.Getter;

@Getter
public enum TypeEntretien {
    PREVENTIF("Entretien préventif", 12),   // tous les 12 mois
    CURATIF("Entretien curatif", 0),         // pas de périodicité fixe
    VIDANGE("Vidange", 6),                   // tous les 6 mois
    REVISION("Révision", 12),
    REPARATION("Réparation", 0),
    CONTROLE_TECHNIQUE("Contrôle technique", 12),
    AUTRE("Autre", 0);

    private final String libelle;
    private final int periodiciteMois;

    TypeEntretien(String libelle, int periodiciteMois) {
        this.libelle = libelle;
        this.periodiciteMois = periodiciteMois;
    }

    public boolean aPeriodicite() { return periodiciteMois > 0; }
}
