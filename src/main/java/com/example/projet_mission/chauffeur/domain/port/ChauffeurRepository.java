package com.example.projet_mission.chauffeur.domain.port;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.example.projet_mission.chauffeur.domain.model.Chauffeur;

public interface ChauffeurRepository {

    Chauffeur save(Chauffeur chauffeur);

    Optional<Chauffeur> findById(Long id);

    Page<Chauffeur> findAll(Pageable pageable);

    void deleteById(Long id);

    boolean existsByUtilisateurId(Long utilisateurId, Long idExclu);

}
