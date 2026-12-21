package com.example.projet_mission.vehicule.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Informations lues sur un papier (carte grise, assurance, facture, constat...).
 * Tous les champs sont optionnels : l'OCR ne trouve que ce qu'il peut lire.
 */
public record PapierData(
        String numero,
        LocalDate dateEmission,
        LocalDate dateExpiration,
        String organisme,
        String immatriculation,
        String numeroChassis,
        BigDecimal montant,
        String numeroFacture,
        String garage,
        Long kilometrage,
        LocalDate dateEvenement,
        String lieu,
        String numeroDossier
) {

    public static PapierData vide() {
        return new PapierData(null, null, null, null, null, null, null,
                null, null, null, null, null, null);
    }

    /** Noms des champs effectivement trouvés, dans un ordre stable. */
    public List<String> champsTrouves() {
        List<String> trouves = new ArrayList<>();
        ajouter(trouves, "numero", numero);
        ajouter(trouves, "dateEmission", dateEmission);
        ajouter(trouves, "dateExpiration", dateExpiration);
        ajouter(trouves, "organisme", organisme);
        ajouter(trouves, "immatriculation", immatriculation);
        ajouter(trouves, "numeroChassis", numeroChassis);
        ajouter(trouves, "montant", montant);
        ajouter(trouves, "numeroFacture", numeroFacture);
        ajouter(trouves, "garage", garage);
        ajouter(trouves, "kilometrage", kilometrage);
        ajouter(trouves, "dateEvenement", dateEvenement);
        ajouter(trouves, "lieu", lieu);
        ajouter(trouves, "numeroDossier", numeroDossier);
        return trouves;
    }

    /** Part des champs attendus pour ce type de papier qui ont été trouvés (0 à 1). */
    public double confiance(TypePapier type) {
        List<String> attendus = type.champsAttendus();
        if (attendus.isEmpty()) return 0.0;
        List<String> trouves = champsTrouves();
        long ok = attendus.stream().filter(trouves::contains).count();
        return (double) ok / attendus.size();
    }

    private static void ajouter(List<String> liste, String nom, Object valeur) {
        if (valeur != null) liste.add(nom);
    }
}
