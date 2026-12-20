package com.example.projet_mission.vehicule.domain.model;

import java.time.LocalDate;
import java.util.Objects;

import lombok.Getter;

/**
 * Entretien d'un véhicule (maintenance préventive ou curative).
 */
@Getter
public class Entretien {

    private final Long id;
    private final Long vehiculeId;
    private TypeEntretien type;
    private String description;
    private LocalDate dateEntretien;
    private long kilometrage;
    private String garage;
    private String facture;

    // -------------------------------------------------------------------------
    // Constructeurs
    // -------------------------------------------------------------------------

    public Entretien(Long vehiculeId, TypeEntretien type, String description,
                     LocalDate dateEntretien, long kilometrage,
                     String garage, String facture) {
        this(null, vehiculeId, type, description, dateEntretien,
                kilometrage, garage, facture);
    }

    public Entretien(Long id, Long vehiculeId, TypeEntretien type,
                     String description, LocalDate dateEntretien,
                     long kilometrage, String garage, String facture) {
        this.id = id;
        this.vehiculeId = Objects.requireNonNull(vehiculeId,
                "L'identifiant du véhicule est obligatoire");
        this.type = Objects.requireNonNull(type,
                "Le type d'entretien est obligatoire");
        this.description = validerChaine(description, "La description");
        this.dateEntretien = Objects.requireNonNull(dateEntretien,
                "La date d'entretien est obligatoire");
        this.kilometrage = validerKilometrage(kilometrage);
        this.garage = validerChaineOptionnelle(garage);
        this.facture = validerChaineOptionnelle(facture);
    }

    // -------------------------------------------------------------------------
    // Logique métier
    // -------------------------------------------------------------------------

    public boolean estPreventif() {
        return type == TypeEntretien.PREVENTIF;
    }

    public boolean estCuratif() {
        return type == TypeEntretien.CURATIF;
    }

    // -------------------------------------------------------------------------
    // Validation
    // -------------------------------------------------------------------------

    private static String validerChaine(String valeur, String champ) {
        if (valeur == null || valeur.isBlank())
            throw new IllegalArgumentException(champ + " est obligatoire");
        return valeur.trim();
    }

    private static String validerChaineOptionnelle(String valeur) {
        if (valeur == null || valeur.isBlank()) return null;
        return valeur.trim();
    }

    private static long validerKilometrage(long kilometrage) {
        if (kilometrage < 0)
            throw new IllegalArgumentException("Le kilométrage ne peut pas être négatif");
        return kilometrage;
    }

    // -------------------------------------------------------------------------
    // Égalité
    // -------------------------------------------------------------------------

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Entretien that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
