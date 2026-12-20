package com.example.projet_mission.vehicule.domain.port;

import com.example.projet_mission.vehicule.domain.model.CompteurData;

public interface CompteurParser {

    CompteurData parse(String texte);
}
