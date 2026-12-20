package com.example.projet_mission.vehicule.domain.model;

import java.util.Arrays;
import java.util.List;

public enum MarqueVehicule {

    // ─── Asiatiques (dominantes en Tunisie) ───
    HYUNDAI("Hyundai"),
    KIA("Kia"),
    TOYOTA("Toyota"),
    SUZUKI("Suzuki"),
    ISUZU("Isuzu"),
    MITSUBISHI("Mitsubishi"),
    CHERY("Chery"),
    BYD("BYD"),
    MG("MG"),

    // ─── Françaises ───
    RENAULT("Renault"),
    PEUGEOT("Peugeot"),
    CITROEN("Citroën"),
    DACIA("Dacia"),

    // ─── Italiennes ───
    FIAT("Fiat"),

    // ─── Allemandes ───
    VOLKSWAGEN("Volkswagen"),
    BMW("BMW"),
    MERCEDES("Mercedes-Benz"),
    AUDI("Audi"),
    OPEL("Opel"),

    // ─── Américaines ───
    FORD("Ford"),

    // ─── Autres ───
    AUTRE("Autre");

    private final String libelle;

    MarqueVehicule(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    public List<ModeleVehicule> getModeles() {
        return Arrays.stream(ModeleVehicule.values())
                .filter(m -> m.getMarque() == this)
                .toList();
    }

    public static MarqueVehicule depuis(String valeur) {
        if (valeur == null || valeur.isBlank()) return AUTRE;
        return Arrays.stream(values())
                .filter(m -> m.libelle.equalsIgnoreCase(valeur.trim())
                        || m.name().equalsIgnoreCase(valeur.trim()))
                .findFirst()
                .orElse(AUTRE);
    }
}
