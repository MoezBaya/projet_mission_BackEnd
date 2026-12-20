package com.example.projet_mission.vehicule.application;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.projet_mission.shared.domain.exception.BusinessException;
import com.example.projet_mission.shared.domain.exception.ConflictException;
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

    public VehiculeService(VehiculeRepository repository, VehiculeFinder finder) {
        this.repository = repository;
        this.finder = finder;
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

        return saveAndMap(vehicule);
    }

    public VehiculeDto modifier(Long id, VehiculeCommand cmd) {
        Vehicule vehicule = finder.charger(id);
        vehicule.decrire(
                cmd.marque(),
                cmd.modele(),
                cmd.capacite(),
                cmd.kilometrage());
        return saveAndMap(vehicule);
    }

    public VehiculeDto changerStatut(Long id, StatutVehicule statut) {
        Vehicule vehicule = finder.charger(id);
        vehicule.changerStatut(statut);
        return saveAndMap(vehicule);
    }

    public void supprimer(Long id) {
        finder.charger(id);   // vérifie l'existence → 404 si absent
        try {
            repository.deleteById(id);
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
