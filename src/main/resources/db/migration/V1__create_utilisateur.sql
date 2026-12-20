-- V1 : Table utilisateur
CREATE TABLE IF NOT EXISTS utilisateur (
                                           id                BIGINT       NOT NULL AUTO_INCREMENT,
                                           nom               VARCHAR(100) NOT NULL,
    prenom            VARCHAR(100) NOT NULL,
    cin               VARCHAR(8)   NOT NULL,
    email             VARCHAR(150) NOT NULL,
    telephone         VARCHAR(20)  NOT NULL,
    hash_mot_de_passe VARCHAR(100) NOT NULL,
    role              VARCHAR(30)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_utilisateur_cin (cin),
    UNIQUE KEY uk_utilisateur_email (email),
    UNIQUE KEY uk_utilisateur_telephone (telephone)
    ) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;