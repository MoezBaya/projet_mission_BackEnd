package com.example.projet_mission.vehicule.application.dto;

import java.time.LocalDate;

import com.example.projet_mission.vehicule.domain.model.Document;
import com.example.projet_mission.vehicule.domain.model.NiveauAlerte;
import com.example.projet_mission.vehicule.domain.model.TypeDocument;

public record DocumentDto(
        Long id,
        TypeDocument type,
        String libelleType,
        String numero,
        LocalDate dateEmission,
        LocalDate dateExpiration,
        String fichier,
        String organisme,
        boolean expire,
        boolean expireBientot,
        Long joursRestants,
        NiveauAlerte niveauAlerte
) {
    public static DocumentDto from(Document d) {
        return new DocumentDto(
                d.getId(),
                d.getType(),
                d.getType().getLibelle(),
                d.getNumero(),
                d.getDateEmission(),
                d.getDateExpiration(),
                d.getFichier(),
                d.getOrganisme(),
                d.estExpire(),
                d.expireBientot(30),
                d.joursRestants(),
                d.niveauAlerte());
    }
}
