package com.example.projet_mission.vehicule.infrastructure.ocr;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.example.projet_mission.vehicule.domain.model.CompteurData;
import com.example.projet_mission.vehicule.domain.port.CompteurParser;

@Component
public class CompteurTextParser implements CompteurParser {

    // Chercher les nombres de 4 à 7 chiffres (kilométrage plausible)
    private static final Pattern KILOMETRAGE_PATTERN = Pattern.compile("\\d{4,7}");

    @Override
    public CompteurData parse(String texte) {
        if (texte == null || texte.isBlank()) {
            return CompteurData.vide();
        }

        Matcher m = KILOMETRAGE_PATTERN.matcher(texte);
        long meilleur = -1;
        int longueurMeilleur = 0;

        while (m.find()) {
            String brut = m.group();
            long valeur = Long.parseLong(brut);

            // Ignorer les valeurs absurdes
            if (valeur > 9_999_999) continue;

            // Garder le plus long nombre (le plus probable)
            if (brut.length() > longueurMeilleur) {
                meilleur = valeur;
                longueurMeilleur = brut.length();
            }
        }

        if (meilleur < 0) {
            return CompteurData.vide();
        }

        // Confiance : 1.0 si 5-6 chiffres, 0.7 sinon
        double confiance = (longueurMeilleur >= 5 && longueurMeilleur <= 6) ? 1.0 : 0.7;
        return CompteurData.avecConfiance(meilleur, confiance);
    }
}
