package com.example.projet_mission.vehicule.application;

import java.util.List;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.projet_mission.shared.domain.exception.BusinessException;
import com.example.projet_mission.shared.domain.exception.ConflictException;
import com.example.projet_mission.shared.domain.exception.NotFoundException;
import com.example.projet_mission.vehicule.application.command.DocumentCommand;
import com.example.projet_mission.vehicule.application.command.VehiculeCommand;
import com.example.projet_mission.vehicule.application.dto.VehiculeDto;
import com.example.projet_mission.vehicule.domain.model.Document;
import com.example.projet_mission.vehicule.domain.model.StatutVehicule;
import com.example.projet_mission.vehicule.domain.model.Vehicule;
import com.example.projet_mission.vehicule.domain.port.VehiculeRepository;

@Service
@Transactional
public class VehiculeService {

    private final VehiculeRepository repository;

    public VehiculeService(VehiculeRepository repository) {
        this.repository = repository;
    }

    // -------------------------------------------------------------------------
    // CRUD véhicule
    // -------------------------------------------------------------------------

    public VehiculeDto creer(VehiculeCommand cmd) {
        String immatriculation = normaliser(cmd.immatriculation());
        verifierImmatriculationDisponible(immatriculation, null);

        Vehicule vehicule = new Vehicule(
                immatriculation,
                cmd.marque(),
                cmd.modele(),
                cmd.capacite(),
                cmd.kilometrage());

        return VehiculeDto.from(repository.save(vehicule));
    }

    public VehiculeDto modifier(Long id, VehiculeCommand cmd) {
        Vehicule vehicule = charger(id);
        vehicule.decrire(
                cmd.marque(),
                cmd.modele(),
                cmd.capacite(),
                cmd.kilometrage());
        return VehiculeDto.from(repository.save(vehicule));
    }

    public VehiculeDto changerStatut(Long id, StatutVehicule statut) {
        Vehicule vehicule = charger(id);
        vehicule.changerStatut(statut);
        return VehiculeDto.from(repository.save(vehicule));
    }

    public void supprimer(Long id) {
        charger(id);
        try {
            repository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                    "Impossible de supprimer le véhicule : il est référencé par une mission");
        }
    }

    @Transactional(readOnly = true)
    public VehiculeDto trouver(Long id) {
        return VehiculeDto.from(charger(id));
    }

    @Transactional(readOnly = true)
    public List<VehiculeDto> lister() {
        return repository.findAll().stream().map(VehiculeDto::from).toList();
    }

    // -------------------------------------------------------------------------
    // Gestion des documents
    // -------------------------------------------------------------------------

    public VehiculeDto ajouterDocument(DocumentCommand cmd) {
        Vehicule vehicule = charger(cmd.vehiculeId());
        Document doc = new Document(
                cmd.type(),
                cmd.numero(),
                cmd.dateEmission(),
                cmd.dateExpiration(),
                cmd.fichier());
        vehicule.ajouterDocument(doc);
        return VehiculeDto.from(repository.save(vehicule));
    }

    public VehiculeDto supprimerDocument(Long vehiculeId, Long documentId) {
        Vehicule vehicule = charger(vehiculeId);
        vehicule.supprimerDocument(documentId);
        return VehiculeDto.from(repository.save(vehicule));
    }

    // -------------------------------------------------------------------------
    // Vérification métier exposée
    // -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public void verifierUtilisable(Long vehiculeId) {
        Vehicule v = charger(vehiculeId);
        if (!v.estUtilisable()) {
            throw new BusinessException(
                    "Le véhicule " + vehiculeId + " n'est pas utilisable");
        }
    }

    // -------------------------------------------------------------------------
    // Helpers privés
    // -------------------------------------------------------------------------

    private Vehicule charger(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Véhicule introuvable : " + id));
    }

    private void verifierImmatriculationDisponible(String immatriculation, Long idExclu) {
        if (repository.existsByImmatriculation(immatriculation, idExclu)) {
            throw new ConflictException(
                    "Un véhicule avec cette immatriculation existe déjà");
        }
    }

    private static String normaliser(String immatriculation) {
        return immatriculation.trim().toUpperCase(Locale.ROOT);
    }
}
