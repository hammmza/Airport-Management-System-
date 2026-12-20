-- =====================================================================
-- V115 - Module B5 "Fret et communication": demo data
-- =====================================================================

-- ---------- shipments ----------
INSERT INTO expedition_fret (numero_lta, compagnie_id, vol_id, expediteur, destinataire, origine, destination, nature,
                             nombre_colis, poids_kg, volume_m3, declaration_dangereuse, statut, date_reception, commentaire)
SELECT x.lta, c.id, v.id, x.expediteur, x.destinataire, x.origine, x.destination, x.nature, x.colis, x.poids,
       x.volume, x.dgd, x.statut, CURRENT_TIMESTAMP - x.depuis, x.commentaire
FROM (VALUES
    ('199-10000011', 'TU', 'TU745',  'Dattes Kebili SA',      'Fruits du Sud SARL',  'Tunis-Carthage', 'Marseille',  'PERISSABLE',  40, 820.00,  4.200, FALSE, 'CONTROLEE', INTERVAL '5 hours',  'Chaîne du froid 2 à 8 °C'),
    ('199-10000022', 'TU', 'TU202',  'Textiles Monastir',     'Djerba Mode',         'Tunis-Carthage', 'Djerba',     'GENERAL',     12, 310.50,  1.800, FALSE, 'EN_TRANSIT', INTERVAL '20 hours', NULL),
    ('057-20000033', 'AF', 'AF2185', 'Pharma Lyon',           'Pharmacie Centrale',  'Paris-CDG',      'Tunis-Carthage', 'GENERAL',  6,  95.00,  0.400, FALSE, 'ARRIVEE',   INTERVAL '30 hours', 'Médicaments sous température dirigée'),
    ('199-10000044', 'TU', NULL,     'Chimie Industrielle',   'Lab Marseille',       'Tunis-Carthage', 'Marseille',  'DANGEREUX',    3,  60.00,  0.300, TRUE,  'BLOQUEE',   INTERVAL '3 hours',  'Étiquetage UN incomplet'),
    ('514-30000055', 'BJ', 'BJ110',  'Artisanat Nabeul',      'Boutique Orly',       'Tunis-Carthage', 'Paris-Orly', 'GENERAL',     18, 410.00,  2.600, FALSE, 'RECUE',     INTERVAL '1 hour',   NULL)
) AS x(lta, compagnie, vol, expediteur, destinataire, origine, destination, nature, colis, poids, volume, dgd, statut, depuis, commentaire)
JOIN compagnie_aerienne c ON c.code_iata = x.compagnie
LEFT JOIN vol v           ON v.numero_vol = x.vol AND v.date_heure_depart::date = CURRENT_DATE;

-- Tracking history: one line per step reached (same order as the life cycle).
INSERT INTO historique_fret (expedition_id, ancien_statut, nouveau_statut, date_heure, lieu, commentaire, auteur)
SELECT e.id, x.ancien, x.nouveau, e.date_reception + x.decalage, x.lieu, x.commentaire, 'operations@airport.tn'
FROM (VALUES
    ('199-10000011', NULL,         'RECUE',      INTERVAL '0 minutes', 'Magasin fret export', 'Réception au magasin'),
    ('199-10000011', 'RECUE',      'CONTROLEE',  INTERVAL '2 hours',   'Poste de sûreté',     'Contrôle RX conforme'),
    ('199-10000022', NULL,         'RECUE',      INTERVAL '0 minutes', 'Magasin fret export', 'Réception au magasin'),
    ('199-10000022', 'RECUE',      'CONTROLEE',  INTERVAL '1 hour',    'Poste de sûreté',     NULL),
    ('199-10000022', 'CONTROLEE',  'CHARGEE',    INTERVAL '5 hours',   'Poste P05',           'Soute arrière'),
    ('199-10000022', 'CHARGEE',    'EN_TRANSIT', INTERVAL '6 hours',   'En vol',              NULL),
    ('057-20000033', NULL,         'RECUE',      INTERVAL '0 minutes', 'Paris-CDG',           NULL),
    ('057-20000033', 'RECUE',      'CONTROLEE',  INTERVAL '1 hour',    'Paris-CDG',           NULL),
    ('057-20000033', 'CONTROLEE',  'CHARGEE',    INTERVAL '3 hours',   'Paris-CDG',           NULL),
    ('057-20000033', 'CHARGEE',    'EN_TRANSIT', INTERVAL '4 hours',   'En vol',              NULL),
    ('057-20000033', 'EN_TRANSIT', 'ARRIVEE',    INTERVAL '7 hours',   'Magasin fret import', 'Mise en chambre froide'),
    ('199-10000044', NULL,         'RECUE',      INTERVAL '0 minutes', 'Magasin fret export', 'Réception au magasin'),
    ('199-10000044', 'RECUE',      'BLOQUEE',    INTERVAL '1 hour',    'Poste de sûreté',     'Étiquetage UN incomplet'),
    ('514-30000055', NULL,         'RECUE',      INTERVAL '0 minutes', 'Magasin fret export', 'Réception au magasin')
) AS x(lta, ancien, nouveau, decalage, lieu, commentaire)
JOIN expedition_fret e ON e.numero_lta = x.lta;

INSERT INTO tache_fret (expedition_id, type_tache, assigne_a, echeance, statut, commentaire)
SELECT e.id, x.type_tache, x.agent, e.date_reception + x.delai, x.statut, x.commentaire
FROM (VALUES
    ('199-10000011', 'CONTROLE_SURETE', 'Agent sûreté 2',   INTERVAL '2 hours', 'FAITE',   'RX conforme'),
    ('199-10000011', 'PESEE',           'Magasinier fret',  INTERVAL '1 hour',  'FAITE',   NULL),
    ('199-10000011', 'CHARGEMENT',      'Équipe piste B',   INTERVAL '9 hours', 'A_FAIRE', NULL),
    ('199-10000044', 'CONTROLE_SURETE', 'Agent sûreté 1',   INTERVAL '2 hours', 'EN_COURS','En attente des étiquettes UN'),
    ('199-10000044', 'DOUANE',          'Bureau des douanes', INTERVAL '6 hours', 'A_FAIRE', NULL),
    ('514-30000055', 'CONTROLE_SURETE', 'Agent sûreté 1',   INTERVAL '4 hours', 'A_FAIRE', NULL),
    ('514-30000055', 'PESEE',           'Magasinier fret',  INTERVAL '4 hours', 'A_FAIRE', NULL),
    ('057-20000033', 'LIVRAISON',       'Magasin import',   INTERVAL '30 hours','A_FAIRE', 'Client prévenu')
) AS x(lta, type_tache, agent, delai, statut, commentaire)
JOIN expedition_fret e ON e.numero_lta = x.lta;

-- ---------- airport announcements ----------
INSERT INTO annonce_aeroport (titre, message, type_annonce, priorite, vol_id, debut_diffusion, fin_diffusion, active, auteur)
SELECT x.titre, x.message, x.type_annonce, x.priorite, v.id,
       CURRENT_TIMESTAMP - x.depuis, CURRENT_TIMESTAMP + x.duree, x.active, 'operations@airport.tn'
FROM (VALUES
    ('Vol BJ110 retardé', 'Le vol BJ110 à destination de Paris-Orly est retardé. Merci de vous informer auprès des comptoirs.', 'RETARD', 'HAUTE', 'BJ110', INTERVAL '2 hours', INTERVAL '6 hours', TRUE),
    ('Objets interdits en cabine', 'Les liquides de plus de 100 ml sont interdits en cabine. Merci de votre compréhension.', 'SECURITE', 'NORMALE', NULL, INTERVAL '30 days', INTERVAL '300 days', TRUE),
    ('Travaux au parking P2', 'Une partie du parking longue durée P2 est fermée pour travaux. Suivez la signalisation.', 'INFORMATION', 'NORMALE', NULL, INTERVAL '3 days', INTERVAL '10 days', TRUE),
    ('Embarquement TU745', 'Embarquement du vol TU745 pour Marseille porte A2.', 'EMBARQUEMENT', 'NORMALE', 'TU745', INTERVAL '-14 hours', INTERVAL '16 hours', TRUE),
    ('Exercice d''évacuation', 'Annonce archivée d''un exercice passé.', 'URGENCE', 'CRITIQUE', NULL, INTERVAL '20 days', INTERVAL '-19 days', FALSE)
) AS x(titre, message, type_annonce, priorite, vol, depuis, duree, active)
LEFT JOIN vol v ON v.numero_vol = x.vol AND v.date_heure_depart::date = CURRENT_DATE;

-- ---------- internal notifications ----------
INSERT INTO notification_ams (titre, message, categorie, priorite, role_cible, date_creation, auteur) VALUES
    ('Bienvenue dans Airport Management System', 'Vos modules apparaissent dans le menu selon vos permissions.', 'SYSTEME', 'NORMALE', NULL, CURRENT_TIMESTAMP - INTERVAL '2 days', 'admin@airport.tn'),
    ('Expédition bloquée : 199-10000044', 'Étiquetage UN incomplet', 'FRET', 'HAUTE', 'AGENT_FRET', CURRENT_TIMESTAMP - INTERVAL '2 hours', 'operations@airport.tn'),
    ('Stock faible : lampes de balisage', 'Le stock de lampes de balisage est sous le seuil d''alerte.', 'STOCK', 'HAUTE', 'AGENT_STOCK', CURRENT_TIMESTAMP - INTERVAL '1 day', 'système');

INSERT INTO destinataire_notification (notification_id, utilisateur_id, lue, date_lecture)
SELECT n.id, u.id, u.email = 'admin@airport.tn', CASE WHEN u.email = 'admin@airport.tn' THEN CURRENT_TIMESTAMP - INTERVAL '1 day' END
FROM notification_ams n JOIN utilisateur u ON u.actif
WHERE n.role_cible IS NULL;

INSERT INTO destinataire_notification (notification_id, utilisateur_id)
SELECT DISTINCT n.id, u.id
FROM notification_ams n
JOIN role r            ON r.code = n.role_cible
JOIN utilisateur_role ur ON ur.role_id = r.id
JOIN utilisateur u     ON u.id = ur.utilisateur_id AND u.actif;
