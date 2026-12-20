-- V6 : Table document
CREATE TABLE IF NOT EXISTS document (
                                        id              BIGINT       NOT NULL AUTO_INCREMENT,
                                        vehicule_id     BIGINT       NOT NULL,
                                        type            VARCHAR(30)  NOT NULL,
    numero          VARCHAR(100) NULL,
    date_emission   DATE         NOT NULL,
    date_expiration DATE         NULL,
    fichier         VARCHAR(500) NULL,
    PRIMARY KEY (id),
    KEY idx_document_vehicule (vehicule_id),
    KEY idx_document_type (type),
    CONSTRAINT fk_document_vehicule FOREIGN KEY (vehicule_id)
    REFERENCES vehicule (id) ON DELETE CASCADE
    ) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;