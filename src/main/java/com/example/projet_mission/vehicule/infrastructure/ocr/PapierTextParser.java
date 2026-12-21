package com.example.projet_mission.vehicule.infrastructure.ocr;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.example.projet_mission.vehicule.domain.model.PapierData;
import com.example.projet_mission.vehicule.domain.model.TypePapier;
import com.example.projet_mission.vehicule.domain.port.PapierParser;

/**
 * Extraction par règles (expressions régulières) des informations d'un papier
 * de véhicule à partir du texte brut de l'OCR. Le texte est bruité : le parser
 * tolère les confusions de chiffres courantes (O/0, I/1) dans les dates et
 * ne retourne que ce qu'il a pu lire, jamais une valeur devinée.
 */
@Component
public class PapierTextParser implements PapierParser {

    private static final String CHIFFRE = "[0-9OoIl|]";

    private static final Pattern DATE_NUMERIQUE = Pattern.compile(
            "(?<![0-9])(" + CHIFFRE + "{1,2})\\s*[/.\\-]\\s*(" + CHIFFRE + "{1,2})\\s*[/.\\-]\\s*((?:19|2[0Oo])"
                    + CHIFFRE + "{2})(?![0-9])");
    private static final Pattern DATE_ISO = Pattern.compile(
            "(?<![0-9])((?:19|20)[0-9]{2})-([01][0-9])-([0-3][0-9])(?![0-9])");
    private static final Pattern DATE_TEXTE = Pattern.compile(
            "(?i)(?<![0-9])([0-3]?[0-9])\\s+(janvier|f[ée]vrier|mars|avril|mai|juin|juillet|ao[uû]t|septembre|octobre|novembre|d[ée]cembre)\\s+((?:19|20)[0-9]{2})");

    private static final String LABEL_EMISSION =
            "date\\s+(?:de\\s+|d['’]\\s*)?(?:[ée]mission|effet|d[ée]livrance|d[ée]but|paiement|la\\s+visite|visite|"
                    + "premi[èe]re\\s+mise\\s+en\\s+circulation|mise\\s+en\\s+circulation|obtention)"
                    + "|[ée]mis(?:e)?\\s+le|d[ée]livr[ée]e?\\s+le|prise\\s+d['’]effet|effet\\s+le|\\bdu\\b";
    private static final String LABEL_EXPIRATION =
            "date\\s+(?:de\\s+|du\\s+|d['’]\\s*)?(?:expiration|[ée]ch[ée]ance|fin|validit[ée])"
                    + "|expire\\s+le|valable\\s+jusqu['’]?\\s*(?:au|[àa])?|valide\\s+jusqu['’]?\\s*(?:au|[àa])?"
                    + "|fin\\s+de\\s+validit[ée]|[ée]ch[ée]ance|validit[ée]|jusqu['’]?\\s*au|\\bau\\b";

    private static final Pattern IMMATRICULATION = Pattern.compile(
            "(?<![0-9A-Z])([0-9]{1,3})\\s*(TUN|TVN|TN|\u062a\u0648\u0646\u0633)\\s*([0-9]{1,4})(?![0-9])",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern IMMATRICULATION_SPECIALE = Pattern.compile(
            "(?<![0-9A-Z])([0-9]{2,6})\\s*(RS|CD|CMD|PAT)(?![A-Z0-9])", Pattern.CASE_INSENSITIVE);
    private static final Pattern VIN = Pattern.compile("(?<![A-Z0-9])([A-HJ-NPR-Z0-9]{17})(?![A-Z0-9])");

    private static final Pattern MONTANT = Pattern.compile(
            "([0-9]{1,3}(?:[ .][0-9]{3})*,[0-9]{1,3}|[0-9]+[.,][0-9]{1,3}|[0-9]+)");
    private static final Pattern KILOMETRAGE_LABEL = Pattern.compile(
            "(?i)(?:kilom[éèe]trage|compteur|\\bkm\\b)\\s*[:.\\-]?\\s*([0-9][0-9 .]{2,8}[0-9])");
    private static final Pattern KILOMETRAGE_SUFFIXE = Pattern.compile(
            "(?i)(?<![0-9])([0-9]{4,7})\\s*km\\b");

    private static final List<String[]> ASSUREURS = List.of(
            new String[]{"MAGHREBIA", "Maghrebia"},
            new String[]{"COMAR", "COMAR"},
            new String[]{"ASTREE", "Astrée"},
            new String[]{"ASTR\u00c9E", "Astrée"},
            new String[]{"LLOYD", "Lloyd Tunisien"},
            new String[]{"ZITOUNA", "Zitouna Takaful"},
            new String[]{"SALIM", "Salim Assurances"},
            new String[]{"ATTIJARI", "Attijari Assurance"},
            new String[]{"BH ASSURANCE", "BH Assurance"},
            new String[]{"BIAT ASSURANCE", "BIAT Assurances"},
            new String[]{"CTAMA", "CTAMA"},
            new String[]{"GAT", "GAT Assurances"},
            new String[]{"STAR", "STAR Assurances"},
            new String[]{"AMI", "AMI Assurances"});

    @Override
    public PapierData parse(TypePapier type, String texteBrut) {
        if (type == null || texteBrut == null || texteBrut.isBlank()) {
            return PapierData.vide();
        }
        String texte = normaliser(texteBrut);

        return switch (type) {
            case CARTE_GRISE -> parseCarteGrise(texte);
            case ASSURANCE -> parseAssurance(texte);
            case VIGNETTE -> parseVignette(texte);
            case CONTROLE_TECHNIQUE -> parseControleTechnique(texte);
            case PERMIS, AUTRE -> parseGenerique(texte);
            case FACTURE_ENTRETIEN -> parseFacture(texte);
            case CONSTAT_ACCIDENT, RAPPORT_ACCIDENT -> parseConstat(texte);
        };
    }

    // -------------------------------------------------------------------------
    // Types de papier
    // -------------------------------------------------------------------------

    private PapierData parseCarteGrise(String texte) {
        String immatriculation = immatriculation(texte);
        String numero = token(texte,
                "carte\\s+grise|certificat\\s+d['’]\\s*immatriculation|n[°º]\\s*de\\s+la\\s+carte");
        if (numero == null) numero = immatriculation;
        LocalDate[] dates = emissionEtExpiration(texte, false);
        return new PapierData(numero, dates[0], null, null, immatriculation, vin(texte),
                null, null, null, null, null, null, null);
    }

    private PapierData parseAssurance(String texte) {
        String numero = token(texte, "police|contrat|attestation");
        LocalDate[] dates = emissionEtExpiration(texte, true);
        return new PapierData(numero, dates[0], dates[1], assureur(texte), immatriculation(texte),
                null, null, null, null, null, null, null, null);
    }

    private PapierData parseVignette(String texte) {
        String numero = token(texte, "quittance|re[cç]u");
        if (numero == null) numero = token(texte, "vignette");
        LocalDate[] dates = emissionEtExpiration(texte, true);
        LocalDate expiration = dates[1];
        if (expiration == null) {
            Matcher m = Pattern.compile("(?i)(?:ann[ée]e|exercice|vignette)\\s*[:\\-]?\\s*(20[0-9]{2})").matcher(texte);
            if (m.find()) {
                expiration = LocalDate.of(Integer.parseInt(m.group(1)), 12, 31);
            }
        }
        BigDecimal montant = montant(texte, "montant|total|net\\s*[àa]\\s*payer|pay[ée]");
        return new PapierData(numero, dates[0], expiration, null, immatriculation(texte),
                null, montant, null, null, null, null, null, null);
    }

    private PapierData parseControleTechnique(String texte) {
        String numero = token(texte, "p\\.?\\s?v\\.?|proc[èe]s[\\s-]*verbal|visite|certificat|rapport|attestation");
        LocalDate[] dates = emissionEtExpiration(texte, true);
        String organisme = Pattern.compile("(?i)agence\\s+technique\\s+des\\s+transports|\\bATT\\b")
                .matcher(texte).find() ? "ATT" : null;
        return new PapierData(numero, dates[0], dates[1], organisme, immatriculation(texte),
                null, null, null, null, null, null, null, null);
    }

    private PapierData parseGenerique(String texte) {
        String numero = token(texte, "permis|n[°º]");
        LocalDate[] dates = emissionEtExpiration(texte, true);
        return new PapierData(numero, dates[0], dates[1], null, null,
                null, null, null, null, null, null, null, null);
    }

    private PapierData parseFacture(String texte) {
        String numeroFacture = token(texte, "facture|fact\\.|invoice");
        LocalDate date = dateApres(texte, "date\\s+(?:de\\s+)?(?:facture|facturation|intervention|r[ée]paration)|date|\\ble\\b", 40);
        if (date == null) {
            List<DateTrouvee> dates = dates(texte);
            if (!dates.isEmpty()) date = dates.get(0).date;
        }
        BigDecimal montant = montant(texte,
                "net\\s*[àa]\\s*payer|total\\s*ttc|montant\\s*ttc|total\\s*g[ée]n[ée]ral|total\\s*[àa]\\s*payer|total|montant");
        return new PapierData(null, null, null, null, immatriculation(texte), null,
                montant, numeroFacture, garage(texte), kilometrage(texte), date, null, null);
    }

    private PapierData parseConstat(String texte) {
        LocalDate date = dateApres(texte,
                "date\\s+(?:de\\s+l['’]\\s*)?(?:accident|sinistre)|survenu\\s+le|sinistre\\s+du|accident\\s+du|\\bdate\\b", 50);
        if (date == null) {
            List<DateTrouvee> dates = dates(texte);
            if (!dates.isEmpty()) date = dates.get(0).date;
        }
        String lieu = lieu(texte);
        String dossier = token(texte, "constat|sinistre|dossier|r[ée]f[ée]rence");
        return new PapierData(null, null, null, assureur(texte), immatriculation(texte), null,
                null, null, null, null, date, lieu, dossier);
    }

    // -------------------------------------------------------------------------
    // Dates
    // -------------------------------------------------------------------------

    private record DateTrouvee(int position, LocalDate date) {}

    /** [0] = date d'émission, [1] = date d'expiration (éventuellement null). */
    private LocalDate[] emissionEtExpiration(String texte, boolean avecExpiration) {
        LocalDate emission = dateApres(texte, LABEL_EMISSION, 50);
        LocalDate expiration = avecExpiration ? dateApres(texte, LABEL_EXPIRATION, 50) : null;

        List<DateTrouvee> toutes = dates(texte);
        if (emission == null && !toutes.isEmpty()) {
            emission = toutes.get(0).date;
            if (expiration != null && !emission.isBefore(expiration)) {
                final LocalDate limite = expiration;
                emission = toutes.stream().map(DateTrouvee::date)
                        .filter(d -> d.isBefore(limite)).min(Comparator.naturalOrder()).orElse(null);
            }
        }
        if (avecExpiration && expiration == null && toutes.size() >= 2) {
            LocalDate derniere = toutes.get(toutes.size() - 1).date;
            if (emission != null && derniere.isAfter(emission)) {
                expiration = derniere;
            }
        }
        if (emission != null && expiration != null && !expiration.isAfter(emission)) {
            expiration = null;
        }
        return new LocalDate[]{emission, expiration};
    }

    private LocalDate dateApres(String texte, String regexLabel, int fenetre) {
        List<DateTrouvee> toutes = dates(texte);
        if (toutes.isEmpty()) return null;
        Matcher m = Pattern.compile("(?i)(?:" + regexLabel + ")").matcher(texte);
        while (m.find()) {
            int fin = m.end();
            for (DateTrouvee d : toutes) {
                if (d.position >= fin && d.position <= fin + fenetre) {
                    return d.date;
                }
            }
        }
        return null;
    }

    /** Toutes les dates lisibles du texte, dans l'ordre d'apparition. */
    private List<DateTrouvee> dates(String texte) {
        List<DateTrouvee> trouvees = new ArrayList<>();

        Matcher m = DATE_NUMERIQUE.matcher(texte);
        while (m.find()) {
            LocalDate d = construire(corriger(m.group(3)), corriger(m.group(2)), corriger(m.group(1)));
            if (d != null) trouvees.add(new DateTrouvee(m.start(), d));
        }
        m = DATE_ISO.matcher(texte);
        while (m.find()) {
            LocalDate d = construire(m.group(1), m.group(2), m.group(3));
            if (d != null) trouvees.add(new DateTrouvee(m.start(), d));
        }
        m = DATE_TEXTE.matcher(texte);
        while (m.find()) {
            LocalDate d = construire(m.group(3), String.valueOf(numeroMois(m.group(2))), m.group(1));
            if (d != null) trouvees.add(new DateTrouvee(m.start(), d));
        }
        trouvees.sort(Comparator.comparingInt(DateTrouvee::position));
        return trouvees;
    }

    private static LocalDate construire(String annee, String mois, String jour) {
        try {
            int a = Integer.parseInt(annee);
            int mo = Integer.parseInt(mois);
            int j = Integer.parseInt(jour);
            if (a < 1950 || a > 2100) return null;
            return LocalDate.of(a, mo, j);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static int numeroMois(String nom) {
        String n = nom.toLowerCase(Locale.ROOT);
        if (n.startsWith("jan")) return 1;
        if (n.startsWith("f")) return 2;
        if (n.equals("mars")) return 3;
        if (n.startsWith("avr")) return 4;
        if (n.equals("mai")) return 5;
        if (n.equals("juin")) return 6;
        if (n.startsWith("juil")) return 7;
        if (n.startsWith("ao")) return 8;
        if (n.startsWith("sep")) return 9;
        if (n.startsWith("oct")) return 10;
        if (n.startsWith("nov")) return 11;
        return 12;
    }

    /** Corrige les confusions de chiffres de l'OCR (O, o -> 0 ; I, l, | -> 1). */
    private static String corriger(String s) {
        return s.replace('O', '0').replace('o', '0')
                .replace('I', '1').replace('l', '1').replace('|', '1');
    }

    // -------------------------------------------------------------------------
    // Champs
    // -------------------------------------------------------------------------

    /** Première valeur alphanumérique contenant un chiffre qui suit l'un des libellés. */
    private String token(String texte, String regexLabel) {
        Pattern p = Pattern.compile("(?i)(?:" + regexLabel + ")(?:[ \\t]+d['’][ \\t]*assurance)?[ \\t]*"
                + "(?:(?:n[ \\t]*[°º.]|num[ée]ro|n[°º]|no\\b)[ \\t]*)?"
                + "[:.\\-\\t ]*([A-Z0-9][A-Z0-9/\\-.]{3,24})");
        Matcher m = p.matcher(texte);
        int depart = 0;
        while (depart < texte.length() && m.find(depart)) {
            String valeur = nettoyerToken(m.group(1));
            boolean annee = valeur.matches("(?:19|20)[0-9]{2}");
            if (valeur.length() >= 4 && !annee && valeur.chars().anyMatch(Character::isDigit)) {
                return valeur;
            }
            depart = m.start() + 1;
        }
        return null;
    }

    private static String nettoyerToken(String valeur) {
        String v = valeur.trim();
        while (!v.isEmpty() && ".-/".indexOf(v.charAt(v.length() - 1)) >= 0) {
            v = v.substring(0, v.length() - 1);
        }
        return v.toUpperCase(Locale.ROOT);
    }

    private String immatriculation(String texte) {
        Matcher m = IMMATRICULATION.matcher(texte);
        if (m.find()) {
            return m.group(1) + " TUN " + m.group(3);
        }
        m = IMMATRICULATION_SPECIALE.matcher(texte);
        if (m.find()) {
            return m.group(1) + " " + m.group(2).toUpperCase(Locale.ROOT);
        }
        return null;
    }

    private String vin(String texte) {
        Matcher m = VIN.matcher(texte.toUpperCase(Locale.ROOT));
        while (m.find()) {
            String v = m.group(1);
            boolean chiffre = v.chars().anyMatch(Character::isDigit);
            boolean lettre = v.chars().anyMatch(Character::isLetter);
            if (chiffre && lettre) return v;
        }
        return null;
    }

    private String assureur(String texte) {
        String haut = texte.toUpperCase(Locale.ROOT);
        for (String[] a : ASSUREURS) {
            if (Pattern.compile("(?<![A-Z])" + Pattern.quote(a[0]) + "(?![A-Z])").matcher(haut).find()) {
                return a[1];
            }
        }
        return null;
    }

    /** Montant le plus fiable : après un libellé de total, sinon le plus grand montant décimal. */
    private BigDecimal montant(String texte, String regexLabels) {
        BigDecimal dernier = null;
        for (String libelle : List.of("net\\s*[àa]\\s*payer", "total\\s*ttc|montant\\s*ttc", "total\\s*g[ée]n[ée]ral|total\\s*[àa]\\s*payer", regexLabels)) {
            Matcher m = Pattern.compile("(?i)(?:" + libelle + ")[^0-9\\n]{0,25}" + MONTANT.pattern()).matcher(texte);
            while (m.find()) {
                BigDecimal v = versMontant(m.group(m.groupCount()));
                if (v != null && v.signum() > 0) dernier = v;
            }
            if (dernier != null) return dernier;
        }
        // Repli : plus grand montant avec décimales (format dinars : 3 décimales)
        Matcher m = Pattern.compile("(?<![0-9])([0-9]{1,3}(?:[ .][0-9]{3})*,[0-9]{3})(?![0-9])").matcher(texte);
        BigDecimal max = null;
        while (m.find()) {
            BigDecimal v = versMontant(m.group(1));
            if (v != null && (max == null || v.compareTo(max) > 0)) max = v;
        }
        return max;
    }

    private static BigDecimal versMontant(String brut) {
        try {
            String s = brut.replace(" ", "");
            if (s.contains(",")) {
                s = s.replace(".", "").replace(',', '.');
            }
            return new BigDecimal(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Long kilometrage(String texte) {
        Matcher m = KILOMETRAGE_LABEL.matcher(texte);
        while (m.find()) {
            Long v = versEntier(m.group(1));
            if (v != null && v > 0 && v < 2_000_000) return v;
        }
        m = KILOMETRAGE_SUFFIXE.matcher(texte);
        while (m.find()) {
            Long v = versEntier(m.group(1));
            if (v != null && v > 0 && v < 2_000_000) return v;
        }
        return null;
    }

    private static Long versEntier(String brut) {
        try {
            return Long.parseLong(brut.replaceAll("[ .]", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Raison sociale du garage : première ligne qui ressemble à une entreprise de mécanique. */
    private String garage(String texte) {
        Pattern mots = Pattern.compile(
                "(?i)\\b(garage|atelier|auto|station|centre|ste|soci[ée]t[ée]|sarl|m[ée]canique|carrosserie|pneu\\w*)\\b");
        String[] lignes = texte.split("\n");
        int limite = Math.min(lignes.length, 12);
        for (int i = 0; i < limite; i++) {
            String ligne = lignes[i].trim();
            if (ligne.length() >= 4 && ligne.length() <= 70 && mots.matcher(ligne).find()) {
                return ligne;
            }
        }
        return null;
    }

    private String lieu(String texte) {
        Matcher m = Pattern.compile(
                "(?i)(?:lieu\\s*(?:de\\s+l['’]\\s*(?:accident|sinistre))?|survenu\\s+[àa](?=\\s)|accident\\s+[àa](?=\\s)|endroit)\\s*[:\\-]?\\s*([^\\n]{3,80})")
                .matcher(texte);
        if (m.find()) {
            String lieu = m.group(1).trim();
            return lieu.isEmpty() ? null : lieu;
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // Normalisation
    // -------------------------------------------------------------------------

    private static String normaliser(String brut) {
        return brut
                .replace('\r', '\n')
                .replace('\u00A0', ' ')
                .replaceAll("[\\t\\x0B\\f]+", " ")
                .replaceAll(" {2,}", " ")
                .replaceAll("\\n{2,}", "\n");
    }
}
