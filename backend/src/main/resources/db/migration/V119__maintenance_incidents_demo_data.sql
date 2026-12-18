-- =====================================================================
-- V119 - Module A3 "Maintenance et incidents": demo data
-- =====================================================================
-- Dates are relative to the day the migration runs. The spare parts used in the
-- interventions leave the stock through SORTIE movements (same rule as the stock module).
-- Technicians: Mehdi Jaziri (E-0003, account technicien@airport.tn) and Youssef Mansouri (E-0001).
-- =====================================================================

-- ---------- equipment ----------
INSERT INTO equipement (code, nom, type_equipement, terminal_id, localisation, numero_serie, fabricant,
                        date_mise_service, criticite, statut, date_derniere_maintenance)
SELECT x.code, x.nom, x.type, t.id, x.localisation, x.serie, x.fabricant, x.mise, x.criticite, x.statut,
       CURRENT_DATE - x.derniere
FROM (VALUES
    ('BAL-PIST-01', 'Balisage axe de piste 01/19',     'BALISAGE',           NULL, 'Piste 01/19',           'ADB-77120', 'ADB Safegate', DATE '2015-06-01', 'CRITIQUE', 'EN_MAINTENANCE', 95),
    ('PAS-T1-03',   'Passerelle télescopique porte A3', 'PASSERELLE',         'T1', 'Porte A3',              'TK-3301',   'TK Airport',   DATE '2012-03-15', 'HAUTE',    'EN_SERVICE',      40),
    ('TAP-T1-02',   'Tapis bagages arrivée n°2',        'TAPIS_BAGAGE',       'T1', 'Hall arrivées',         'VD-2209',   'Vanderlande',  DATE '2014-09-10', 'HAUTE',    'EN_PANNE',        70),
    ('ESC-T1-01',   'Escalier mécanique hall départ',   'ESCALIER_MECANIQUE', 'T1', 'Hall départs, niveau 1', 'KN-1180',  'Kone',         DATE '2016-01-20', 'MOYENNE',  'EN_SERVICE',      25),
    ('ASC-T2-01',   'Ascenseur PMR Terminal 2',         'ASCENSEUR',          'T2', 'Hall principal',        'OT-4410',   'Otis',         DATE '2018-05-05', 'MOYENNE',  'EN_SERVICE',      60),
    ('CLIM-T1-CTA', 'Centrale de traitement d''air T1', 'CLIMATISATION',      'T1', 'Local technique toit',  'CR-9001',   'Carrier',      DATE '2013-07-01', 'HAUTE',    'EN_SERVICE',     120),
    ('GE-SECOURS',  'Groupe électrogène de secours',    'ELECTRIQUE',         NULL, 'Centrale électrique',   'CAT-3512',  'Caterpillar',  DATE '2010-11-30', 'CRITIQUE', 'EN_SERVICE',      15),
    ('RX-T1-PIF2',  'Scanner RX bagages cabine PIF 2',  'SURETE',             'T1', 'Poste d''inspection 2', 'SM-HI6040', 'Smiths',       DATE '2019-02-11', 'CRITIQUE', 'EN_SERVICE',      30),
    ('SSI-T2',      'Centrale de détection incendie T2','INCENDIE',           'T2', 'PC sécurité',           'SI-FC2060', 'Siemens',      DATE '2017-04-03', 'CRITIQUE', 'EN_PANNE',       170),
    ('AFF-T1-FIDS', 'Écrans d''affichage vols T1',      'INFORMATIQUE',       'T1', 'Halls départs et arrivées', NULL,    'Samsung',      DATE '2020-10-01', 'BASSE',    'HORS_SERVICE',   400)
) AS x(code, nom, type, terminal, localisation, serie, fabricant, mise, criticite, statut, derniere)
LEFT JOIN terminal t ON t.code = x.terminal;

-- ---------- preventive plans ----------
INSERT INTO plan_maintenance (equipement_id, libelle, frequence_jours, duree_estimee_heures, derniere_execution,
                              prochaine_echeance, actif)
SELECT e.id, x.libelle, x.frequence, x.duree, CURRENT_DATE - x.derniere, CURRENT_DATE - x.derniere + x.frequence, x.actif
FROM (VALUES
    ('BAL-PIST-01', 'Contrôle photométrique du balisage',      90, 6.0,  95, TRUE),
    ('PAS-T1-03',   'Graissage et contrôle des vérins',        60, 3.0,  40, TRUE),
    ('TAP-T1-02',   'Contrôle tension et usure de la bande',   30, 2.0,  70, TRUE),
    ('ESC-T1-01',   'Visite de sécurité réglementaire',        30, 2.5,  25, TRUE),
    ('ASC-T2-01',   'Visite de maintenance ascenseur',         45, 1.5,  60, TRUE),
    ('CLIM-T1-CTA', 'Changement des filtres',                 120, 4.0, 120, TRUE),
    ('GE-SECOURS',  'Essai mensuel en charge',                 30, 2.0,  15, TRUE),
    ('SSI-T2',      'Test annuel des détecteurs',             365, 8.0, 170, TRUE),
    ('AFF-T1-FIDS', 'Nettoyage des écrans',                    90, 1.0, 400, FALSE)
) AS x(equipement, libelle, frequence, duree, derniere, actif)
JOIN equipement e ON e.code = x.equipement;

-- ---------- incident categories ----------
INSERT INTO categorie_incident (code, libelle, gravite_defaut, delai_resolution_heures) VALUES
    ('PANNE',      'Panne d''équipement',         'MAJEURE',  24),
    ('SURETE',     'Sûreté et intrusion',         'CRITIQUE',  2),
    ('SECURITE',   'Sécurité des personnes',      'MAJEURE',   4),
    ('PISTE',      'Piste et aires de trafic',    'CRITIQUE',  1),
    ('ENVIRON',    'Environnement (déversement)', 'MAJEURE',   8),
    ('INFRA',      'Infrastructure et bâtiment',  'MINEURE',  72);

-- ---------- incidents (references INC-YYYY-NNNNN of the current year) ----------
INSERT INTO incident (reference, titre, description, categorie_id, gravite, statut, equipement_id, terminal_id,
                      localisation, declare_par, date_declaration, date_resolution, date_cloture)
SELECT 'INC-' || to_char(CURRENT_DATE, 'YYYY') || '-' || lpad(x.n::text, 5, '0'), x.titre, x.description, c.id,
       x.gravite, x.statut, e.id, t.id, x.localisation, x.declarant,
       CURRENT_TIMESTAMP - x.depuis,
       CASE WHEN x.resolu IS NULL THEN NULL ELSE CURRENT_TIMESTAMP - x.resolu END,
       CASE WHEN x.clos IS NULL THEN NULL ELSE CURRENT_TIMESTAMP - x.clos END
FROM (VALUES
    (1, 'Tapis bagages n°2 à l''arrêt', 'Le tapis s''arrête après quelques mètres, odeur de brûlé au moteur.',
        'PANNE', 'MAJEURE', 'EN_COURS', 'TAP-T1-02', 'T1', 'Hall arrivées', 'operations@airport.tn',
        INTERVAL '30 hours', NULL::interval, NULL::interval),
    (2, 'Feux de balisage éteints', 'Une série de 12 feux d''axe de piste ne s''allume plus (seuil 19).',
        'PISTE', 'CRITIQUE', 'RESOLU', 'BAL-PIST-01', NULL, 'Piste 01/19, seuil 19', 'operations@airport.tn',
        INTERVAL '3 days', INTERVAL '2 days 20 hours', NULL),
    (3, 'Fuite de carburant sur le parking avions', 'Flaque de kérosène sous le poste P4, environ 5 m².',
        'ENVIRON', 'MAJEURE', 'CLOS', NULL, NULL, 'Poste de stationnement P4', 'stock@airport.tn',
        INTERVAL '12 days', INTERVAL '12 days' - INTERVAL '3 hours', INTERVAL '11 days'),
    (4, 'Porte de service forcée', 'La porte de service côté piste du hall B ne se verrouille plus.',
        'SURETE', 'CRITIQUE', 'DECLARE', NULL, 'T1', 'Hall B, porte de service S12', 'rh@airport.tn',
        INTERVAL '3 hours', NULL, NULL),
    (5, 'Dalle de faux plafond descellée', 'Une dalle menace de tomber au-dessus du comptoir 14.',
        'INFRA', 'MINEURE', 'DECLARE', NULL, 'T1', 'Zone d''enregistrement, comptoir 14', 'operations@airport.tn',
        INTERVAL '5 hours', NULL, NULL),
    (6, 'Écrans d''affichage figés', 'Les écrans du hall départ affichent les vols d''hier.',
        'PANNE', 'MINEURE', 'ANNULE', 'AFF-T1-FIDS', 'T1', 'Hall départs', 'operations@airport.tn',
        INTERVAL '8 days', NULL, NULL)
) AS x(n, titre, description, categorie, gravite, statut, equipement, terminal, localisation, declarant,
       depuis, resolu, clos)
JOIN categorie_incident c ON c.code = x.categorie
LEFT JOIN equipement e    ON e.code = x.equipement
LEFT JOIN terminal t      ON t.code = x.terminal;

-- History: declaration of every incident, then the following steps.
INSERT INTO action_incident (incident_id, type_action, description, auteur, date_action)
SELECT i.id, 'DECLARATION', 'Incident déclaré (' || i.gravite || ')', i.declare_par, i.date_declaration
FROM incident i;

INSERT INTO action_incident (incident_id, type_action, description, auteur, date_action)
SELECT i.id, x.type_action, x.description, 'technicien@airport.tn', i.date_declaration + x.apres
FROM (VALUES
    (1, 'PRISE_EN_CHARGE', NULL,                                                   INTERVAL '40 minutes'),
    (1, 'COMMENTAIRE',     'Moteur d''entraînement à remplacer, pièce commandée.',  INTERVAL '3 hours'),
    (2, 'PRISE_EN_CHARGE', NULL,                                                   INTERVAL '15 minutes'),
    (2, 'RESOLUTION',      'Câble d''alimentation sectionné remplacé, 6 lampes changées.', INTERVAL '4 hours'),
    (3, 'PRISE_EN_CHARGE', NULL,                                                   INTERVAL '10 minutes'),
    (3, 'RESOLUTION',      'Absorbant répandu, zone nettoyée par la société agréée.', INTERVAL '3 hours'),
    (3, 'CLOTURE',         NULL,                                                   INTERVAL '1 day'),
    (6, 'ANNULATION',      'Doublon : le système d''affichage était en mise à jour.', INTERVAL '30 minutes')
) AS x(n, type_action, description, apres)
JOIN incident i ON i.reference = 'INC-' || to_char(CURRENT_DATE, 'YYYY') || '-' || lpad(x.n::text, 5, '0');

-- ---------- work orders ----------
INSERT INTO ordre_travail (numero, equipement_id, incident_id, plan_id, type_ordre, priorite, description,
                           technicien_id, date_creation, date_prevue, statut, date_debut, date_fin)
SELECT 'OT-' || to_char(CURRENT_DATE, 'YYYY') || '-' || lpad(x.n::text, 5, '0'), e.id, i.id, p.id, x.type, x.priorite,
       x.description, emp.id, CURRENT_TIMESTAMP - x.cree, CURRENT_DATE + x.prevue, x.statut,
       CASE WHEN x.debut IS NULL THEN NULL ELSE CURRENT_TIMESTAMP - x.debut END,
       CASE WHEN x.fin IS NULL THEN NULL ELSE CURRENT_TIMESTAMP - x.fin END
FROM (VALUES
    (1, 'TAP-T1-02',   1,    NULL::text, 'CORRECTIF', 'URGENTE', 'Remplacer le moteur d''entraînement du tapis n°2',
        'E-0003', INTERVAL '29 hours', 0,  'PLANIFIE', NULL::interval, NULL::interval),
    (2, 'BAL-PIST-01', 2,    NULL,       'CORRECTIF', 'URGENTE', 'Réparer l''alimentation des feux d''axe (seuil 19)',
        'E-0003', INTERVAL '3 days', -3,   'EN_COURS', INTERVAL '70 hours', NULL),
    (3, 'GE-SECOURS',  NULL, 'GE-SECOURS', 'PREVENTIF', 'NORMALE', 'Essai mensuel en charge',
        'E-0001', INTERVAL '16 days', -15, 'TERMINE',  INTERVAL '15 days', INTERVAL '15 days' - INTERVAL '2 hours'),
    (4, 'TAP-T1-02',   NULL, 'TAP-T1-02',  'PREVENTIF', 'HAUTE',   'Contrôle tension et usure de la bande',
        NULL,     INTERVAL '2 days', 2,    'OUVERT',   NULL, NULL)
) AS x(n, equipement, incident, plan, type, priorite, description, technicien, cree, prevue, statut, debut, fin)
JOIN equipement e          ON e.code = x.equipement
LEFT JOIN incident i       ON i.reference = 'INC-' || to_char(CURRENT_DATE, 'YYYY') || '-' || lpad(x.incident::text, 5, '0')
LEFT JOIN equipement pe    ON pe.code = x.plan
LEFT JOIN plan_maintenance p ON p.equipement_id = pe.id
LEFT JOIN employe emp      ON emp.matricule = x.technicien;

-- ---------- interventions ----------
INSERT INTO intervention (ordre_id, technicien_id, date_debut, date_fin, compte_rendu)
SELECT o.id, emp.id, CURRENT_TIMESTAMP - x.debut,
       CASE WHEN x.fin IS NULL THEN NULL ELSE CURRENT_TIMESTAMP - x.fin END, x.compte_rendu
FROM (VALUES
    (2, 'E-0003', INTERVAL '70 hours', INTERVAL '67 hours', 'Recherche de défaut : câble sectionné près du seuil 19.'),
    (2, 'E-0003', INTERVAL '66 hours', INTERVAL '63 hours', 'Câble remplacé sur 20 m, 6 lampes changées, essai OK.'),
    (3, 'E-0001', INTERVAL '15 days',  INTERVAL '15 days' - INTERVAL '2 hours', 'Essai en charge 45 min, niveaux OK.')
) AS x(ordre, technicien, debut, fin, compte_rendu)
JOIN ordre_travail o ON o.numero = 'OT-' || to_char(CURRENT_DATE, 'YYYY') || '-' || lpad(x.ordre::text, 5, '0')
JOIN employe emp     ON emp.matricule = x.technicien;

-- ---------- spare parts: stock exits, then the parts linked to their movement ----------
INSERT INTO mouvement_stock (article_id, entrepot_id, type_mouvement, quantite, date_mouvement, reference, motif, auteur)
SELECT a.id, w.id, 'SORTIE', -x.quantite, CURRENT_TIMESTAMP - INTERVAL '64 hours',
       'OT-' || to_char(CURRENT_DATE, 'YYYY') || '-00002', 'Pièce pour Balisage axe de piste 01/19',
       'technicien@airport.tn'
FROM (VALUES ('LAMP-BAL-01', 6), ('CABLE-ELEC', 20)) AS x(reference, quantite)
JOIN article_stock a ON a.reference = x.reference
JOIN entrepot w      ON w.code = 'ATL';

UPDATE stock_entrepot s
SET quantite = (SELECT COALESCE(sum(m.quantite), 0) FROM mouvement_stock m
                WHERE m.article_id = s.article_id AND m.entrepot_id = s.entrepot_id)
WHERE s.entrepot_id = (SELECT id FROM entrepot WHERE code = 'ATL');

INSERT INTO piece_intervention (intervention_id, article_id, entrepot_id, quantite, mouvement_id)
SELECT (SELECT max(iv.id) FROM intervention iv JOIN ordre_travail o ON o.id = iv.ordre_id
        WHERE o.numero = m.reference), m.article_id, m.entrepot_id, -m.quantite, m.id
FROM mouvement_stock m
WHERE m.reference = 'OT-' || to_char(CURRENT_DATE, 'YYYY') || '-00002';

-- ---------- inspections, findings, corrective actions ----------
INSERT INTO inspection_aeroport (reference, type_inspection, terminal_id, zone_inspectee, date_inspection, inspecteur,
                                 statut, conclusion)
SELECT 'INS-' || to_char(CURRENT_DATE - x.jours, 'YYYY') || '-' || lpad(x.n::text, 5, '0'), x.type, t.id, x.zone,
       CURRENT_DATE - x.jours, x.inspecteur, x.statut, x.conclusion
FROM (VALUES
    (1, 'PISTE',    NULL, 'Piste 01/19 et voies de circulation', 20, 'Direction de l''aviation civile', 'CLOTUREE',
        'Piste conforme après remplacement des balises endommagées.'),
    (2, 'INCENDIE', 'T2', 'Terminal 2 : issues de secours et extincteurs', 6, 'Protection civile', 'REALISEE', NULL),
    (3, 'SURETE',   'T1', 'Postes d''inspection filtrage du Terminal 1', -10, 'Autorité de sûreté', 'PLANIFIEE', NULL)
) AS x(n, type, terminal, zone, jours, inspecteur, statut, conclusion)
LEFT JOIN terminal t ON t.code = x.terminal;

INSERT INTO constat_inspection (inspection_id, description, gravite, equipement_id)
SELECT i.id, x.description, x.gravite, e.id
FROM (VALUES
    (1, 'Trois balises de bord de piste fissurées',            'MAJEURE', 'BAL-PIST-01'),
    (1, 'Marquage au sol effacé au point d''attente A',        'MINEURE', NULL),
    (2, 'Issue de secours n°3 encombrée par des chariots',     'MAJEURE', NULL),
    (2, 'Deux extincteurs avec la date de contrôle dépassée',  'MINEURE', NULL),
    (2, 'Détecteur de fumée hors service dans le local TGBT',  'CRITIQUE', 'SSI-T2')
) AS x(inspection, description, gravite, equipement)
JOIN inspection_aeroport i ON i.reference LIKE 'INS-%-' || lpad(x.inspection::text, 5, '0')
LEFT JOIN equipement e     ON e.code = x.equipement;

INSERT INTO action_corrective (constat_id, incident_id, description, responsable, echeance, statut, date_realisation)
SELECT c.id, NULL, x.description, x.responsable, CURRENT_DATE + x.echeance, x.statut,
       CASE WHEN x.realise IS NULL THEN NULL ELSE CURRENT_DATE - x.realise END
FROM (VALUES
    ('Trois balises de bord de piste fissurées',           'Remplacer les 3 balises',             'Mehdi Jaziri',   -15, 'VERIFIEE', 18),
    ('Issue de secours n°3 encombrée par des chariots',    'Dégager l''issue et poser un marquage', 'Chef d''escale',  -1, 'EN_COURS', NULL),
    ('Détecteur de fumée hors service dans le local TGBT', 'Remplacer le détecteur et tester',    'Mehdi Jaziri',     3, 'A_FAIRE',  NULL),
    ('Deux extincteurs avec la date de contrôle dépassée', 'Faire contrôler les extincteurs',     'Service sécurité', 10, 'A_FAIRE', NULL)
) AS x(constat, description, responsable, echeance, statut, realise)
JOIN constat_inspection c ON c.description = x.constat;

INSERT INTO action_corrective (constat_id, incident_id, description, responsable, echeance, statut, date_realisation)
SELECT NULL, i.id, x.description, x.responsable, CURRENT_DATE + x.echeance, x.statut, NULL
FROM (VALUES
    (3, 'Installer un bac de rétention au poste P4', 'Service environnement', 20, 'EN_COURS'),
    (2, 'Protéger le câble de balisage par une gaine', 'Mehdi Jaziri',          15, 'A_FAIRE')
) AS x(incident, description, responsable, echeance, statut)
JOIN incident i ON i.reference = 'INC-' || to_char(CURRENT_DATE, 'YYYY') || '-' || lpad(x.incident::text, 5, '0');

-- ---------- emergency drills ----------
INSERT INTO exercice_urgence (intitule, type_exercice, date_heure, lieu, terminal_id, duree_minutes, statut, bilan)
SELECT x.intitule, x.type, (CURRENT_DATE + x.jour) + x.heure, x.lieu, t.id, x.duree, x.statut, x.bilan
FROM (VALUES
    ('Évacuation du Terminal 1',       'EVACUATION',  -45, TIME '06:30', 'Terminal 1, tous niveaux', 'T1', 40, 'REALISE',
        'Évacuation en 11 min (objectif 12). Point faible : annonce sonore peu audible en zone arrivées.'),
    ('Exercice crash avion (PUS)',      'CRASH_AVION',  21, TIME '09:00', 'Piste 01/19, seuil 01',    NULL, 180, 'PLANIFIE', NULL),
    ('Feu de local technique T2',       'INCENDIE',      7, TIME '14:00', 'Terminal 2, local TGBT',   'T2', 60, 'PLANIFIE', NULL)
) AS x(intitule, type, jour, heure, lieu, terminal, duree, statut, bilan)
LEFT JOIN terminal t ON t.code = x.terminal;

INSERT INTO participant_exercice_urgence (exercice_id, employe_id, role_exercice, present)
SELECT ex.id, e.id, x.role, x.present
FROM (VALUES
    ('Évacuation du Terminal 1', 'E-0001', 'Directeur des opérations de secours', TRUE),
    ('Évacuation du Terminal 1', 'E-0007', 'Guide-file zone départs',             TRUE),
    ('Évacuation du Terminal 1', 'E-0008', 'Serre-file zone arrivées',            FALSE),
    ('Évacuation du Terminal 1', 'E-0006', 'Comptage au point de rassemblement',  TRUE),
    ('Exercice crash avion (PUS)', 'E-0001', 'Poste de commandement',             NULL),
    ('Exercice crash avion (PUS)', 'E-0003', 'Équipe technique',                  NULL),
    ('Exercice crash avion (PUS)', 'E-0007', 'Bouclage sûreté',                   NULL)
) AS x(exercice, matricule, role, present)
JOIN exercice_urgence ex ON ex.intitule = x.exercice
JOIN employe e           ON e.matricule = x.matricule;
