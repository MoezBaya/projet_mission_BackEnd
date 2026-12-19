package com.example.projet_mission.chauffeur.domain.port;

import java.io.InputStream;

public interface PermisOcrPort {

    String extraireTexte(InputStream image, String contentType);
}
