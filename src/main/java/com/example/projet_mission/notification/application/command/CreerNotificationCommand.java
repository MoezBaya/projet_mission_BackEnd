package com.example.projet_mission.notification.application.command;

import com.example.projet_mission.notification.domain.model.TypeNotification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreerNotificationCommand(
        @NotNull Long destinataireId,
        @NotNull TypeNotification type,
        @NotBlank String message
) {}
