package com.example.projet_mission.chauffeur.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.example.projet_mission.chauffeur.domain.model.Chauffeur;
import com.example.projet_mission.chauffeur.domain.port.ChauffeurRepository;

@Component
public class ChauffeurRepositoryAdapter implements ChauffeurRepository {

    private final ChauffeurJpaRepository jpa;
    private final ChauffeurMapper mapper;

    public ChauffeurRepositoryAdapter(ChauffeurJpaRepository jpa, ChauffeurMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public Chauffeur save(Chauffeur chauffeur) {
        ChauffeurJpaEntity entity = mapper.toEntity(chauffeur);
        ChauffeurJpaEntity saved = jpa.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Chauffeur> findById(Long id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public Page<Chauffeur> findAll(Pageable pageable) {
        return jpa.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public boolean existsByUtilisateurId(Long utilisateurId, Long idExclu) {
        return jpa.existsByUtilisateurId(utilisateurId, idExclu);
    }

}
