-- V10 : Table notification
CREATE TABLE IF NOT EXISTS notification (
                                            id                BIGINT       NOT NULL AUTO_INCREMENT,
                                            destinataire_id   BIGINT       NOT NULL,
                                            type              VARCHAR(50)  NOT NULL,
    message           VARCHAR(500) NOT NULL,
    lue               BOOLEAN      NOT NULL DEFAULT FALSE,
    date_creation     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_lecture      TIMESTAMP    NULL,
    reference_id      BIGINT       NULL,
    reference_type    VARCHAR(50)  NULL,
    PRIMARY KEY (id),
    KEY idx_notification_destinataire (destinataire_id),
    KEY idx_notification_lue (lue),
    KEY idx_notification_date (date_creation),
    CONSTRAINT fk_notification_destinataire FOREIGN KEY (destinataire_id)
    REFERENCES utilisateur (id) ON DELETE CASCADE
    ) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;