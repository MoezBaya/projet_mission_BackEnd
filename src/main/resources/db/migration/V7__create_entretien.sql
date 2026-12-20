-- V7 : Table entretien
CREATE TABLE IF NOT EXISTS entretien (
                                         id              BIGINT       NOT NULL AUTO_INCREMENT,
                                         vehicule_id     BIGINT       NOT NULL,
                                         type            VARCHAR(30)  NOT NULL,
    description     VARCHAR(500) NOT NULL,
    date_entretien  DATE         NOT NULL,
    kilometrage     BIGINT       NOT NULL,
    garage          VARCHAR(100) NULL,
    facture         VARCHAR(500) NULL,
    PRIMARY KEY (id),
    KEY idx_entretien_vehicule (vehicule_id),
    KEY idx_entretien_date (date_entretien),
    CONSTRAINT fk_entretien_vehicule FOREIGN KEY (vehicule_id)
    REFERENCES vehicule (id) ON DELETE CASCADE
    ) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;