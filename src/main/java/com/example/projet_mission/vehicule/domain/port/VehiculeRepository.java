package com.example.projet_mission.vehicule.domain.port;

import java.util.List;
import java.util.Optional;

import com.example.projet_mission.vehicule.domain.model.Vehicule;

public interface VehiculeRepository {

    Vehicule save(Vehicule vehicule);

    Optional<Vehicule> findById(Long id);

    List<Vehicule> findAll();

    void deleteById(Long id);

    boolean existsByImmatriculation(String immatriculation, Long idExclu);
}
