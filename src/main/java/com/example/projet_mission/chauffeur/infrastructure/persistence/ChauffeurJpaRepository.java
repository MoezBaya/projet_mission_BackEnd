package com.example.projet_mission.chauffeur.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChauffeurJpaRepository extends JpaRepository<ChauffeurJpaEntity, Long> {

    @Query("""
            SELECT COUNT(c) > 0 FROM ChauffeurJpaEntity c
            WHERE c.utilisateurId = :utilisateurId
              AND (:idExclu IS NULL OR c.id <> :idExclu)
            """)
    boolean existsByUtilisateurId(@Param("utilisateurId") Long utilisateurId,
                                  @Param("idExclu") Long idExclu);
}
