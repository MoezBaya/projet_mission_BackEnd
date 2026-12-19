package com.example.projet_mission.chauffeur.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;


@Getter
@Setter
public class Chauffeur {

    private Long id;
    private Long utilisateurId;
    private String numeroPermis;
    private String categoriePermis;
    private LocalDate datePermis;
    private boolean disponible = true;

    public void modifierPermis(String numeroPermis, String categoriePermis, LocalDate datePermis) {
        this.numeroPermis = numeroPermis;
        this.categoriePermis = categoriePermis;
        this.datePermis = datePermis;
    }
}
