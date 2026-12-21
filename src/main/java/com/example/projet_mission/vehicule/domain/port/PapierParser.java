package com.example.projet_mission.vehicule.domain.port;

import com.example.projet_mission.vehicule.domain.model.PapierData;
import com.example.projet_mission.vehicule.domain.model.TypePapier;

/** Transforme le texte brut d'un papier en informations structurées. */
public interface PapierParser {

    PapierData parse(TypePapier type, String texte);
}
