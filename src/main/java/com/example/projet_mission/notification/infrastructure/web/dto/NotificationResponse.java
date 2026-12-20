package com.example.projet_mission.notification.infrastructure.web.dto;

import java.time.LocalDateTime;

import com.example.projet_mission.notification.application.dto.NotificationDto;
import com.example.projet_mission.notification.domain.model.TypeNotification;

public record NotificationResponse(
        Long id,
        TypeNotification type,
        String message,
        boolean lue,
        LocalDateTime dateCreation,
        LocalDateTime dateLecture
) {
    public static NotificationResponse from(NotificationDto dto) {
        return new NotificationResponse(
                dto.id(),
                dto.type(),
                dto.message(),
                dto.lue(),
                dto.dateCreation(),
                dto.dateLecture());
    }
}