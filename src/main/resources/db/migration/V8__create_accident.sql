-- V8 : Table accident
CREATE TABLE IF NOT EXISTS accident (
                                        id              BIGINT       NOT NULL AUTO_INCREMENT,
                                        vehicule_id     BIGINT       NOT NULL,
                                        type            VARCHAR(30)  NOT NULL,
    description     VARCHAR(500) NOT NULL,
    date_accident   DATE         NOT NULL,
    lieu            VARCHAR(200) NOT NULL,
    constat         VARCHAR(500) NULL,
    responsable     BOOLEAN      NOT NULL DEFAULT FALSE,
    numero_dossier  VARCHAR(50)  NULL,
    rapport         VARCHAR(500) NULL,
    PRIMARY KEY (id),
    KEY idx_accident_vehicule (vehicule_id),
    KEY idx_accident_date (date_accident),
    CONSTRAINT fk_accident_vehicule FOREIGN KEY (vehicule_id)
    REFERENCES vehicule (id) ON DELETE CASCADE
    ) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;