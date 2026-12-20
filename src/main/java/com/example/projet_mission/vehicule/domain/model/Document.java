package com.example.projet_mission.vehicule.domain.model;

import java.time.LocalDate;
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

    public Document(TypeDocument type, String numero, LocalDate dateEmission,
                    LocalDate dateExpiration, String fichier) {
        this(null, type, numero, dateEmission, dateExpiration, fichier);
    }

    public Document(Long id, TypeDocument type, String numero, LocalDate dateEmission,
                    LocalDate dateExpiration, String fichier) {
        this.id = id;
        this.type = Objects.requireNonNull(type, "Le type de document est obligatoire");
        this.numero = normaliserNumero(numero);
        this.dateEmission = validerDateEmission(dateEmission);
        this.dateExpiration = calculerEtValiderExpiration(dateExpiration, type, dateEmission);
        this.fichier = normaliserFichier(fichier);
    }

    public static Document creer(DocumentCommand cmd) {
        return new Document(
                cmd.type(), cmd.numero(), cmd.dateEmission(),
                cmd.dateExpiration(), cmd.fichier());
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
