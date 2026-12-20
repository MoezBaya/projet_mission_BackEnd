-- ============================================================================
-- SEED DATA — projet_mission
-- ============================================================================
-- ⚠️ À exécuter MANUELLEMENT après les migrations Flyway.
-- ⚠️ NE PAS mettre dans db/migration/ (sinon exécuté en production).
-- ============================================================================

USE mission_db;

-- ============================================================================
-- 1. UTILISATEURS
-- ============================================================================
-- Mot de passe pour TOUS les utilisateurs : "Password123!"
-- Hash BCrypt (strength 12) : $2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewKyNiAYMyzJ/IyK
-- (généré avec BCryptPasswordEncoder)

INSERT INTO utilisateur (nom, prenom, cin, email, telephone, hash_mot_de_passe, role) VALUES
                                                                                          ('BEN ALI',    'Ahmed',   '12345678', 'ahmed.benali@example.com',    '+21612345678', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewKyNiAYMyzJ/IyK', 'DIRECTEUR'),
                                                                                          ('TRABELSI',   'Sonia',   '87654321', 'sonia.trabelsi@example.com',  '+21622334455', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewKyNiAYMyzJ/IyK', 'DIRECTEUR_LOGISTIQUE'),
                                                                                          ('KAROUI',     'Mehdi',   '11223344', 'mehdi.karoui@example.com',    '+21633445566', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewKyNiAYMyzJ/IyK', 'CHEF_DE_PARC'),
                                                                                          ('BOUAZIZ',    'Fatma',   '55667788', 'fatma.bouaziz@example.com',   '+21644556677', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewKyNiAYMyzJ/IyK', 'CHAUFFEUR'),
                                                                                          ('HAMMAMI',    'Youssef', '99887766', 'youssef.hammami@example.com', '+21655667788', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewKyNiAYMyzJ/IyK', 'CHAUFFEUR'),
                                                                                          ('JEBALI',     'Rania',   '44556677', 'rania.jebali@example.com',    '+21666778899', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewKyNiAYMyzJ/IyK', 'CHAUFFEUR');

-- ============================================================================
-- 2. CHAUFFEURS (liés aux utilisateurs CHAUFFEUR)
-- ============================================================================
-- Utilisateur IDs : 4 = Fatma, 5 = Youssef, 6 = Rania

INSERT INTO chauffeur (utilisateur_id, numero_permis, categorie_permis, date_expiration_permis, disponible) VALUES
                                                                                                                (4, 'PERM-2024-001', 'B', '2027-06-15', TRUE),
                                                                                                                (5, 'PERM-2024-002', 'C', '2026-03-20', TRUE),
                                                                                                                (6, 'PERM-2024-003', 'B', '2025-12-31', FALSE);

-- ============================================================================
-- 3. VEHICULES
-- ============================================================================

INSERT INTO vehicule (immatriculation, marque, modele, capacite, kilometrage, statut) VALUES
                                                                                          ('123TUN4567', 'RENAULT',   'Kangoo',  3, 45000, 'DISPONIBLE'),
                                                                                          ('234TUN5678', 'PEUGEOT',   'Partner', 2, 62000, 'EN_MISSION'),
                                                                                          ('345TUN6789', 'CITROEN',   'Berlingo', 3, 38000, 'EN_MAINTENANCE'),
                                                                                          ('456TUN7890', 'TOYOTA',    'Hilux',   5, 89000, 'DISPONIBLE'),
                                                                                          ('567TUN8901', 'VOLKSWAGEN','Caddy',   2, 51000, 'HORS_SERVICE');

-- ============================================================================
-- 4. DOCUMENTS VÉHICULE
-- ============================================================================
-- Véhicule IDs : 1 = 123TUN4567, 2 = 234TUN5678, ...

INSERT INTO document (vehicule_id, type, numero, date_emission, date_expiration, fichier) VALUES
-- Véhicule 1 : 123TUN4567
(1, 'VIGNETTE',       'VIG-2025-001', '2025-01-15', '2026-01-15', '/uploads/vignette-1.pdf'),
(1, 'CARTE_GRISE',    'CG-123456',    '2020-06-01', NULL,         '/uploads/carte-grise-1.pdf'),
(1, 'ASSURANCE',      'ASS-2025-001', '2025-01-01', '2026-01-01', '/uploads/assurance-1.pdf'),
(1, 'CONTROLE_TECHNIQUE', 'CT-2025-001', '2025-03-01', '2026-03-01', '/uploads/ct-1.pdf'),

-- Véhicule 2 : 234TUN5678
(2, 'VIGNETTE',       'VIG-2025-002', '2025-02-01', '2026-02-01', '/uploads/vignette-2.pdf'),
(2, 'CARTE_GRISE',    'CG-234567',    '2019-04-15', NULL,         '/uploads/carte-grise-2.pdf'),
(2, 'ASSURANCE',      'ASS-2025-002', '2025-02-01', '2026-02-01', '/uploads/assurance-2.pdf'),

-- Véhicule 3 : 345TUN6789
(3, 'VIGNETTE',       'VIG-2025-003', '2025-03-01', '2026-03-01', '/uploads/vignette-3.pdf'),
(3, 'CARTE_GRISE',    'CG-345678',    '2021-08-20', NULL,         '/uploads/carte-grise-3.pdf'),
(3, 'ASSURANCE',      'ASS-2025-003', '2025-03-01', '2026-03-01', '/uploads/assurance-3.pdf'),

-- Véhicule 4 : 456TUN7890
(4, 'VIGNETTE',       'VIG-2024-004', '2024-12-01', '2025-12-01', '/uploads/vignette-4.pdf'),
(4, 'CARTE_GRISE',    'CG-456789',    '2018-11-10', NULL,         '/uploads/carte-grise-4.pdf'),
(4, 'ASSURANCE',      'ASS-2024-004', '2024-12-01', '2025-12-01', '/uploads/assurance-4.pdf'),

-- Véhicule 5 : 567TUN8901 (HORS_SERVICE)
(5, 'VIGNETTE',       'VIG-2024-005', '2024-06-01', '2025-06-01', '/uploads/vignette-5.pdf'),
(5, 'CARTE_GRISE',    'CG-567890',    '2017-03-05', NULL,         '/uploads/carte-grise-5.pdf'),
(5, 'ASSURANCE',      'ASS-2024-005', '2024-06-01', '2025-06-01', '/uploads/assurance-5.pdf');

-- ============================================================================
-- 5. ENTRETIENS
-- ============================================================================
-- Véhicule IDs : 1, 2, 3, 4, 5

INSERT INTO entretien (vehicule_id, type, description, date_entretien, kilometrage, garage, facture) VALUES
                                                                                                         (1, 'VIDANGE',          'Vidange moteur + filtre à huile', '2025-01-10', 44000, 'Garage Central', '/uploads/facture-1.pdf'),
                                                                                                         (1, 'REVISION',         'Révision complète',               '2025-06-15', 45000, 'Garage Central', '/uploads/facture-2.pdf'),
                                                                                                         (2, 'REPARATION',       'Remplacement plaquettes de frein', '2025-04-20', 60000, 'Garage Nord',    '/uploads/facture-3.pdf'),
                                                                                                         (3, 'CONTROLE_TECHNIQUE','Contrôle technique annuel',      '2025-03-01', 37000, 'Centre CT',      '/uploads/facture-4.pdf'),
                                                                                                         (4, 'VIDANGE',          'Vidange + filtre',                '2025-05-10', 88000, 'Garage Sud',     '/uploads/facture-5.pdf'),
                                                                                                         (4, 'PREVENTIF',        'Vérification générale',           '2025-09-01', 89000, 'Garage Sud',     '/uploads/facture-6.pdf');

-- ============================================================================
-- 6. ACCIDENTS
-- ============================================================================

INSERT INTO accident (vehicule_id, type, description, date_accident, lieu, constat, responsable, numero_dossier, rapport) VALUES
                                                                                                                              (3, 'COLLISION',   'Collision arrière sur autoroute A1',      '2025-07-15', 'Autoroute A1, km 45', 'Constat amiable', TRUE,  'DOS-2025-001', '/uploads/rapport-1.pdf'),
                                                                                                                              (5, 'DEGRADATION', 'Rayures sur portière droite',            '2025-08-20', 'Parking société',     NULL,              FALSE, 'DOS-2025-002', '/uploads/rapport-2.pdf');

-- ============================================================================
-- 7. MISSIONS
-- ============================================================================
-- Véhicule IDs : 1, 2, 4
-- Chauffeur IDs : 1 (Fatma), 2 (Youssef), 3 (Rania)

INSERT INTO mission (vehicule_id, chauffeur_id, date_debut, date_fin, statut, description) VALUES
                                                                                               (1, 1, '2025-12-20', '2025-12-22', 'PLANIFIEE',  'Livraison Tunis centre'),
                                                                                               (2, 2, '2025-12-18', '2025-12-19', 'EN_COURS',   'Transport marchandises Sfax'),
                                                                                               (4, 3, '2025-12-10', '2025-12-12', 'TERMINEE',   'Livraison Sousse'),
                                                                                               (1, 1, '2025-12-05', '2025-12-06', 'TERMINEE',   'Livraison Bizerte'),
                                                                                               (4, 2, '2025-11-28', '2025-11-30', 'ANNULEE',    'Mission annulée (client)');

-- ============================================================================
-- 8. NOTIFICATIONS
-- ============================================================================
-- Destinataires : 1 = Ahmed (DIRECTEUR), 2 = Sonia (DIRECTEUR_LOGISTIQUE)

INSERT INTO notification (destinataire_id, type, message, lue, reference_id, reference_type) VALUES
                                                                                                 (1, 'PERMIS_EXPIRE_BIENTOT', 'Le permis de Rania JEBALI expire le 31/12/2025', FALSE, 3, 'CHAUFFEUR'),
                                                                                                 (1, 'DOCUMENT_VEHICULE_EXPIRE_BIENTOT', 'L''assurance du véhicule 456TUN7890 expire le 01/12/2025', FALSE, 4, 'VEHICULE'),
                                                                                                 (2, 'VEHICULE_EN_MAINTENANCE', 'Le véhicule 345TUN6789 est en maintenance', FALSE, 3, 'VEHICULE'),
                                                                                                 (2, 'MISSION_ASSIGNEE', 'Nouvelle mission assignée : livraison Tunis', TRUE, 1, 'MISSION'),
                                                                                                 (1, 'ACCIDENT_DECLARE', 'Accident déclaré pour le véhicule 345TUN6789', TRUE, 1, 'ACCIDENT');

-- ============================================================================
-- VÉRIFICATION
-- ============================================================================

SELECT '=== UTILISATEURS ===' AS info;
SELECT id, nom, prenom, email, role FROM utilisateur;

SELECT '=== CHAUFFEURS ===' AS info;
SELECT c.id, c.numero_permis, c.categorie_permis, c.date_expiration_permis,
       u.nom, u.prenom, c.disponible
FROM chauffeur c
         JOIN utilisateur u ON c.utilisateur_id = u.id;

SELECT '=== VEHICULES ===' AS info;
SELECT id, immatriculation, marque, modele, statut FROM vehicule;

SELECT '=== DOCUMENTS ===' AS info;
SELECT d.id, v.immatriculation, d.type, d.date_expiration
FROM document d
         JOIN vehicule v ON d.vehicule_id = v.id
ORDER BY d.vehicule_id, d.type;

SELECT '=== ENTRETIENS ===' AS info;
SELECT e.id, v.immatriculation, e.type, e.date_entretien, e.kilometrage
FROM entretien e
         JOIN vehicule v ON e.vehicule_id = v.id;

SELECT '=== ACCIDENTS ===' AS info;
SELECT a.id, v.immatriculation, a.type, a.date_accident, a.lieu
FROM accident a
         JOIN vehicule v ON a.vehicule_id = v.id;

SELECT '=== MISSIONS ===' AS info;
SELECT m.id, v.immatriculation, u.nom, u.prenom, m.date_debut, m.date_fin, m.statut
FROM mission m
         JOIN vehicule v ON m.vehicule_id = v.id
         JOIN chauffeur c ON m.chauffeur_id = c.id
         JOIN utilisateur u ON c.utilisateur_id = u.id;

SELECT '=== NOTIFICATIONS ===' AS info;
SELECT n.id, u.nom, u.prenom, n.type, n.message, n.lue
FROM notification n
         JOIN utilisateur u ON n.destinataire_id = u.id;