package com.example.projet_mission.vehicule.domain.model;

public enum TypeAccident {
    COLLISION("Collision"),
    VOL("Vol"),
    INCENDIE("Incendie"),
    DEGRADATION("Dégradation"),
    AUTRE("Autre");

    private final String libelle;

    TypeAccident(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() { return libelle; }
}
