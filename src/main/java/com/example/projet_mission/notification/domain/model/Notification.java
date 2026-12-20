package com.example.projet_mission.notification.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

import lombok.Getter;

@Getter
public class Notification {

    private final Long id;
    private final Long destinataireId;
    private final TypeNotification type;
    private final String message;
    private boolean lue;
    private final LocalDateTime dateCreation;
    private LocalDateTime dateLecture;

    public Notification(Long destinataireId, TypeNotification type, String message) {
        this(null, destinataireId, type, message, false, LocalDateTime.now(), null);
    }

    public Notification(Long id, Long destinataireId, TypeNotification type,
                        String message, boolean lue,
                        LocalDateTime dateCreation, LocalDateTime dateLecture) {
        this.id = id;
        this.destinataireId = Objects.requireNonNull(destinataireId,
                "Le destinataire est obligatoire");
        this.type = Objects.requireNonNull(type,
                "Le type de notification est obligatoire");
        this.message = validerMessage(message);
        this.lue = lue;
        this.dateCreation = dateCreation != null ? dateCreation : LocalDateTime.now();
        this.dateLecture = dateLecture;
    }

    public void marquerLue() {
        if (!this.lue) {
            this.lue = true;
            this.dateLecture = LocalDateTime.now();
        }
    }

    public void marquerNonLue() {
        this.lue = false;
        this.dateLecture = null;
    }

    private static String validerMessage(String message) {
        if (message == null || message.isBlank())
            throw new IllegalArgumentException("Le message est obligatoire");
        return message.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Notification that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}