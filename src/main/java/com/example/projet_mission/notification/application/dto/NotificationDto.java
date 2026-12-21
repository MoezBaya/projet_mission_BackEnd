package com.example.projet_mission.notification.application.dto;

import java.time.LocalDateTime;

import com.example.projet_mission.notification.domain.model.Notification;
import com.example.projet_mission.notification.domain.model.TypeNotification;
import com.example.projet_mission.shared.domain.event.Gravite;

public record NotificationDto(
        Long id,
        Long destinataireId,
        TypeNotification type,
        String message,
        Gravite gravite,
        boolean lue,
        LocalDateTime dateCreation,
        LocalDateTime dateLecture,
        String referenceType,
        Long referenceId
) {
    public static NotificationDto from(Notification n) {
        return new NotificationDto(
                n.getId(),
                n.getDestinataireId(),
                n.getType(),
                n.getMessage(),
                n.getGravite(),
                n.isLue(),
                n.getDateCreation(),
                n.getDateLecture(),
                n.getReferenceType(),
                n.getReferenceId());
    }
}
