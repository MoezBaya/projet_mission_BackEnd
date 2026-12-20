package com.example.projet_mission.vehicule.domain.model;

import java.util.Arrays;


public enum ModeleVehicule {

    // ─── HYUNDAI ───
    HYUNDAI_GRAND_I10("Grand i10", MarqueVehicule.HYUNDAI),
    HYUNDAI_I20("i20", MarqueVehicule.HYUNDAI),
    HYUNDAI_TUCSON("Tucson", MarqueVehicule.HYUNDAI),
    HYUNDAI_BAYON("Bayon", MarqueVehicule.HYUNDAI),
    HYUNDAI_IONIQ_2("Ioniq 2", MarqueVehicule.HYUNDAI),

    // ─── KIA ───
    KIA_PICANTO("Picanto", MarqueVehicule.KIA),
    KIA_RIO("Rio", MarqueVehicule.KIA),
    KIA_CEED("Ceed", MarqueVehicule.KIA),
    KIA_EV3("EV3", MarqueVehicule.KIA),
    KIA_EV9("EV9", MarqueVehicule.KIA),

    // ─── TOYOTA ───
    TOYOTA_YARIS("Yaris", MarqueVehicule.TOYOTA),
    TOYOTA_COROLLA("Corolla", MarqueVehicule.TOYOTA),
    TOYOTA_HILUX("Hilux", MarqueVehicule.TOYOTA),
    TOYOTA_AYGO_X("Aygo X", MarqueVehicule.TOYOTA),
    TOYOTA_GR_GT("GR GT", MarqueVehicule.TOYOTA),

    // ─── SUZUKI ───
    SUZUKI_CELERIO("Celerio", MarqueVehicule.SUZUKI),
    SUZUKI_VITARA("Vitara", MarqueVehicule.SUZUKI),
    SUZUKI_IGNIS("Ignis", MarqueVehicule.SUZUKI),

    // ─── ISUZU ───
    ISUZU_DMAX("D-Max", MarqueVehicule.ISUZU),

    // ─── MITSUBISHI ───
    MITSUBISHI_ATTRAGE("Attrage", MarqueVehicule.MITSUBISHI),

    // ─── CHERY ───
    CHERY_TIGGO_1X("Tiggo 1X", MarqueVehicule.CHERY),
    CHERY_QQ("QQ", MarqueVehicule.CHERY),

    // ─── BYD ───
    BYD_ATTO_8("Atto 8", MarqueVehicule.BYD),
    BYD_SEAL_U("Seal U", MarqueVehicule.BYD),

    // ─── MG ───
    MG_ZS("ZS", MarqueVehicule.MG),
    MG3("MG3", MarqueVehicule.MG),

    // ─── RENAULT ───
    RENAULT_CLIO("Clio", MarqueVehicule.RENAULT),
    RENAULT_KANGOO("Kangoo", MarqueVehicule.RENAULT),
    RENAULT_KWID("Kwid", MarqueVehicule.RENAULT),
    RENAULT_AUSTRAL("Austral", MarqueVehicule.RENAULT),

    // ─── PEUGEOT ───
    PEUGEOT_208("208", MarqueVehicule.PEUGEOT),
    PEUGEOT_PARTNER("Partner", MarqueVehicule.PEUGEOT),
    PEUGEOT_RCZ("RCZ", MarqueVehicule.PEUGEOT),

    // ─── CITROEN ───
    CITROEN_C3("C3", MarqueVehicule.CITROEN),
    CITROEN_BERLINGO("Berlingo", MarqueVehicule.CITROEN),
    CITROEN_C5_AIRCROSS("C5 Aircross", MarqueVehicule.CITROEN),

    // ─── DACIA ───
    DACIA_SANDERO("Sandero", MarqueVehicule.DACIA),
    DACIA_DUSTER("Duster", MarqueVehicule.DACIA),
    DACIA_SPRING("Spring", MarqueVehicule.DACIA),
    DACIA_JOGGER("Jogger", MarqueVehicule.DACIA),

    // ─── FIAT ───
    FIAT_PANDA("Panda", MarqueVehicule.FIAT),
    FIAT_TIPO("Tipo", MarqueVehicule.FIAT),
    FIAT_500("500", MarqueVehicule.FIAT),
    FIAT_500X("500X", MarqueVehicule.FIAT),

    // ─── VOLKSWAGEN ───
    VW_CADDY("Caddy", MarqueVehicule.VOLKSWAGEN),
    VW_GOLF("Golf", MarqueVehicule.VOLKSWAGEN),
    VW_T_ROC("T-Roc", MarqueVehicule.VOLKSWAGEN),

    // ─── BMW ───
    BMW_SERIE_1("Série 1", MarqueVehicule.BMW),
    BMW_X3("X3", MarqueVehicule.BMW),
    BMW_X4("X4", MarqueVehicule.BMW),
    BMW_I3("i3", MarqueVehicule.BMW),

    // ─── MERCEDES ───
    MERCEDES_CLASSE_C("Classe C", MarqueVehicule.MERCEDES),
    MERCEDES_GLA("GLA", MarqueVehicule.MERCEDES),
    MERCEDES_GLC("GLC", MarqueVehicule.MERCEDES),

    // ─── AUDI ───
    AUDI_Q3("Q3", MarqueVehicule.AUDI),
    AUDI_RS3("RS 3", MarqueVehicule.AUDI),

    // ─── OPEL ───
    OPEL_CORSA("Corsa", MarqueVehicule.OPEL),
    OPEL_GRANDLAND("Grandland X", MarqueVehicule.OPEL),

    // ─── FORD ───
    FORD_KUGA("Kuga", MarqueVehicule.FORD),
    FORD_MUSTANG("Mustang", MarqueVehicule.FORD),

    // ─── AUTRE ───
    AUTRE("Autre", MarqueVehicule.AUTRE);

    private final String libelle;
    private final MarqueVehicule marque;

    ModeleVehicule(String libelle, MarqueVehicule marque) {
        this.libelle = libelle;
        this.marque = marque;
    }

    public String getLibelle() {
        return libelle;
    }

    public MarqueVehicule getMarque() {
        return marque;
    }

    public static ModeleVehicule depuis(String valeur) {
        if (valeur == null || valeur.isBlank()) return AUTRE;
        return Arrays.stream(values())
                .filter(m -> m.libelle.equalsIgnoreCase(valeur.trim())
                        || m.name().equalsIgnoreCase(valeur.trim()))
                .findFirst()
                .orElse(AUTRE);
    }
}
