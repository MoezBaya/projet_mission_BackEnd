package com.example.projet_mission.notification.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

import com.example.projet_mission.shared.domain.event.Gravite;

import lombok.Getter;

@Getter
public class Notification {

    private final Long id;
    private final Long destinataireId;
    private final TypeNotification type;
    private final String message;
    private final Gravite gravite;
    private boolean lue;
    private final LocalDateTime dateCreation;
    private LocalDateTime dateLecture;
    private final String referenceType;
    private final Long referenceId;
    private final String cleDedup;

    public Notification(Long destinataireId, TypeNotification type, String message) {
        this(null, destinataireId, type, message, Gravite.INFO, false,
                LocalDateTime.now(), null, null, null, null);
    }

    public Notification(Long destinataireId, TypeNotification type, String message,
                        Gravite gravite, String referenceType, Long referenceId, String cleDedup) {
        this(null, destinataireId, type, message, gravite, false,
                LocalDateTime.now(), null, referenceType, referenceId, cleDedup);
    }

    public Notification(Long id, Long destinataireId, TypeNotification type,
                        String message, Gravite gravite, boolean lue,
                        LocalDateTime dateCreation, LocalDateTime dateLecture,
                        String referenceType, Long referenceId, String cleDedup) {
        this.id = id;
        this.destinataireId = Objects.requireNonNull(destinataireId,
                "Le destinataire est obligatoire");
        this.type = Objects.requireNonNull(type,
                "Le type de notification est obligatoire");
        this.message = validerMessage(message);
        this.gravite = gravite != null ? gravite : Gravite.INFO;
        this.lue = lue;
        this.dateCreation = dateCreation != null ? dateCreation : LocalDateTime.now();
        this.dateLecture = dateLecture;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.cleDedup = cleDedup;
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
        String m = message.trim();
        return m.length() > 500 ? m.substring(0, 497) + "..." : m;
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
