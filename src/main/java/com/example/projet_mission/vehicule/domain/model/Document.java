package com.example.projet_mission.vehicule.domain.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import com.example.projet_mission.vehicule.application.command.DocumentCommand;
import lombok.Getter;

@Getter
public class Document {

    private final Long id;
    private final TypeDocument type;
    private final String numero;
    private final LocalDate dateEmission;
    private final LocalDate dateExpiration;
    private final String fichier;
    private final String organisme;

    public Document(TypeDocument type, String numero, LocalDate dateEmission,
                    LocalDate dateExpiration, String fichier) {
        this(null, type, numero, dateEmission, dateExpiration, fichier);
    }

    public Document(Long id, TypeDocument type, String numero, LocalDate dateEmission,
                    LocalDate dateExpiration, String fichier) {
        this(id, type, numero, dateEmission, dateExpiration, fichier, null);
    }

    public Document(Long id, TypeDocument type, String numero, LocalDate dateEmission,
                    LocalDate dateExpiration, String fichier, String organisme) {
        this.id = id;
        this.type = Objects.requireNonNull(type, "Le type de document est obligatoire");
        this.numero = normaliserNumero(numero);
        this.dateEmission = validerDateEmission(dateEmission);
        this.dateExpiration = calculerEtValiderExpiration(dateExpiration, type, dateEmission);
        this.fichier = normaliserFichier(fichier);
        this.organisme = normaliserNumero(organisme);
    }

    public static Document creer(DocumentCommand cmd) {
        return new Document(
                null, cmd.type(), cmd.numero(), cmd.dateEmission(),
                cmd.dateExpiration(), cmd.fichier(), cmd.organisme());
    }

    public boolean estExpire(LocalDate date) {
        return dateExpiration != null && date.isAfter(dateExpiration);
    }

    public boolean estExpire() {
        return estExpire(LocalDate.now());
    }

    public boolean expireBientot(int jours) {
        if (dateExpiration == null) return false;
        LocalDate seuil = LocalDate.now().plusDays(jours);
        return !estExpire() && !dateExpiration.isAfter(seuil);
    }

    /** Nombre de jours avant l'expiration (négatif si expiré), null si pas d'expiration. */
    public Long joursRestants() {
        if (dateExpiration == null) return null;
        return ChronoUnit.DAYS.between(LocalDate.now(), dateExpiration);
    }

    public NiveauAlerte niveauAlerte() {
        return NiveauAlerte.depuis(dateExpiration, LocalDate.now());
    }

    private static String normaliserNumero(String numero) {
        return (numero == null || numero.isBlank()) ? null : numero.trim();
    }

    private static LocalDate validerDateEmission(LocalDate dateEmission) {
        if (dateEmission == null) {
            throw new IllegalArgumentException("La date d'émission est obligatoire");
        }
        if (dateEmission.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La date d'émission ne peut pas être dans le futur");
        }
        return dateEmission;
    }

    private static LocalDate calculerEtValiderExpiration(LocalDate expiration,
                                                         TypeDocument type,
                                                         LocalDate emission) {
        if (expiration == null) {
            if (type.aExpiration()) {
                return emission.plusMonths(type.getDureeValiditeMois());
            }
            return null;
        }
        if (!type.aExpiration()) {
            throw new IllegalArgumentException(
                    "Le type " + type + " n'a pas de date d'expiration");
        }
        if (expiration.isBefore(emission)) {
            throw new IllegalArgumentException(
                    "La date d'expiration ne peut pas être avant la date d'émission");
        }
        return expiration;
    }

    private static String normaliserFichier(String fichier) {
        if (fichier != null && fichier.isBlank()) {
            throw new IllegalArgumentException("Le chemin du fichier ne peut pas être vide");
        }
        return fichier;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Document that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
