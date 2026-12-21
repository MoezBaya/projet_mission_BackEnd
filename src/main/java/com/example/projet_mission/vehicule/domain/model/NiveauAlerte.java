package com.example.projet_mission.vehicule.domain.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Niveau d'alerte d'une échéance. Les paliers sont J-30, J-15 et J-7.
 */
public enum NiveauAlerte {
    VALIDE,
    INFO,
    ATTENTION,
    URGENT,
    EXPIRE;

    public static NiveauAlerte depuis(LocalDate echeance, LocalDate aujourdhui) {
        if (echeance == null) return VALIDE;
        long jours = ChronoUnit.DAYS.between(aujourdhui, echeance);
        if (jours < 0) return EXPIRE;
        if (jours <= 7) return URGENT;
        if (jours <= 15) return ATTENTION;
        if (jours <= 30) return INFO;
        return VALIDE;
    }

    public boolean estAlerte() {
        return this != VALIDE;
    }
}
