package com.example.projet_mission.chauffeur.domain.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import lombok.Getter;

@Getter
public class Chauffeur {

    private final Long id;
    private final Long utilisateurId;
    private String numeroPermis;
    private String categoriePermis;
    private LocalDate dateExpirationPermis;
    private boolean disponible;

    // -------------------------------------------------------------------------
    // Constructeurs
    // -------------------------------------------------------------------------

    public Chauffeur(Long utilisateurId, String numeroPermis,
                     String categoriePermis, LocalDate dateExpirationPermis) {
        this(null, utilisateurId, numeroPermis, categoriePermis, dateExpirationPermis, true);
    }

    public Chauffeur(Long id, Long utilisateurId, String numeroPermis,
                     String categoriePermis, LocalDate dateExpirationPermis,
                     boolean disponible) {
        this.id = id;
        this.utilisateurId = Objects.requireNonNull(utilisateurId,
                "L'identifiant utilisateur est obligatoire");
        this.numeroPermis = validerNumeroPermis(numeroPermis);
        this.categoriePermis = validerCategorie(categoriePermis);
        this.dateExpirationPermis = Objects.requireNonNull(dateExpirationPermis,
                "La date d'expiration du permis est obligatoire");
        this.disponible = disponible;
    }

    // -------------------------------------------------------------------------
    // Logique métier
    // -------------------------------------------------------------------------

    /**
     * Indique si le permis est valide (non expiré) à la date du jour.
     */
    public boolean permisValide() {
        return dateExpirationPermis != null
                && !dateExpirationPermis.isBefore(LocalDate.now());
    }

    /**
     * Indique si le permis expire dans les {@code jours} prochains jours.
     */
    public boolean permisExpireBientot(int jours) {
        if (dateExpirationPermis == null) return false;
        LocalDate seuil = LocalDate.now().plusDays(jours);
        return permisValide() && !dateExpirationPermis.isAfter(seuil);
    }

    /**
     * Nombre de jours restants avant l'expiration du permis.
     *
     * @return nombre de jours (négatif si expiré, 0 si expire aujourd'hui)
     */
    public long joursRestantsPermis() {
        if (dateExpirationPermis == null) return 0;
        return ChronoUnit.DAYS.between(LocalDate.now(), dateExpirationPermis);
    }

    // -------------------------------------------------------------------------
    // Mutation
    // -------------------------------------------------------------------------

    public void modifierPermis(String numeroPermis, String categoriePermis,
                               LocalDate dateExpirationPermis) {
        this.numeroPermis = validerNumeroPermis(numeroPermis);
        this.categoriePermis = validerCategorie(categoriePermis);
        this.dateExpirationPermis = Objects.requireNonNull(dateExpirationPermis,
                "La date d'expiration du permis est obligatoire");
    }

    public void marquerDisponible() { this.disponible = true; }
    public void marquerIndisponible() { this.disponible = false; }

    // -------------------------------------------------------------------------
    // Validation
    // -------------------------------------------------------------------------

    private static String validerNumeroPermis(String numero) {
        if (numero == null || numero.isBlank())
            throw new IllegalArgumentException("Le numéro de permis est obligatoire");
        String trimmed = numero.trim();
        if (trimmed.length() > 30)
            throw new IllegalArgumentException("Le numéro de permis ne peut pas dépasser 30 caractères");
        return trimmed;
    }

    private static String validerCategorie(String categorie) {
        if (categorie == null || categorie.isBlank())
            throw new IllegalArgumentException("La catégorie de permis est obligatoire");
        String trimmed = categorie.trim().toUpperCase();
        if (trimmed.length() > 10)
            throw new IllegalArgumentException("La catégorie de permis ne peut pas dépasser 10 caractères");
        return trimmed;
    }

    // -------------------------------------------------------------------------
    // Égalité
    // -------------------------------------------------------------------------

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Chauffeur that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Chauffeur{id=" + id
                + ", utilisateurId=" + utilisateurId
                + ", numeroPermis='" + numeroPermis + '\''
                + ", categoriePermis='" + categoriePermis + '\''
                + ", dateExpirationPermis=" + dateExpirationPermis
                + ", disponible=" + disponible
                + '}';
    }
}