-- V11 : champs extraits des papiers, historique enrichi et notifications dedupliquees

ALTER TABLE document     ADD COLUMN organisme        VARCHAR(100)  NULL;

ALTER TABLE entretien    ADD COLUMN montant          DECIMAL(12,3) NULL;
ALTER TABLE entretien    ADD COLUMN numero_facture   VARCHAR(50)   NULL;

ALTER TABLE accident     ADD COLUMN assureur         VARCHAR(100)  NULL;
ALTER TABLE accident     ADD COLUMN montant_dommages DECIMAL(12,3) NULL;

ALTER TABLE notification ADD COLUMN severite         VARCHAR(10)   NOT NULL DEFAULT 'INFO';
ALTER TABLE notification ADD COLUMN cle_dedup        VARCHAR(150)  NULL;

-- Une meme alerte (cle) n'est creee qu'une seule fois par destinataire.
CREATE UNIQUE INDEX uk_notification_dedup ON notification (destinataire_id, cle_dedup);
