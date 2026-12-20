package com.example.projet_mission.notification.application.dto;

import java.time.LocalDateTime;

import com.example.projet_mission.notification.domain.model.Notification;
import com.example.projet_mission.notification.domain.model.TypeNotification;

public record NotificationDto(
        Long id,
        Long destinataireId,
        TypeNotification type,
        String message,
        boolean lue,
        LocalDateTime dateCreation,
        LocalDateTime dateLecture
) {
    public static NotificationDto from(Notification n) {
        return new NotificationDto(
                n.getId(),
                n.getDestinataireId(),
                n.getType(),
                n.getMessage(),
                n.isLue(),
                n.getDateCreation(),
                n.getDateLecture());
    }
}
