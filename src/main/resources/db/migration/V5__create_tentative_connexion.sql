-- V5 : Table tentative_connexion
CREATE TABLE IF NOT EXISTS tentative_connexion (
                                                   id                    BIGINT       NOT NULL AUTO_INCREMENT,
                                                   portee                VARCHAR(20)  NOT NULL,
    cle                   VARCHAR(150) NOT NULL,
    adresse_ip            VARCHAR(45)  NULL,
    nombre_echecs         INT          NOT NULL,
    derniere_tentative_le DATETIME(6)  NULL,
    verrouille_jusqua     DATETIME(6)  NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_tentative_portee_cle (portee, cle)
    ) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;