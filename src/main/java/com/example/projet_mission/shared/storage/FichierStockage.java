package com.example.projet_mission.shared.storage;

import java.util.Optional;

/** Port de stockage des fichiers téléversés. */
public interface FichierStockage {

    /** Enregistre le contenu et retourne le nom généré (jamais le nom d'origine). */
    String enregistrer(byte[] contenu, TypeFichier type);

    Optional<FichierLu> lire(String nom);

    record FichierLu(byte[] contenu, String contentType) {}
}
