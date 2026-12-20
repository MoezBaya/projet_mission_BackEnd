package com.example.projet_mission.vehicule.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.projet_mission.vehicule.application.command.EntretienCommand;
import com.example.projet_mission.vehicule.application.dto.VehiculeDto;
import com.example.projet_mission.vehicule.domain.model.Entretien;
import com.example.projet_mission.vehicule.domain.model.Vehicule;
import com.example.projet_mission.vehicule.domain.port.VehiculeRepository;

@Service
@Transactional
public class EntretienService {

    private final VehiculeRepository repository;
    private final VehiculeFinder finder;

    public EntretienService(VehiculeRepository repository, VehiculeFinder finder) {
        this.repository = repository;
        this.finder = finder;
    }

    public VehiculeDto ajouter(Long vehiculeId, EntretienCommand cmd) {
        Vehicule vehicule = finder.charger(vehiculeId);
        Entretien entretien = new Entretien(
                vehiculeId,
                cmd.type(),
                cmd.description(),
                cmd.dateEntretien(),
                cmd.kilometrage(),
                cmd.garage(),
                cmd.facture());
        vehicule.ajouterEntretien(entretien);
        return saveAndMap(vehicule);
    }

    public VehiculeDto supprimer(Long vehiculeId, Long entretienId) {
        Vehicule vehicule = finder.charger(vehiculeId);
        vehicule.supprimerEntretien(entretienId);
        return saveAndMap(vehicule);
    }

    private VehiculeDto saveAndMap(Vehicule vehicule) {
        return VehiculeDto.from(repository.save(vehicule));
    }
}
