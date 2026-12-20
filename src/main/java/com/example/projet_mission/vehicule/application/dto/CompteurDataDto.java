package com.example.projet_mission.vehicule.application.dto;

import com.example.projet_mission.vehicule.domain.model.CompteurData;

public record CompteurDataDto(
        Long kilometrage,
        double confiance,
        boolean complet,
        String message
) {
    public static CompteurDataDto from(CompteurData data) {
        String message;
        if (data.estComplet() && data.getConfiance() >= 0.8) {
            message = "Kilométrage extrait avec succès";
        } else if (data.estComplet()) {
            message = "Kilométrage extrait — vérifiez la valeur";
        } else {
            message = "Extraction partielle — saisissez le kilométrage manuellement";
        }
        return new CompteurDataDto(
                data.getKilometrage(),
                data.getConfiance(),
                data.estComplet(),
                message);
    }
}
