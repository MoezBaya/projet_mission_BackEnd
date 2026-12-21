package com.example.projet_mission.vehicule.domain.port;

/** Lecture du texte d'une photo de papier (JPEG ou PNG). */
public interface PapierOcrPort {

    String extraireTexte(byte[] image);
}
