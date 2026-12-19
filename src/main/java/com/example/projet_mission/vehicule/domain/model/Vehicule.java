package com.example.projet_mission.vehicule.domain.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import lombok.Getter;

@Getter
public class Vehicule {

    private final Long id;
    private String immatriculation;
    private String marque;
    private String modele;
    private int capacite;
    private long kilometrage;
    private StatutVehicule statut;
    private final List<Document> documents = new ArrayList<>();

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    public Vehicule(String immatriculation, String marque, String modele,
                    int capacite, long kilometrage) {
        this(null, immatriculation, marque, modele, capacite, kilometrage,
                StatutVehicule.DISPONIBLE);
    }

    public Vehicule(Long id, String immatriculation, String marque, String modele,
                    int capacite, long kilometrage, StatutVehicule statut) {
        this.id = id;
        this.immatriculation = validerImmatriculation(immatriculation);
        this.marque = validerChaine(marque, "La marque");
        this.modele = validerChaine(modele, "Le modèle");
        this.capacite = validerCapacite(capacite);
        this.kilometrage = validerKilometrage(kilometrage);
        this.statut = Objects.requireNonNull(statut, "Le statut est obligatoire");
    }

    // -------------------------------------------------------------------------
    // Disponibilité et conformité
    // -------------------------------------------------------------------------

    public boolean estDisponible() {
        return statut == StatutVehicule.DISPONIBLE;
    }

    public boolean estEnRegle() {
        return Arrays.stream(TypeDocument.values())
                .filter(TypeDocument::isObligatoire)
                .allMatch(this::documentValide);
    }

    public boolean estUtilisable() {
        return estDisponible() && estEnRegle();
    }

    // -------------------------------------------------------------------------
    // Modification
    // -------------------------------------------------------------------------

    public void decrire(String marque, String modele, int capacite, long kilometrage) {
        if (kilometrage < this.kilometrage) {
            throw new IllegalArgumentException("Le kilométrage ne peut pas diminuer");
        }
        this.marque = validerChaine(marque, "La marque");
        this.modele = validerChaine(modele, "Le modèle");
        this.capacite = validerCapacite(capacite);
        this.kilometrage = validerKilometrage(kilometrage);
    }

    public void changerStatut(StatutVehicule nouveauStatut) {
        this.statut = Objects.requireNonNull(nouveauStatut, "Le statut est obligatoire");
    }

    public void changerImmatriculation(String nouvelle) {
        if (this.statut != StatutVehicule.HORS_SERVICE) {
            throw new IllegalStateException(
                    "Impossible de changer l'immatriculation sauf si le véhicule est hors service");
        }
        this.immatriculation = validerImmatriculation(nouvelle);
    }

    // -------------------------------------------------------------------------
    // Documents
    // -------------------------------------------------------------------------

    public void ajouterDocument(Document document) {
        Objects.requireNonNull(document, "Le document est obligatoire");
        documents.add(document);
    }

    public void supprimerDocument(Long documentId) {
        documents.removeIf(d -> Objects.equals(d.getId(), documentId));
    }

    public List<Document> getDocuments() {
        return Collections.unmodifiableList(documents);
    }

    public Document documentDeType(TypeDocument type) {
        return documents.stream()
                .filter(d -> d.getType() == type)
                .max(Comparator.comparing(Document::getDateEmission))
                .orElse(null);
    }

    public List<Document> historiqueDeType(TypeDocument type) {
        return documents.stream()
                .filter(d -> d.getType() == type)
                .sorted(Comparator.comparing(Document::getDateEmission).reversed())
                .toList();
    }

    private boolean documentValide(TypeDocument type) {
        Document d = documentDeType(type);
        return d != null && !d.estExpire();
    }

    // -------------------------------------------------------------------------
    // Validation
    // -------------------------------------------------------------------------

    private static String validerImmatriculation(String immatriculation) {
        if (immatriculation == null || immatriculation.isBlank()) {
            throw new IllegalArgumentException("L'immatriculation est obligatoire");
        }
        return immatriculation.trim().toUpperCase(Locale.ROOT);
    }

    private static String validerChaine(String valeur, String champ) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(champ + " est obligatoire");
        }
        return valeur.trim();
    }

    private static int validerCapacite(int capacite) {
        if (capacite <= 0) {
            throw new IllegalArgumentException("La capacité doit être positive");
        }
        return capacite;
    }

    private static long validerKilometrage(long kilometrage) {
        if (kilometrage < 0) {
            throw new IllegalArgumentException("Le kilométrage ne peut pas être négatif");
        }
        return kilometrage;
    }
}
