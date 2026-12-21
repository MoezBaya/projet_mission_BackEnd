package com.example.projet_mission.notification.infrastructure.persistence;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationJpaRepository extends JpaRepository<NotificationJpaEntity, Long> {

    Page<NotificationJpaEntity> findByDestinataireId(Long destinataireId, Pageable pageable);

    long countByDestinataireIdAndLueFalse(Long destinataireId);

    boolean existsByDestinataireIdAndCleDedup(Long destinataireId, String cleDedup);

    List<NotificationJpaEntity> findByDestinataireIdAndLueFalse(Long destinataireId);
}