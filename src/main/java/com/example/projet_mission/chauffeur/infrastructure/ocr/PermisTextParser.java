package com.example.projet_mission.chauffeur.infrastructure.ocr;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.example.projet_mission.chauffeur.domain.model.PermisData;
import com.example.projet_mission.chauffeur.domain.port.PermisParser;


@Component
public class PermisTextParser implements PermisParser {

    private static final Pattern CIN = Pattern.compile("\\b\\d{8}\\b");
    private static final Pattern DATE = Pattern.compile(
            "\\b(\\d{2})[/-](\\d{2})[/-](\\d{4})\\b");
    private static final Pattern NUMERO_PERMIS = Pattern.compile(
            "(?i)permis\\s*(?:n[°o]?|numero)?\\s*[:\\s]\\s*([A-Z0-9-]{5,30})");
    private static final Pattern CATEGORIE = Pattern.compile(
            "(?i)cat[eé]gorie\\s*[:\\s]\\s*([A-Z]{1,3}(?:[/,][A-Z]{1,3})*)");
    private static final Pattern NOM = Pattern.compile(
            "(?i)nom\\s*[:\\s]\\s*([A-ZÀ-Ÿ\\s-]{2,50})");
    private static final Pattern PRENOM = Pattern.compile(
            "(?i)pr[eé]nom\\s*[:\\s]\\s*([A-ZÀ-Ÿ\\s-]{2,50})");

    @Override
    public PermisData parse(String texte) {
        if (texte == null || texte.isBlank()) {
            return new PermisData(null, null, null, null, null, null);
        }

        return new PermisData(
                extraire(NOM, texte, 1),
                extraire(PRENOM, texte, 1),
                extraire(CIN, texte, 0),
                extraire(NUMERO_PERMIS, texte, 1),
                extraire(CATEGORIE, texte, 1),
                extraireDate(texte));
    }

    private String extraire(Pattern p, String texte, int groupe) {
        Matcher m = p.matcher(texte);
        return m.find() ? m.group(groupe).trim() : null;
    }

    private LocalDate extraireDate(String texte) {
        Matcher m = DATE.matcher(texte);
        if (!m.find()) return null;
        try {
            // Format DD/MM/YYYY
            return LocalDate.parse(m.group(0),
                    DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (Exception e) {
            try {
                return LocalDate.parse(m.group(0),
                        DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            } catch (Exception e2) {
                return null;
            }
        }
    }
}
