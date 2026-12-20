-- V4 : Table jeton_rafraichissement
CREATE TABLE IF NOT EXISTS jeton_rafraichissement (
                                                      id                BIGINT       NOT NULL AUTO_INCREMENT,
                                                      utilisateur_id    BIGINT       NOT NULL,
                                                      jti               VARCHAR(36)  NOT NULL,
                                                      hash_jeton        VARCHAR(64)  NOT NULL,
                                                      famille_id        VARCHAR(36)  NOT NULL,
                                                      expire_le         DATETIME(6)  NOT NULL,
                                                      revoque_le        DATETIME(6)  NULL,
                                                      remplace_par_jti  VARCHAR(36)  NULL,
                                                      utilise           BOOLEAN      NOT NULL DEFAULT FALSE,
                                                      PRIMARY KEY (id),
                                                      UNIQUE KEY uk_jeton_jti (jti),
                                                      KEY idx_jeton_famille (famille_id),
                                                      KEY idx_jeton_utilisateur (utilisateur_id),
                                                      CONSTRAINT fk_jeton_utilisateur FOREIGN KEY (utilisateur_id)
                                                          REFERENCES utilisateur (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;