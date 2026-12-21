package com.example.projet_mission.vehicule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.example.projet_mission.vehicule.domain.model.NiveauAlerte;
import com.example.projet_mission.vehicule.domain.model.PapierData;
import com.example.projet_mission.vehicule.domain.model.TypePapier;
import com.example.projet_mission.vehicule.infrastructure.ocr.PapierTextParser;

class PapierTextParserTest {

    private final PapierTextParser parser = new PapierTextParser();

    @Test
    @DisplayName("attestation d'assurance : police, assureur, du ... au ...")
    void assurance() {
        PapierData d = parser.parse(TypePapier.ASSURANCE,
                "STAR ASSURANCES\nATTESTATION D'ASSURANCE\nPolice N° 12/345678\n"
                        + "123 TUN 4567\nValable du 01/01/2026 au 31/12/2026");
        assertEquals("12/345678", d.numero());
        assertEquals("STAR Assurances", d.organisme());
        assertEquals("123 TUN 4567", d.immatriculation());
        assertEquals(LocalDate.of(2026, 1, 1), d.dateEmission());
        assertEquals(LocalDate.of(2026, 12, 31), d.dateExpiration());
    }

    @Test
    @DisplayName("tolère les confusions O/0 et l/1 de l'OCR dans les dates")
    void dateBruitee() {
        PapierData d = parser.parse(TypePapier.ASSURANCE,
                "MAGHREBIA\nPolice : 5566778\nDate d'effet : O1/O2/2O26\nÉchéance : 3l/Ol/2O27");
        assertEquals(LocalDate.of(2026, 2, 1), d.dateEmission());
        assertEquals(LocalDate.of(2027, 1, 31), d.dateExpiration());
    }

    @Test
    @DisplayName("carte grise : immatriculation, châssis, première mise en circulation")
    void carteGrise() {
        PapierData d = parser.parse(TypePapier.CARTE_GRISE,
                "CARTE GRISE N° 1234567\nN° d'immatriculation 187 TUN 2345\n"
                        + "N° de série VF1BB05CF31234567\nDate de première mise en circulation : 12/05/2019");
        assertEquals("187 TUN 2345", d.immatriculation());
        assertEquals("VF1BB05CF31234567", d.numeroChassis());
        assertEquals(LocalDate.of(2019, 5, 12), d.dateEmission());
        assertNull(d.dateExpiration());
    }

    @Test
    @DisplayName("vignette : quittance, paiement, fin d'année, montant")
    void vignette() {
        PapierData d = parser.parse(TypePapier.VIGNETTE,
                "VIGNETTE 2026\nQuittance N° 99887766\nDate de paiement : 10/01/2026\nMontant : 120,000 DT");
        assertEquals("99887766", d.numero());
        assertEquals(LocalDate.of(2026, 12, 31), d.dateExpiration());
        assertEquals(new BigDecimal("120.000"), d.montant());
    }

    @Test
    @DisplayName("facture : numéro, date, garage, total TTC, kilométrage")
    void facture() {
        PapierData d = parser.parse(TypePapier.FACTURE_ENTRETIEN,
                "GARAGE EL AMEL AUTO\nFacture N° 2026-0042\nDate : 05/04/2026\n"
                        + "Total HT 100,000\nTVA 19% 19,000\nTotal TTC 119,000\nKilométrage : 87 450 km");
        assertEquals("2026-0042", d.numeroFacture());
        assertEquals("GARAGE EL AMEL AUTO", d.garage());
        assertEquals(LocalDate.of(2026, 4, 5), d.dateEvenement());
        assertEquals(new BigDecimal("119.000"), d.montant());
        assertEquals(87450L, d.kilometrage());
    }

    @Test
    @DisplayName("constat : date, lieu, numéro de dossier")
    void constat() {
        PapierData d = parser.parse(TypePapier.CONSTAT_ACCIDENT,
                "CONSTAT AMIABLE D'ACCIDENT AUTOMOBILE\nConstat N° 2026-AA-1122\n"
                        + "Date de l'accident : 12/03/2026\nLieu : Route de Tunis, Nabeul");
        assertEquals(LocalDate.of(2026, 3, 12), d.dateEvenement());
        assertEquals("Route de Tunis, Nabeul", d.lieu());
        assertEquals("2026-AA-1122", d.numeroDossier());
    }

    @Test
    @DisplayName("texte vide : rien d'inventé")
    void vide() {
        assertEquals(0.0, parser.parse(TypePapier.ASSURANCE, "  ").confiance(TypePapier.ASSURANCE));
    }

    @Test
    @DisplayName("paliers d'alerte J-30, J-15, J-7, expiré")
    void niveaux() {
        LocalDate j = LocalDate.of(2026, 6, 1);
        assertEquals(NiveauAlerte.VALIDE, NiveauAlerte.depuis(j.plusDays(31), j));
        assertEquals(NiveauAlerte.INFO, NiveauAlerte.depuis(j.plusDays(30), j));
        assertEquals(NiveauAlerte.ATTENTION, NiveauAlerte.depuis(j.plusDays(15), j));
        assertEquals(NiveauAlerte.URGENT, NiveauAlerte.depuis(j.plusDays(7), j));
        assertEquals(NiveauAlerte.URGENT, NiveauAlerte.depuis(j, j));
        assertEquals(NiveauAlerte.EXPIRE, NiveauAlerte.depuis(j.minusDays(1), j));
    }
}
