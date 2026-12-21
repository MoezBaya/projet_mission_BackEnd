package com.example.projet_mission.vehicule.application;

import java.util.Locale;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.projet_mission.shared.domain.exception.BusinessException;
import com.example.projet_mission.shared.domain.exception.ConflictException;
import com.example.projet_mission.shared.domain.event.ActiviteEvenement;
import com.example.projet_mission.shared.domain.event.Gravite;
import com.example.projet_mission.vehicule.application.command.VehiculeCommand;
import com.example.projet_mission.vehicule.application.dto.VehiculeDto;
import com.example.projet_mission.vehicule.domain.model.StatutVehicule;
import com.example.projet_mission.vehicule.domain.model.Vehicule;
import com.example.projet_mission.vehicule.domain.port.VehiculeRepository;

/**
 * Service applicatif du CRUD Véhicule.
 * Responsabilités : création, modification, changement de statut,
 * suppression, vérification d'utilisabilité.
 */
@Service
@Transactional
public class VehiculeService {

    private final VehiculeRepository repository;
    private final VehiculeFinder finder;
    private final ApplicationEventPublisher evenements;

    public VehiculeService(VehiculeRepository repository, VehiculeFinder finder,
                           ApplicationEventPublisher evenements) {
        this.repository = repository;
        this.finder = finder;
        this.evenements = evenements;
    }

    public VehiculeDto creer(VehiculeCommand cmd) {
        String immatriculation = normaliser(cmd.immatriculation());
        verifierImmatriculationDisponible(immatriculation, null);

        Vehicule vehicule = Vehicule.creer(
                immatriculation,
                cmd.marque(),
                cmd.modele(),
                cmd.capacite(),
                cmd.kilometrage());

        VehiculeDto dto = saveAndMap(vehicule);
        evenements.publishEvent(new ActiviteEvenement(
                "VEHICULE_CREE", Gravite.INFO,
                "Nouveau véhicule ajouté au parc : " + dto.immatriculation(),
                "VEHICULE", dto.id()));
        return dto;
    }

    public VehiculeDto modifier(Long id, VehiculeCommand cmd) {
        Vehicule vehicule = finder.charger(id);
        vehicule.decrire(
                cmd.marque(),
                cmd.modele(),
                cmd.capacite(),
                cmd.kilometrage());
        VehiculeDto dto = saveAndMap(vehicule);
        evenements.publishEvent(new ActiviteEvenement(
                "VEHICULE_MODIFIE", Gravite.INFO,
                "Le véhicule " + dto.immatriculation() + " a été modifié",
                "VEHICULE", id));
        return dto;
    }

    public VehiculeDto changerStatut(Long id, StatutVehicule statut) {
        Vehicule vehicule = finder.charger(id);
        StatutVehicule avant = vehicule.getStatut();
        vehicule.changerStatut(statut);
        VehiculeDto dto = saveAndMap(vehicule);
        if (avant != statut) {
            Gravite gravite = statut == StatutVehicule.HORS_SERVICE ? Gravite.URGENT
                    : statut == StatutVehicule.EN_MAINTENANCE ? Gravite.ATTENTION : Gravite.INFO;
            String code = statut == StatutVehicule.HORS_SERVICE ? "VEHICULE_HORS_SERVICE"
                    : statut == StatutVehicule.EN_MAINTENANCE ? "VEHICULE_EN_MAINTENANCE"
                    : "VEHICULE_STATUT_CHANGE";
            evenements.publishEvent(new ActiviteEvenement(
                    code, gravite,
                    "Le véhicule " + dto.immatriculation() + " passe de " + avant
                            + " à " + statut,
                    "VEHICULE", id));
        }
        return dto;
    }

    public void supprimer(Long id) {
        String immatriculation = finder.charger(id).getImmatriculation();   // 404 si absent
        try {
            repository.deleteById(id);
            evenements.publishEvent(new ActiviteEvenement(
                    "VEHICULE_SUPPRIME", Gravite.ATTENTION,
                    "Le véhicule " + immatriculation + " a été supprimé du parc",
                    "VEHICULE", null));
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                    "Impossible de supprimer le véhicule : il est référencé par d'autres entités");
        }
    }

    @Transactional(readOnly = true)
    public void verifierUtilisable(Long vehiculeId) {
        Vehicule v = finder.charger(vehiculeId);
        if (!v.estDisponible()) {
            throw new BusinessException(
                    "Le véhicule " + vehiculeId + " n'est pas disponible (statut : " + v.getStatut() + ")");
        }
        if (!v.estEnRegle()) {
            throw new BusinessException(
                    "Le véhicule " + vehiculeId + " n'est pas en règle (documents manquants ou expirés)");
        }
    }

    // -------------------------------------------------------------------------
    // Helpers privés
    // -------------------------------------------------------------------------

    private VehiculeDto saveAndMap(Vehicule vehicule) {
        return VehiculeDto.from(repository.save(vehicule));
    }

    private void verifierImmatriculationDisponible(String immatriculation, Long idExclu) {
        if (repository.existsByImmatriculation(immatriculation, idExclu)) {
            throw new ConflictException("Un véhicule avec cette immatriculation existe déjà");
        }
    }

    private static String normaliser(String immatriculation) {
        return immatriculation.trim().toUpperCase(Locale.ROOT);
    }
}
