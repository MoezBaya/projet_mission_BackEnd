-- V2 : Table vehicule
CREATE TABLE IF NOT EXISTS vehicule (
                                        id              BIGINT      NOT NULL AUTO_INCREMENT,
                                        immatriculation VARCHAR(20) NOT NULL,
    marque          VARCHAR(50) NOT NULL,
    modele          VARCHAR(50) NOT NULL,
    capacite        INT         NOT NULL,
    kilometrage     BIGINT      NOT NULL,
    statut          VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_vehicule_immatriculation (immatriculation)
    ) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
