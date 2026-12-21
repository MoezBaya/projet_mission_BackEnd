package com.example.projet_mission.notification.infrastructure.web.dto;

import java.time.LocalDateTime;

import com.example.projet_mission.notification.application.dto.NotificationDto;
import com.example.projet_mission.notification.domain.model.TypeNotification;
import com.example.projet_mission.shared.domain.event.Gravite;

public record NotificationResponse(
        Long id,
        TypeNotification type,
        String message,
        Gravite gravite,
        boolean lue,
        LocalDateTime dateCreation,
        LocalDateTime dateLecture,
        String referenceType,
        Long referenceId
) {
    public static NotificationResponse from(NotificationDto dto) {
        return new NotificationResponse(
                dto.id(),
                dto.type(),
                dto.message(),
                dto.gravite(),
                dto.lue(),
                dto.dateCreation(),
                dto.dateLecture(),
                dto.referenceType(),
                dto.referenceId());
    }
}
