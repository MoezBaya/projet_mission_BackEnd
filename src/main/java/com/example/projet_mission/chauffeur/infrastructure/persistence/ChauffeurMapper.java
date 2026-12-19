package com.example.projet_mission.chauffeur.infrastructure.persistence;

import org.springframework.stereotype.Component;

import com.example.projet_mission.chauffeur.domain.model.Chauffeur;

/**
 * Mapper domaine ↔ entité JPA.
 * Package-private : réservé au {@link ChauffeurRepositoryAdapter}.
 */
@Component
class ChauffeurMapper {

    ChauffeurJpaEntity toEntity(Chauffeur c) {
        ChauffeurJpaEntity e = new ChauffeurJpaEntity();
        e.setId(c.getId());
        e.setUtilisateurId(c.getUtilisateurId());
        e.setNumeroPermis(c.getNumeroPermis());
        e.setCategoriePermis(c.getCategoriePermis());
        e.setDateExpirationPermis(c.getDateExpirationPermis());
        e.setDisponible(c.isDisponible());
        return e;
    }

    Chauffeur toDomain(ChauffeurJpaEntity e) {
        return new Chauffeur(
                e.getId(),
                e.getUtilisateurId(),
                e.getNumeroPermis(),
                e.getCategoriePermis(),
                e.getDateExpirationPermis(),
                e.isDisponible());
    }
}