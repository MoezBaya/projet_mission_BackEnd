package com.example.projet_mission.vehicule.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

import lombok.Getter;

/**
 * Accident / sinistre d'un véhicule.
 */
@Getter
public class Accident {

    private final Long id;
    private final Long vehiculeId;
    private final TypeAccident type;
    private final String description;
    private final LocalDate dateAccident;
    private final String lieu;
    private final String constat;
    private final boolean responsable;
    private final String numeroDossier;
    private final String rapport;
    private final String assureur;
    private final BigDecimal montantDommages;

    // -------------------------------------------------------------------------
    // Constructeurs
    // -------------------------------------------------------------------------

    public Accident(Long vehiculeId, TypeAccident type, String description,
                    LocalDate dateAccident, String lieu, String constat,
                    boolean responsable, String numeroDossier, String rapport) {
        this(null, vehiculeId, type, description, dateAccident, lieu,
                constat, responsable, numeroDossier, rapport);
    }

    public Accident(Long id, Long vehiculeId, TypeAccident type,
                    String description, LocalDate dateAccident, String lieu,
                    String constat, boolean responsable,
                    String numeroDossier, String rapport) {
        this(id, vehiculeId, type, description, dateAccident, lieu, constat,
                responsable, numeroDossier, rapport, null, null);
    }

    public Accident(Long id, Long vehiculeId, TypeAccident type,
                    String description, LocalDate dateAccident, String lieu,
                    String constat, boolean responsable,
                    String numeroDossier, String rapport,
                    String assureur, BigDecimal montantDommages) {
        this.id = id;
        this.vehiculeId = Objects.requireNonNull(vehiculeId,
                "L'identifiant du véhicule est obligatoire");
        this.type = Objects.requireNonNull(type,
                "Le type d'accident est obligatoire");
        this.description = validerChaine(description, "La description");
        this.dateAccident = Objects.requireNonNull(dateAccident,
                "La date de l'accident est obligatoire");
        this.lieu = validerChaine(lieu, "Le lieu");
        this.constat = validerChaineOptionnelle(constat);
        this.responsable = responsable;
        this.numeroDossier = validerChaineOptionnelle(numeroDossier);
        this.rapport = validerChaineOptionnelle(rapport);
        this.assureur = validerChaineOptionnelle(assureur);
        if (montantDommages != null && montantDommages.signum() < 0)
            throw new IllegalArgumentException("Le montant des dommages ne peut pas être négatif");
        this.montantDommages = montantDommages;
    }

    // -------------------------------------------------------------------------
    // Logique métier
    // -------------------------------------------------------------------------

    public boolean estResponsable() {
        return responsable;
    }

    public boolean aConstat() {
        return constat != null;
    }

    public boolean aDossier() {
        return numeroDossier != null;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Accident that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
