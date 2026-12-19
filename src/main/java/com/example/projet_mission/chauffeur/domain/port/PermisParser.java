package com.example.projet_mission.chauffeur.domain.port;

import com.example.projet_mission.chauffeur.domain.model.PermisData;

public interface PermisParser {


    PermisData parse(String texte);
}
