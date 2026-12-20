-- V3 : Table chauffeur
CREATE TABLE IF NOT EXISTS chauffeur (
                                         id                     BIGINT       NOT NULL AUTO_INCREMENT,
                                         utilisateur_id         BIGINT       NOT NULL,
                                         numero_permis          VARCHAR(30)  NOT NULL,
    categorie_permis       VARCHAR(10)  NOT NULL,
    date_expiration_permis DATE         NOT NULL,
    disponible             BOOLEAN      NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    UNIQUE KEY uk_chauffeur_utilisateur (utilisateur_id),
    UNIQUE KEY uk_chauffeur_numero_permis (numero_permis),
    CONSTRAINT fk_chauffeur_utilisateur FOREIGN KEY (utilisateur_id)
    REFERENCES utilisateur (id) ON DELETE CASCADE
    ) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;