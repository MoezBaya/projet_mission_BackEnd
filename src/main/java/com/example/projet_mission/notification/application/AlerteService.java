package com.example.projet_mission.notification.application;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.projet_mission.chauffeur.domain.model.Chauffeur;
import com.example.projet_mission.chauffeur.domain.port.ChauffeurRepository;
import com.example.projet_mission.identity.domain.model.Utilisateur;
import com.example.projet_mission.identity.domain.port.UtilisateurRepository;
import com.example.projet_mission.notification.application.dto.AlerteDto;
import com.example.projet_mission.notification.domain.model.TypeNotification;
import com.example.projet_mission.shared.domain.event.Gravite;
import com.example.projet_mission.vehicule.domain.model.Document;
import com.example.projet_mission.vehicule.domain.model.Entretien;
import com.example.projet_mission.vehicule.domain.model.NiveauAlerte;
import com.example.projet_mission.vehicule.domain.model.StatutVehicule;
import com.example.projet_mission.vehicule.domain.model.TypeDocument;
import com.example.projet_mission.vehicule.domain.model.TypeEntretien;
import com.example.projet_mission.vehicule.domain.model.Vehicule;
import com.example.projet_mission.vehicule.domain.port.VehiculeRepository;

/**
 * Source unique des alertes : le tableau de bord les lit en direct et le
 * planificateur en tire des notifications. Paliers : J-30, J-15, J-7, expiré.
 * Pour chaque type de document, seul le plus récent compte (un renouvellement
 * efface l'alerte de l'ancien).
 */
@Service
@Transactional(readOnly = true)
public class AlerteService {

    private final VehiculeRepository vehiculeRepository;
    private final ChauffeurRepository chauffeurRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final Clock clock;

    public AlerteService(VehiculeRepository vehiculeRepository,
                         ChauffeurRepository chauffeurRepository,
                         UtilisateurRepository utilisateurRepository,
                         Clock clock) {
        this.vehiculeRepository = vehiculeRepository;
        this.chauffeurRepository = chauffeurRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.clock = clock;
    }

    public List<AlerteDto> lister() {
        LocalDate aujourdhui = LocalDate.now(clock);
        List<AlerteDto> alertes = new ArrayList<>();
        for (Vehicule v : vehiculeRepository.findAll()) {
            if (v.getStatut() == StatutVehicule.HORS_SERVICE) continue;
            alertes.addAll(alertesDocuments(v, aujourdhui));
            alertes.addAll(alertesEntretiens(v, aujourdhui));
        }
        alertes.addAll(alertesPermis(aujourdhui));

        alertes.sort(Comparator
                .comparing((AlerteDto a) -> a.gravite().ordinal()).reversed()
                .thenComparing(a -> a.joursRestants() == null ? Long.MIN_VALUE : a.joursRestants()));
        return alertes;
    }

    // -------------------------------------------------------------------------
    // Documents du véhicule
    // -------------------------------------------------------------------------

    private List<AlerteDto> alertesDocuments(Vehicule v, LocalDate aujourdhui) {
        List<AlerteDto> alertes = new ArrayList<>();
        String semaine = aujourdhui.get(IsoFields.WEEK_BASED_YEAR) + "W"
                + aujourdhui.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);

        for (TypeDocument type : TypeDocument.values()) {
            Document d = v.documentDeType(type);
            if (d == null) {
                if (type.isObligatoire()) {
                    alertes.add(new AlerteDto(
                            "MANQUANT:" + v.getId() + ":" + type + ":" + semaine,
                            "DOCUMENT_MANQUANT", Gravite.ATTENTION, "MANQUANT",
                            type.getLibelle() + " manquant(e)",
                            "Aucun document « " + type.getLibelle() + " » n'est enregistré pour le véhicule "
                                    + v.getImmatriculation() + ".",
                            v.getId(), v.getImmatriculation(), null, null, null, null,
                            TypeNotification.DOCUMENT_VEHICULE_MANQUANT));
                }
                continue;
            }
            NiveauAlerte niveau = NiveauAlerte.depuis(d.getDateExpiration(), aujourdhui);
            if (!niveau.estAlerte()) continue;

            long jours = java.time.temporal.ChronoUnit.DAYS.between(aujourdhui, d.getDateExpiration());
            boolean expire = niveau == NiveauAlerte.EXPIRE;
            alertes.add(new AlerteDto(
                    "DOC:" + d.getId() + ":" + niveau,
                    "DOCUMENT_VEHICULE", gravite(niveau), niveau.name(),
                    expire ? type.getLibelle() + " expiré(e)"
                            : type.getLibelle() + " : " + delai(jours),
                    "Le document « " + type.getLibelle() + " » du véhicule " + v.getImmatriculation()
                            + (expire ? " a expiré le " : " expire le ") + d.getDateExpiration()
                            + " (" + delai(jours) + ").",
                    v.getId(), v.getImmatriculation(), null, null, d.getDateExpiration(), jours,
                    expire ? TypeNotification.DOCUMENT_VEHICULE_EXPIRE
                            : TypeNotification.DOCUMENT_VEHICULE_EXPIRE_BIENTOT));
        }
        return alertes;
    }

    // -------------------------------------------------------------------------
    // Entretiens périodiques
    // -------------------------------------------------------------------------

    private List<AlerteDto> alertesEntretiens(Vehicule v, LocalDate aujourdhui) {
        List<AlerteDto> alertes = new ArrayList<>();
        for (TypeEntretien type : TypeEntretien.values()) {
            if (!type.aPeriodicite()) continue;
            Entretien dernier = v.getEntretiens().stream()
                    .filter(e -> e.getType() == type)
                    .max(Comparator.comparing(Entretien::getDateEntretien))
                    .orElse(null);
            if (dernier == null) continue;

            LocalDate echeance = dernier.prochaineEcheance();
            NiveauAlerte niveau = NiveauAlerte.depuis(echeance, aujourdhui);
            if (!niveau.estAlerte()) continue;

            long jours = java.time.temporal.ChronoUnit.DAYS.between(aujourdhui, echeance);
            boolean enRetard = niveau == NiveauAlerte.EXPIRE;
            Gravite gravite = enRetard ? Gravite.URGENT
                    : niveau == NiveauAlerte.INFO ? Gravite.INFO : Gravite.ATTENTION;
            alertes.add(new AlerteDto(
                    "ENTRETIEN:" + v.getId() + ":" + type + ":" + echeance + ":" + niveau,
                    "ENTRETIEN", gravite, niveau.name(),
                    type.getLibelle() + (enRetard ? " en retard" : " à prévoir"),
                    type.getLibelle() + " du véhicule " + v.getImmatriculation()
                            + " prévu(e) le " + echeance + " (" + delai(jours) + ").",
                    v.getId(), v.getImmatriculation(), null, null, echeance, jours,
                    TypeNotification.ENTRETIEN_A_PREVOIR));
        }
        return alertes;
    }

    // -------------------------------------------------------------------------
    // Permis des chauffeurs
    // -------------------------------------------------------------------------

    private List<AlerteDto> alertesPermis(LocalDate aujourdhui) {
        List<Chauffeur> chauffeurs = chauffeurRepository.findAll(Pageable.unpaged()).getContent();
        Map<Long, Utilisateur> utilisateurs = utilisateurRepository
                .findAllByIds(chauffeurs.stream().map(Chauffeur::getUtilisateurId).filter(Objects::nonNull).toList())
                .stream()
                .collect(Collectors.toMap(Utilisateur::getId, Function.identity(), (a, b) -> a));

        List<AlerteDto> alertes = new ArrayList<>();
        for (Chauffeur c : chauffeurs) {
            LocalDate expiration = c.getDateExpirationPermis();
            NiveauAlerte niveau = NiveauAlerte.depuis(expiration, aujourdhui);
            if (!niveau.estAlerte()) continue;

            Utilisateur u = utilisateurs.get(c.getUtilisateurId());
            String nom = u != null ? (u.getPrenom() + " " + u.getNom()).trim() : "Chauffeur #" + c.getId();
            long jours = java.time.temporal.ChronoUnit.DAYS.between(aujourdhui, expiration);
            boolean expire = niveau == NiveauAlerte.EXPIRE;
            alertes.add(new AlerteDto(
                    "PERMIS:" + c.getId() + ":" + expiration + ":" + niveau,
                    "PERMIS", gravite(niveau), niveau.name(),
                    expire ? "Permis expiré : " + nom : "Permis de " + nom + " : " + delai(jours),
                    "Le permis N° " + c.getNumeroPermis() + " de " + nom
                            + (expire ? " a expiré le " : " expire le ") + expiration
                            + " (" + delai(jours) + ").",
                    null, null, c.getId(), c.getUtilisateurId(), expiration, jours,
                    expire ? TypeNotification.PERMIS_EXPIRE : TypeNotification.PERMIS_EXPIRE_BIENTOT));
        }
        return alertes;
    }

    // -------------------------------------------------------------------------
    // Outils
    // -------------------------------------------------------------------------

    private static Gravite gravite(NiveauAlerte niveau) {
        return switch (niveau) {
            case EXPIRE -> Gravite.CRITIQUE;
            case URGENT -> Gravite.URGENT;
            case ATTENTION -> Gravite.ATTENTION;
            default -> Gravite.INFO;
        };
    }

    static String delai(long jours) {
        if (jours < -1) return "il y a " + (-jours) + " jours";
        if (jours == -1) return "hier";
        if (jours == 0) return "aujourd'hui";
        if (jours == 1) return "demain";
        return "dans " + jours + " jours";
    }
}
