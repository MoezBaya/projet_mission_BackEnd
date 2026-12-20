-- V9 : Table mission
CREATE TABLE IF NOT EXISTS mission (
                                       id              BIGINT       NOT NULL AUTO_INCREMENT,
                                       vehicule_id     BIGINT       NOT NULL,
                                       chauffeur_id    BIGINT       NOT NULL,
                                       date_debut      DATE         NOT NULL,
                                       date_fin        DATE         NOT NULL,
                                       statut          VARCHAR(30)  NOT NULL DEFAULT 'PLANIFIEE',
    description     VARCHAR(500) NULL,
    date_creation   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_mission_vehicule (vehicule_id),
    KEY idx_mission_chauffeur (chauffeur_id),
    KEY idx_mission_statut (statut),
    CONSTRAINT fk_mission_vehicule FOREIGN KEY (vehicule_id)
    REFERENCES vehicule (id) ON DELETE RESTRICT,
    CONSTRAINT fk_mission_chauffeur FOREIGN KEY (chauffeur_id)
    REFERENCES chauffeur (id) ON DELETE RESTRICT
    ) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;