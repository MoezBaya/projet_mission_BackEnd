package com.example.projet_mission.vehicule.application;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.projet_mission.shared.domain.event.ActiviteEvenement;
import com.example.projet_mission.shared.domain.event.Gravite;
import com.example.projet_mission.vehicule.application.command.AccidentCommand;
import com.example.projet_mission.vehicule.application.dto.VehiculeDto;
import com.example.projet_mission.vehicule.domain.model.Accident;
import com.example.projet_mission.vehicule.domain.model.StatutVehicule;
import com.example.projet_mission.vehicule.domain.model.Vehicule;
import com.example.projet_mission.vehicule.domain.port.VehiculeRepository;

@Service
@Transactional
public class AccidentService {

    private final VehiculeRepository repository;
    private final VehiculeFinder finder;
    private final ApplicationEventPublisher evenements;

    public AccidentService(VehiculeRepository repository, VehiculeFinder finder,
                           ApplicationEventPublisher evenements) {
        this.repository = repository;
        this.finder = finder;
        this.evenements = evenements;
    }

    public VehiculeDto ajouter(Long vehiculeId, AccidentCommand cmd) {
        Vehicule vehicule = finder.charger(vehiculeId);
        StatutVehicule statutAvant = vehicule.getStatut();
        Accident accident = new Accident(
                null,
                vehiculeId,
                cmd.type(),
                cmd.description(),
                cmd.dateAccident(),
                cmd.lieu(),
                cmd.constat(),
                cmd.responsable(),
                cmd.numeroDossier(),
                cmd.rapport(),
                cmd.assureur(),
                cmd.montantDommages());
        vehicule.ajouterAccident(accident);
        VehiculeDto dto = saveAndMap(vehicule);

        String suite = vehicule.getStatut() != statutAvant
                ? " — véhicule placé en maintenance" : "";
        evenements.publishEvent(new ActiviteEvenement(
                "ACCIDENT_DECLARE", Gravite.URGENT,
                "Accident (" + cmd.type().getLibelle() + ") déclaré sur le véhicule "
                        + vehicule.getImmatriculation() + " à " + cmd.lieu() + suite,
                "VEHICULE", vehiculeId));
        return dto;
    }

    public VehiculeDto supprimer(Long vehiculeId, Long accidentId) {
        Vehicule vehicule = finder.charger(vehiculeId);
        vehicule.supprimerAccident(accidentId);
        VehiculeDto dto = saveAndMap(vehicule);
        evenements.publishEvent(new ActiviteEvenement(
                "ACCIDENT_SUPPRIME", Gravite.ATTENTION,
                "Un accident a été supprimé de l'historique du véhicule "
                        + vehicule.getImmatriculation(),
                "VEHICULE", vehiculeId));
        return dto;
    }

    private VehiculeDto saveAndMap(Vehicule vehicule) {
        return VehiculeDto.from(repository.save(vehicule));
    }
}
