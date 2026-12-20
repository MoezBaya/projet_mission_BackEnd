package com.example.projet_mission.notification.infrastructure.persistence;

import org.springframework.stereotype.Component;

import com.example.projet_mission.notification.domain.model.Notification;

@Component
class NotificationMapper {

    NotificationJpaEntity toEntity(Notification n) {
        NotificationJpaEntity e = new NotificationJpaEntity();
        e.setId(n.getId());
        e.setDestinataireId(n.getDestinataireId());
        e.setType(n.getType());
        e.setMessage(n.getMessage());
        e.setLue(n.isLue());
        e.setDateCreation(n.getDateCreation());
        e.setDateLecture(n.getDateLecture());
        return e;
    }

    Notification toDomain(NotificationJpaEntity e) {
        return new Notification(
                e.getId(),
                e.getDestinataireId(),
                e.getType(),
                e.getMessage(),
                e.isLue(),
                e.getDateCreation(),
                e.getDateLecture());
    }
}