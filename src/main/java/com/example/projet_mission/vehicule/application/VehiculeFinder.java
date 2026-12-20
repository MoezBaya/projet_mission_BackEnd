package com.example.projet_mission.vehicule.application;

import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.projet_mission.shared.domain.exception.NotFoundException;
import com.example.projet_mission.vehicule.application.dto.VehiculeDto;
import com.example.projet_mission.vehicule.domain.model.Vehicule;
import com.example.projet_mission.vehicule.domain.port.VehiculeRepository;

/**
 * Composant de lecture partagé pour le domaine Véhicule.
 * Centralise charger/trouver/lister pour éviter la duplication
 * entre les services applicatifs.
 */
@Component
@Transactional(readOnly = true)
public class VehiculeFinder {

    private final VehiculeRepository repository;

    public VehiculeFinder(VehiculeRepository repository) {
        this.repository = repository;
    }

    /**
     * Charge un véhicule ou lève NotFoundException.
     */
    public Vehicule charger(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Véhicule introuvable : " + id));
    }

    public VehiculeDto trouver(Long id) {
        return VehiculeDto.from(charger(id));
    }

    public List<VehiculeDto> lister() {
        return repository.findAll().stream()
                .map(VehiculeDto::from)
                .toList();
    }
}
