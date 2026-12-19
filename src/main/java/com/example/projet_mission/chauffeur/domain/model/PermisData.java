package com.example.projet_mission.chauffeur.domain.model;

import java.time.LocalDate;
import java.util.Objects;

import lombok.Getter;


@Getter
public class PermisData {

    private final String nom;
    private final String prenom;
    private final String cin;
    private final String numeroPermis;
    private final String categoriePermis;
    private final LocalDate dateExpirationPermis;

    public PermisData(String nom, String prenom, String cin,
                      String numeroPermis, String categoriePermis,
                      LocalDate dateExpirationPermis) {
        this.nom = normaliser(nom);
        this.prenom = normaliser(prenom);
        this.cin = normaliser(cin);
        this.numeroPermis = normaliser(numeroPermis);
        this.categoriePermis = normaliser(categoriePermis);
        this.dateExpirationPermis = dateExpirationPermis;
    }

    /** Indique si les données sont suffisamment complètes pour pré-remplir un formulaire. */
    public boolean estComplet() {
        return nom != null && prenom != null
                && cin != null && numeroPermis != null
                && categoriePermis != null && dateExpirationPermis != null;
    }

    private static String normaliser(String v) {
        if (v == null || v.isBlank()) return null;
        return v.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PermisData that)) return false;
        return Objects.equals(nom, that.nom)
                && Objects.equals(prenom, that.prenom)
                && Objects.equals(cin, that.cin)
                && Objects.equals(numeroPermis, that.numeroPermis);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nom, prenom, cin, numeroPermis);
    }
}
