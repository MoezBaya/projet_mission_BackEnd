package com.example.projet_mission.vehicule.domain.model;

import java.math.BigDecimal;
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
    private BigDecimal montant;
    private String numeroFacture;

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
        this(id, vehiculeId, type, description, dateEntretien, kilometrage,
                garage, facture, null, null);
    }

    public Entretien(Long id, Long vehiculeId, TypeEntretien type,
                     String description, LocalDate dateEntretien,
                     long kilometrage, String garage, String facture,
                     BigDecimal montant, String numeroFacture) {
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
        this.montant = validerMontant(montant);
        this.numeroFacture = validerChaineOptionnelle(numeroFacture);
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

    /** Date de la prochaine échéance si le type d'entretien est périodique. */
    public LocalDate prochaineEcheance() {
        return type.aPeriodicite() ? dateEntretien.plusMonths(type.getPeriodiciteMois()) : null;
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

    private static BigDecimal validerMontant(BigDecimal montant) {
        if (montant == null) return null;
        if (montant.signum() < 0)
            throw new IllegalArgumentException("Le montant ne peut pas être négatif");
        return montant;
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
