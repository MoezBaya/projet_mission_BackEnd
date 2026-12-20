package com.example.projet_mission.vehicule.domain.port;

import java.io.InputStream;

public interface CompteurOcrPort {

    String extraireTexte(InputStream image, String contentType);
}
