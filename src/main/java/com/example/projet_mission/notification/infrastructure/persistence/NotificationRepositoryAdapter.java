package com.example.projet_mission.notification.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.example.projet_mission.notification.domain.model.Notification;
import com.example.projet_mission.notification.domain.port.NotificationRepository;

@Component
public class NotificationRepositoryAdapter implements NotificationRepository {

    private final NotificationJpaRepository jpa;
    private final NotificationMapper mapper;

    public NotificationRepositoryAdapter(NotificationJpaRepository jpa,
                                         NotificationMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public Notification save(Notification notification) {
        NotificationJpaEntity entity = mapper.toEntity(notification);
        NotificationJpaEntity saved = jpa.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Notification> findById(Long id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public Page<Notification> findByDestinataireId(Long destinataireId, Pageable pageable) {
        return jpa.findByDestinataireId(destinataireId, pageable)
                .map(mapper::toDomain);
    }

    @Override
    public long countByDestinataireIdAndLueFalse(Long destinataireId) {
        return jpa.countByDestinataireIdAndLueFalse(destinataireId);
    }

    @Override
    public boolean existsByDestinataireIdAndCleDedup(Long destinataireId, String cleDedup) {
        return jpa.existsByDestinataireIdAndCleDedup(destinataireId, cleDedup);
    }

    @Override
    public List<Notification> findByDestinataireIdAndLueFalse(Long destinataireId) {
        return jpa.findByDestinataireIdAndLueFalse(destinataireId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }
}
