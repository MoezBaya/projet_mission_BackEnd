package com.example.projet_mission.vehicule.domain.model;

public enum TypeDocument {

    VIGNETTE("Vignette", 12, true),
    CARTE_GRISE("Carte grise", 0, true),
    ASSURANCE("Assurance", 12, true),
    PERMIS("Permis de conduire", 120, false),
    CONTROLE_TECHNIQUE("Contrôle technique", 12, false),
    AUTRE("Autre", 0, false);

    private final String libelle;
    private final int dureeValiditeMois;
    private final boolean obligatoire;

    TypeDocument(String libelle, int dureeValiditeMois, boolean obligatoire) {
        this.libelle = libelle;
        this.dureeValiditeMois = dureeValiditeMois;
        this.obligatoire = obligatoire;
    }

    public String getLibelle() {
        return libelle;
    }

    public int getDureeValiditeMois() {
        return dureeValiditeMois;
    }

    public boolean isObligatoire() {
        return obligatoire;
    }

    public boolean aExpiration() {
        return dureeValiditeMois > 0;
    }
}
