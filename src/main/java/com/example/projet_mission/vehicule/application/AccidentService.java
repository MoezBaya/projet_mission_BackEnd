package com.example.projet_mission.vehicule.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.projet_mission.vehicule.application.command.AccidentCommand;
import com.example.projet_mission.vehicule.application.dto.VehiculeDto;
import com.example.projet_mission.vehicule.domain.model.Accident;
import com.example.projet_mission.vehicule.domain.model.Vehicule;
import com.example.projet_mission.vehicule.domain.port.VehiculeRepository;

@Service
@Transactional
public class AccidentService {

    private final VehiculeRepository repository;
    private final VehiculeFinder finder;

    public AccidentService(VehiculeRepository repository, VehiculeFinder finder) {
        this.repository = repository;
        this.finder = finder;
    }

    public VehiculeDto ajouter(Long vehiculeId, AccidentCommand cmd) {
        Vehicule vehicule = finder.charger(vehiculeId);
        Accident accident = new Accident(
                vehiculeId,
                cmd.type(),
                cmd.description(),
                cmd.dateAccident(),
                cmd.lieu(),
                cmd.constat(),
                cmd.responsable(),
                cmd.numeroDossier(),
                cmd.rapport());
        vehicule.ajouterAccident(accident);
        return saveAndMap(vehicule);
    }

    public VehiculeDto supprimer(Long vehiculeId, Long accidentId) {
        Vehicule vehicule = finder.charger(vehiculeId);
        vehicule.supprimerAccident(accidentId);
        return saveAndMap(vehicule);
    }

    private VehiculeDto saveAndMap(Vehicule vehicule) {
        return VehiculeDto.from(repository.save(vehicule));
    }
}
