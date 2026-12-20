package com.example.projet_mission.vehicule.domain.model;

import java.util.Objects;

public class CompteurData {

    private final Long kilometrage;
    private final double confiance;

    private CompteurData(Long kilometrage, double confiance) {
        this.kilometrage = kilometrage;
        this.confiance = Math.max(0.0, Math.min(1.0, confiance));
    }

    public static CompteurData avecKilometrage(long km) {
        return new CompteurData(km, 1.0);
    }

    public static CompteurData avecConfiance(long km, double confiance) {
        return new CompteurData(km, confiance);
    }

    public static CompteurData vide() {
        return new CompteurData(null, 0.0);
    }

    public Long getKilometrage() { return kilometrage; }
    public double getConfiance() { return confiance; }

    public boolean estComplet() {
        return kilometrage != null && kilometrage >= 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CompteurData that)) return false;
        return Objects.equals(kilometrage, that.kilometrage);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(kilometrage);
    }
}
