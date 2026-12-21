package com.example.projet_mission.notification.domain.port;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.example.projet_mission.notification.domain.model.Notification;

public interface NotificationRepository {

    Notification save(Notification notification);

    Optional<Notification> findById(Long id);

    Page<Notification> findByDestinataireId(Long destinataireId, Pageable pageable);

    long countByDestinataireIdAndLueFalse(Long destinataireId);

    boolean existsByDestinataireIdAndCleDedup(Long destinataireId, String cleDedup);

    List<Notification> findByDestinataireIdAndLueFalse(Long destinataireId);

    void deleteById(Long id);
}
