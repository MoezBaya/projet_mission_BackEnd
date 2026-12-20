package com.example.projet_mission.vehicule.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.example.projet_mission.vehicule.domain.model.Vehicule;
import com.example.projet_mission.vehicule.domain.port.VehiculeRepository;

@Component
public class VehiculeRepositoryAdapter implements VehiculeRepository {

    private final VehiculeJpaRepository jpa;
    private final VehiculeMapper mapper;

    public VehiculeRepositoryAdapter(VehiculeJpaRepository jpa, VehiculeMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public Vehicule save(Vehicule vehicule) {
        VehiculeJpaEntity entity = mapper.toEntity(vehicule);
        VehiculeJpaEntity saved = jpa.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Vehicule> findById(Long id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Vehicule> findAll() {
        return jpa.findAll().stream().map(mapper::toDomain).toList();
    }


    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public boolean existsByImmatriculation(String immatriculation, Long idExclu) {
        return jpa.existsByImmatriculation(immatriculation, idExclu);
    }
}