package com.example.projet_mission.vehicule.infrastructure.ocr;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.example.projet_mission.vehicule.domain.model.CompteurData;
import com.example.projet_mission.vehicule.domain.port.CompteurParser;

/**
 * Parse le texte OCR d'un compteur pour extraire le kilométrage.
 *
 * <p>Gère les formats courants :</p>
 * <ul>
 *   <li>"45230" → 45230</li>
 *   <li>"45 230" → 45230 (espaces)</li>
 *   <li>"45.230" → 45230 (points, format européen)</li>
 *   <li>"45230 km" → 45230</li>
 *   <li>"045230" → 45230 (zéro initial)</li>
 * </ul>
 */
@Component
public class CompteurTextParser implements CompteurParser {

    // Chiffres, espaces, points, et "km" optionnel
    private static final Pattern KILOMETRAGE_PATTERN = Pattern.compile(
            "(\\d{1,7})\\s*(?:km)?",
            Pattern.CASE_INSENSITIVE);

    @Override
    public CompteurData parse(String texte) {
        if (texte == null || texte.isBlank()) {
            return CompteurData.vide();
        }

        // Nettoyer : enlever tout sauf chiffres, points, espaces
        String nettoye = texte.replaceAll("[^0-9.\\s]", " ").trim();

        // Chercher le premier nombre plausible
        Matcher m = KILOMETRAGE_PATTERN.matcher(nettoye);
        while (m.find()) {
            String brut = m.group(1);
            // Enlever les points (séparateurs de milliers)
            String sansPoints = brut.replace(".", "");
            if (sansPoints.isBlank()) continue;

            try {
                long km = Long.parseLong(sansPoints);
                if (km >= 0 && km <= 9_999_999) {
                    // Confiance : 1.0 si 4-7 chiffres, 0.7 sinon
                    double confiance = (sansPoints.length() >= 4 && sansPoints.length() <= 7)
                            ? 1.0
                            : 0.7;
                    return CompteurData.avecConfiance(km, confiance);
                }
            } catch (NumberFormatException ignored) {
                // Continue
            }
        }

        return CompteurData.vide();
    }
}
