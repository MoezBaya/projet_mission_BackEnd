package com.example.projet_mission.shared.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

/**
 * Stockage sur disque. Les fichiers portent un nom aléatoire : un nom fourni
 * par le client ne touche jamais le système de fichiers (pas de traversée de chemin).
 */
@Component
public class StockageLocal implements FichierStockage {

    private static final Pattern NOM_VALIDE = Pattern.compile("^[a-f0-9]{32}\\.(jpg|png|pdf)$");

    private final Path racine;

    public StockageLocal(StockageProperties proprietes) {
        this.racine = Path.of(proprietes.dossier()).toAbsolutePath().normalize();
    }

    @Override
    public String enregistrer(byte[] contenu, TypeFichier type) {
        try {
            Files.createDirectories(racine);
            String nom = UUID.randomUUID().toString().replace("-", "") + "." + type.extension();
            Files.write(racine.resolve(nom), contenu, StandardOpenOption.CREATE_NEW);
            return nom;
        } catch (IOException e) {
            throw new IllegalStateException("Impossible d'enregistrer le fichier", e);
        }
    }

    @Override
    public Optional<FichierLu> lire(String nom) {
        if (nom == null || !NOM_VALIDE.matcher(nom).matches()) {
            return Optional.empty();
        }
        Path chemin = racine.resolve(nom).normalize();
        if (!chemin.startsWith(racine) || !Files.isRegularFile(chemin)) {
            return Optional.empty();
        }
        TypeFichier type = TypeFichier.depuisExtension(nom.substring(nom.lastIndexOf('.') + 1));
        if (type == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(new FichierLu(Files.readAllBytes(chemin), type.contentType()));
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire le fichier", e);
        }
    }
}
