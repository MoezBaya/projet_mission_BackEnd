package com.example.projet_mission.vehicule.domain.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.AccessLevel;
import lombok.Getter;

@Getter
public class Vehicule {

    private static final Map<StatutVehicule, Set<StatutVehicule>> TRANSITIONS = Map.of(
            StatutVehicule.DISPONIBLE,      Set.of(StatutVehicule.EN_MISSION,
                    StatutVehicule.EN_MAINTENANCE,
                    StatutVehicule.HORS_SERVICE),
            StatutVehicule.EN_MISSION,      Set.of(StatutVehicule.DISPONIBLE,
                    StatutVehicule.EN_MAINTENANCE),
            StatutVehicule.EN_MAINTENANCE,  Set.of(StatutVehicule.DISPONIBLE,
                    StatutVehicule.HORS_SERVICE),
            StatutVehicule.HORS_SERVICE,    Set.of(StatutVehicule.DISPONIBLE)
    );

    private final Long id;
    private String immatriculation;
    private MarqueVehicule marque;
    private ModeleVehicule modele;
    private int capacite;
    private long kilometrage;
    private StatutVehicule statut;

    @Getter(AccessLevel.NONE)
    private final List<Document> documents = new ArrayList<>();

    @Getter(AccessLevel.NONE)
    private final List<Entretien> entretiens = new ArrayList<>();

    @Getter(AccessLevel.NONE)
    private final List<Accident> accidents = new ArrayList<>();

    // -------------------------------------------------------------------------
    // Constructeurs / factory
    // -------------------------------------------------------------------------

    // Constructeur
    public Vehicule(String immatriculation, MarqueVehicule marque,
                    ModeleVehicule modele, int capacite, long kilometrage) {
        this(null, immatriculation, marque, modele, capacite, kilometrage,
                StatutVehicule.DISPONIBLE);
    }

    public Vehicule(Long id, String immatriculation, MarqueVehicule marque,
                    ModeleVehicule modele, int capacite, long kilometrage,
                    StatutVehicule statut) {
        this.id = id;
        this.immatriculation = validerImmatriculation(immatriculation);
        this.marque = Objects.requireNonNull(marque, "La marque est obligatoire");
        this.modele = Objects.requireNonNull(modele, "Le modèle est obligatoire");
        // Vérifier que le modèle appartient à la marque
        if (modele.getMarque() != marque) {
            throw new IllegalArgumentException(
                    "Le modèle " + modele + " n'appartient pas à la marque " + marque);
        }
        this.capacite = validerCapacite(capacite);
        this.kilometrage = validerKilometrage(kilometrage);
        this.statut = Objects.requireNonNull(statut, "Le statut est obligatoire");
    }



    public static Vehicule creer(String immatriculation, MarqueVehicule marque,
                                 ModeleVehicule modele, int capacite, long kilometrage) {
        return new Vehicule(immatriculation, marque, modele, capacite, kilometrage);
    }

    // -------------------------------------------------------------------------
    // Disponibilité et conformité
    // -------------------------------------------------------------------------

    public boolean estDisponible() {
        return statut == StatutVehicule.DISPONIBLE;
    }

    /**
     * Un véhicule est en règle si tous les documents obligatoires ont
     * une version non expirée.
     */
    public boolean estEnRegle() {
        Map<TypeDocument, Document> dernierParType = documents.stream()
                .collect(Collectors.toMap(
                        Document::getType,
                        d -> d,
                        (a, b) -> a.getDateEmission().isAfter(b.getDateEmission()) ? a : b));

        return Arrays.stream(TypeDocument.values())
                .filter(TypeDocument::isObligatoire)
                .allMatch(type -> {
                    Document d = dernierParType.get(type);
                    return d != null && !d.estExpire();
                });
    }

    public boolean estUtilisable() {
        return estDisponible() && estEnRegle();
    }

    // -------------------------------------------------------------------------
    // Modification
    // -------------------------------------------------------------------------

    public void decrire(MarqueVehicule marque, ModeleVehicule modele,
                        int capacite, long kilometrage) {
        if (kilometrage < this.kilometrage) {
            throw new IllegalArgumentException("Le kilométrage ne peut pas diminuer");
        }
        if (modele.getMarque() != marque) {
            throw new IllegalArgumentException(
                    "Le modèle " + modele + " n'appartient pas à la marque " + marque);
        }
        this.marque = Objects.requireNonNull(marque);
        this.modele = Objects.requireNonNull(modele);
        this.capacite = validerCapacite(capacite);
        this.kilometrage = validerKilometrage(kilometrage);
    }

    public void changerStatut(StatutVehicule nouveauStatut) {
        Objects.requireNonNull(nouveauStatut, "Le statut est obligatoire");
        if (nouveauStatut == this.statut) {
            return;
        }
        if (!TRANSITIONS.get(this.statut).contains(nouveauStatut)) {
            throw new IllegalStateException(
                    "Transition de statut interdite : " + this.statut + " → " + nouveauStatut);
        }
        this.statut = nouveauStatut;
    }

    /**
     * Change l'immatriculation. Autorisé uniquement si le véhicule est hors service
     * (ex: ré-immatriculation après remise en état).
     */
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

    // -------------------------------------------------------------------------
    // Entretiens
    // -------------------------------------------------------------------------

    public void ajouterEntretien(Entretien entretien) {
        Objects.requireNonNull(entretien, "L'entretien est obligatoire");
        entretiens.add(entretien);
    }

    public void supprimerEntretien(Long entretienId) {
        entretiens.removeIf(e -> Objects.equals(e.getId(), entretienId));
    }

    public List<Entretien> getEntretiens() {
        return Collections.unmodifiableList(entretiens);
    }

    public List<Entretien> historiqueEntretiens() {
        return entretiens.stream()
                .sorted(Comparator.comparing(Entretien::getDateEntretien).reversed())
                .toList();
    }

    public boolean aEntretienRecent(int mois) {
        LocalDate seuil = LocalDate.now().minusMonths(mois);
        return entretiens.stream()
                .anyMatch(e -> !e.getDateEntretien().isBefore(seuil));
    }

    // -------------------------------------------------------------------------
    // Accidents
    // -------------------------------------------------------------------------

    /**
     * Ajoute un accident. Effet de bord : une collision ou un incendie
     * place automatiquement le véhicule en maintenance.
     */
    public void ajouterAccident(Accident accident) {
        Objects.requireNonNull(accident, "L'accident est obligatoire");
        accidents.add(accident);
        if (accident.getType() == TypeAccident.COLLISION
                || accident.getType() == TypeAccident.INCENDIE) {
            // Effet de bord volontaire : le véhicule passe en maintenance.
            // On ne passe pas par changerStatut() car la transition doit être
            // autorisée même depuis EN_MISSION (panne en mission).
            this.statut = StatutVehicule.EN_MAINTENANCE;
        }
    }

    /**
     * Recharge un accident déjà enregistré (depuis la base) sans appliquer
     * l'effet de bord de {@link #ajouterAccident(Accident)} sur le statut.
     */
    public void chargerAccident(Accident accident) {
        Objects.requireNonNull(accident, "L'accident est obligatoire");
        accidents.add(accident);
    }

    public void supprimerAccident(Long accidentId) {
        accidents.removeIf(a -> Objects.equals(a.getId(), accidentId));
    }

    public List<Accident> getAccidents() {
        return Collections.unmodifiableList(accidents);
    }

    public List<Accident> historiqueAccidents() {
        return accidents.stream()
                .sorted(Comparator.comparing(Accident::getDateAccident).reversed())
                .toList();
    }

    public boolean aAccidentRecent(int mois) {
        LocalDate seuil = LocalDate.now().minusMonths(mois);
        return accidents.stream()
                .anyMatch(a -> !a.getDateAccident().isBefore(seuil));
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
