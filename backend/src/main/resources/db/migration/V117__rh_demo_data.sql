-- =====================================================================
-- V117 - Module A1 "RH et administration": demo data
-- =====================================================================
-- Dates are relative to the day the migration runs (CURRENT_DATE).
-- Some accounts of V2/V104 are linked to an employee record.
-- =====================================================================

UPDATE departement SET description = x.description
FROM (VALUES
    ('DIR',   'Direction générale et stratégie'),
    ('OPS',   'Exploitation des vols, pistes et terminaux'),
    ('MAINT', 'Maintenance des équipements et des infrastructures'),
    ('FIN',   'Comptabilité, facturation et budgets'),
    ('COM',   'Commercial, concessions et communication'),
    ('LOG',   'Achats, stocks et logistique')
) AS x(code, description)
WHERE departement.code = x.code;

INSERT INTO departement (code, nom, description) VALUES
    ('RH',  'Ressources humaines', 'Personnel, formation, plannings et congés'),
    ('SUR', 'Sûreté aéroportuaire', 'Contrôles, badges et accès aux zones');

-- ---------- positions ----------
INSERT INTO poste_employe (code, intitule, departement_id, niveau, salaire_min, salaire_max)
SELECT x.code, x.intitule, d.id, x.niveau, x.smin, x.smax
FROM (VALUES
    ('DIR-GEN',  'Directeur général',             'DIR',   'CADRE',      9000, 14000),
    ('OPS-CHEF', 'Chef de quart opérations',      'OPS',   'CADRE',      4200,  6000),
    ('OPS-AGT',  'Agent d''exploitation',         'OPS',   'EXECUTION',  1500,  2400),
    ('MNT-TECH', 'Technicien de maintenance',     'MAINT', 'MAITRISE',   2200,  3500),
    ('RH-RESP',  'Responsable RH',                'RH',    'CADRE',      4000,  5800),
    ('SUR-AGT',  'Agent de sûreté',               'SUR',   'EXECUTION',  1400,  2200),
    ('FIN-COMP', 'Comptable',                     'FIN',   'MAITRISE',   2300,  3600),
    ('LOG-MAG',  'Magasinier',                    'LOG',   'EXECUTION',  1300,  2000)
) AS x(code, intitule, departement, niveau, smin, smax)
JOIN departement d ON d.code = x.departement;

-- ---------- employees ----------
INSERT INTO employe (matricule, nom, prenom, email, telephone, date_naissance, date_embauche, departement_id, poste_id,
                     utilisateur_id, statut, solde_conges)
SELECT x.matricule, x.nom, x.prenom, x.email, x.tel, x.naissance, x.embauche, p.departement_id, p.id, u.id, x.statut, x.solde
FROM (VALUES
    ('E-0001', 'Mansouri', 'Youssef', 'operations@airport.tn', '+216 20 000 001', DATE '1985-03-12', DATE '2012-09-01', 'OPS-CHEF', 'ACTIF', 24.0),
    ('E-0002', 'Haddad',   'Leila',   'rh@airport.tn',         '+216 20 000 002', DATE '1988-07-23', DATE '2015-01-05', 'RH-RESP',  'ACTIF', 30.0),
    ('E-0003', 'Jaziri',   'Mehdi',   'technicien@airport.tn', '+216 20 000 003', DATE '1990-11-02', DATE '2016-04-18', 'MNT-TECH', 'ACTIF', 18.5),
    ('E-0004', 'Ben Salem','Amira',   'facturation@airport.tn','+216 20 000 004', DATE '1987-05-30', DATE '2014-10-01', 'FIN-COMP', 'ACTIF', 26.0),
    ('E-0005', 'Gharbi',   'Sonia',   'stock@airport.tn',      '+216 20 000 005', DATE '1992-02-14', DATE '2019-06-03', 'LOG-MAG',  'ACTIF', 30.0),
    ('E-0006', 'Toumi',    'Hichem',  'h.toumi@airport.tn',    '+216 20 000 006', DATE '1995-08-09', DATE '2021-03-15', 'OPS-AGT',  'ACTIF', 12.0),
    ('E-0007', 'Ayadi',    'Nour',    'n.ayadi@airport.tn',    '+216 20 000 007', DATE '1997-12-01', DATE '2022-11-07', 'SUR-AGT',  'ACTIF', 22.0),
    ('E-0008', 'Kefi',     'Rami',    'r.kefi@airport.tn',     '+216 20 000 008', DATE '1993-04-17', DATE '2020-01-20', 'SUR-AGT',  'ACTIF',  8.0),
    ('E-0009', 'Chebbi',   'Ons',     'o.chebbi@airport.tn',   '+216 20 000 009', DATE '1999-09-25', DATE '2024-09-02', 'OPS-AGT',  'ACTIF', 30.0),
    ('E-0010', 'Riahi',    'Karim',   'k.riahi@airport.tn',    NULL,              DATE '1980-01-11', DATE '2008-05-12', 'MNT-TECH', 'SORTI',  0.0)
) AS x(matricule, nom, prenom, email, tel, naissance, embauche, poste, statut, solde)
JOIN poste_employe p    ON p.code = x.poste
LEFT JOIN utilisateur u ON u.email = x.email;

INSERT INTO contrat_employe (employe_id, type_contrat, date_debut, date_fin, salaire_mensuel)
SELECT e.id, x.type_contrat, x.debut, x.fin, x.salaire
FROM (VALUES
    ('E-0001', 'CDI',   DATE '2012-09-01', NULL,              5200),
    ('E-0002', 'CDI',   DATE '2015-01-05', NULL,              4900),
    ('E-0003', 'CDI',   DATE '2016-04-18', NULL,              2900),
    ('E-0004', 'CDI',   DATE '2014-10-01', NULL,              3100),
    ('E-0005', 'CDI',   DATE '2019-06-03', NULL,              1700),
    ('E-0006', 'CDD',   DATE '2021-03-15', DATE '2022-03-14', 1600),
    ('E-0006', 'CDI',   DATE '2022-03-15', NULL,              1900),
    ('E-0007', 'CDI',   DATE '2022-11-07', NULL,              1800),
    ('E-0008', 'CDI',   DATE '2020-01-20', NULL,              1750),
    ('E-0009', 'STAGE', DATE '2024-09-02', DATE '2025-02-28',  600),
    ('E-0009', 'CDD',   DATE '2025-03-01', CURRENT_DATE + 120, 1500),
    ('E-0010', 'CDI',   DATE '2008-05-12', DATE '2025-12-31', 3400)
) AS x(matricule, type_contrat, debut, fin, salaire)
JOIN employe e ON e.matricule = x.matricule;

-- ---------- skills, clearances, training ----------
INSERT INTO competence (code, libelle, categorie, validite_mois) VALUES
    ('SUR-ACCES',   'Habilitation sûreté zones critiques',  'SURETE',       24),
    ('SUR-RX',      'Imagerie RX - contrôle des bagages',  'SURETE',       12),
    ('ENGIN-PISTE', 'Conduite d''engins de piste',         'HABILITATION', 36),
    ('ELEC-B2',     'Habilitation électrique B2',          'HABILITATION', 36),
    ('ANGLAIS-B2',  'Anglais niveau B2',                   'LANGUE',       NULL),
    ('MANAGER',     'Management d''équipe',                'MANAGEMENT',   NULL);

INSERT INTO employe_competence (employe_id, competence_id, niveau, date_obtention, date_expiration)
SELECT e.id, c.id, x.niveau, x.obtention,
       CASE WHEN c.validite_mois IS NULL THEN NULL ELSE (x.obtention + make_interval(months => c.validite_mois))::date END
FROM (VALUES
    ('E-0001', 'SUR-ACCES',   'EXPERT',   CURRENT_DATE - 300),
    ('E-0001', 'MANAGER',     'CONFIRME', DATE '2018-06-01'),
    ('E-0001', 'ANGLAIS-B2',  'CONFIRME', DATE '2012-06-01'),
    ('E-0003', 'ELEC-B2',     'EXPERT',   CURRENT_DATE - 500),
    ('E-0003', 'ENGIN-PISTE', 'CONFIRME', CURRENT_DATE - 1080 + 20),
    ('E-0006', 'ENGIN-PISTE', 'CONFIRME', CURRENT_DATE - 200),
    ('E-0007', 'SUR-ACCES',   'CONFIRME', CURRENT_DATE - 100),
    ('E-0007', 'SUR-RX',      'CONFIRME', CURRENT_DATE - 350),
    ('E-0008', 'SUR-ACCES',   'CONFIRME', CURRENT_DATE - 750),
    ('E-0008', 'SUR-RX',      'DEBUTANT', CURRENT_DATE - 60)
) AS x(matricule, competence, niveau, obtention)
JOIN employe e    ON e.matricule = x.matricule
JOIN competence c ON c.code = x.competence;

INSERT INTO formation (code, intitule, organisme, competence_id, duree_heures, date_debut, date_fin, places_max)
SELECT x.code, x.intitule, x.organisme, c.id, x.duree, CURRENT_DATE + x.debut, CURRENT_DATE + x.fin, x.places
FROM (VALUES
    ('F-SUR-01', 'Recyclage sûreté zones critiques', 'OACI Formation',     'SUR-ACCES',   14, -20, -18, 12),
    ('F-ENG-02', 'Conduite d''engins de piste',      'Centre technique',   'ENGIN-PISTE', 21,  10,  12,  8),
    ('F-ANG-03', 'Anglais aéronautique',             'Institut des langues','ANGLAIS-B2', 40,  30,  60, 15)
) AS x(code, intitule, organisme, competence, duree, debut, fin, places)
JOIN competence c ON c.code = x.competence;

INSERT INTO employe_formation (formation_id, employe_id, statut)
SELECT f.id, e.id, x.statut
FROM (VALUES
    ('F-SUR-01', 'E-0008', 'SUIVIE'),
    ('F-SUR-01', 'E-0007', 'VALIDEE'),
    ('F-ENG-02', 'E-0003', 'INSCRIT'),
    ('F-ENG-02', 'E-0009', 'INSCRIT'),
    ('F-ANG-03', 'E-0006', 'INSCRIT')
) AS x(formation, matricule, statut)
JOIN formation f ON f.code = x.formation
JOIN employe e   ON e.matricule = x.matricule;

-- ---------- schedule of the week and time clock of today ----------
INSERT INTO planning_travail (departement_id, libelle, date_debut, date_fin, statut)
SELECT d.id, x.libelle, CURRENT_DATE - x.avant, CURRENT_DATE + x.apres, x.statut
FROM (VALUES ('OPS', 'Quarts opérations - semaine en cours', 2, 4, 'PUBLIE'),
             ('SUR', 'Postes sûreté - semaine en cours',      2, 4, 'PUBLIE')) AS x(departement, libelle, avant, apres, statut)
JOIN departement d ON d.code = x.departement;

INSERT INTO affectation_planning (planning_id, employe_id, date_jour, heure_debut, heure_fin, poste_travail)
SELECT p.id, e.id, CURRENT_DATE + x.jour, x.debut, x.fin, x.poste
FROM (VALUES
    ('OPS', 'E-0001', 0, TIME '06:00', TIME '14:00', 'Chef de quart'),
    ('OPS', 'E-0006', 0, TIME '06:00', TIME '14:00', 'Coordination escales'),
    ('OPS', 'E-0009', 0, TIME '14:00', TIME '22:00', 'Coordination escales'),
    ('OPS', 'E-0006', 1, TIME '14:00', TIME '22:00', 'Coordination escales'),
    ('SUR', 'E-0007', 0, TIME '05:00', TIME '13:00', 'PIF Terminal 1'),
    ('SUR', 'E-0008', 0, TIME '13:00', TIME '21:00', 'PIF Terminal 1')
) AS x(departement, matricule, jour, debut, fin, poste)
JOIN departement d     ON d.code = x.departement
JOIN planning_travail p ON p.departement_id = d.id
JOIN employe e          ON e.matricule = x.matricule;

INSERT INTO pointage (employe_id, date_jour, heure_entree, heure_sortie, retard_minutes)
SELECT e.id, CURRENT_DATE + x.jour, CURRENT_DATE + x.jour + x.entree,
       CASE WHEN x.sortie IS NULL THEN NULL ELSE CURRENT_DATE + x.jour + x.sortie END, x.retard
FROM (VALUES
    ('E-0001', -1, TIME '05:55', TIME '14:05',  0),
    ('E-0006', -1, TIME '06:12', TIME '14:00', 12),
    ('E-0007', -1, TIME '04:58', TIME '13:02',  0),
    ('E-0001',  0, TIME '05:58', NULL::time,    0),
    ('E-0006',  0, TIME '06:20', NULL,         20),
    ('E-0007',  0, TIME '05:01', NULL,          1)
) AS x(matricule, jour, entree, sortie, retard)
JOIN employe e ON e.matricule = x.matricule;

-- ---------- leave ----------
INSERT INTO demande_conge (employe_id, type_conge, date_debut, date_fin, nombre_jours, motif, statut, date_demande)
SELECT e.id, x.type_conge, CURRENT_DATE + x.debut, CURRENT_DATE + x.fin, x.jours, x.motif, x.statut,
       CURRENT_TIMESTAMP - x.depuis
FROM (VALUES
    ('E-0003', 'ANNUEL',       14, 18, 5, 'Vacances',              'EN_ATTENTE', INTERVAL '2 days'),
    ('E-0004', 'ANNUEL',       20, 24, 5, 'Congé familial',        'APPROUVEE',  INTERVAL '10 days'),
    ('E-0008', 'ANNUEL',       21, 32, 9, 'Voyage',                'REFUSEE',    INTERVAL '6 days'),
    ('E-0005', 'EXCEPTIONNEL',  7,  7, 1, 'Mariage d''un proche',  'EN_ATTENTE', INTERVAL '1 day')
) AS x(matricule, type_conge, debut, fin, jours, motif, statut, depuis)
JOIN employe e ON e.matricule = x.matricule;

INSERT INTO decision_conge (demande_id, decision, commentaire, decideur, date_decision)
SELECT d.id, d.statut, x.commentaire, 'rh@airport.tn', d.date_demande + INTERVAL '1 day'
FROM demande_conge d
JOIN employe e ON e.id = d.employe_id
JOIN (VALUES ('E-0004', 'Bon congé'), ('E-0008', 'Solde insuffisant et période de forte activité')) AS x(matricule, commentaire)
     ON x.matricule = e.matricule
WHERE d.statut IN ('APPROUVEE', 'REFUSEE');

-- ---------- zones, badges, authorisations, door log ----------
INSERT INTO zone_aeroport (code, nom, niveau_surete, terminal_id)
SELECT x.code, x.nom, x.niveau, t.id
FROM (VALUES
    ('HALL-T1',   'Hall public Terminal 1',     'PUBLIC',    'T1'),
    ('ZR-BAG',    'Tri bagages',                'RESTREINT', 'T1'),
    ('ZR-FRET',   'Magasin fret',               'RESTREINT', NULL),
    ('ZSAR-PIST', 'Piste et aires de trafic',   'CRITIQUE',  NULL),
    ('ZSAR-SALL', 'Salle d''embarquement côté piste', 'CRITIQUE', 'T1')
) AS x(code, nom, niveau, terminal)
LEFT JOIN terminal t ON t.code = x.terminal;

INSERT INTO badge_acces (numero, employe_id, date_emission, date_expiration, statut)
SELECT x.numero, e.id, CURRENT_DATE - x.emis, CURRENT_DATE + x.expire, x.statut
FROM (VALUES
    ('BDG-100001', 'E-0001', 400, 330, 'ACTIF'),
    ('BDG-100003', 'E-0003', 200, 165, 'ACTIF'),
    ('BDG-100006', 'E-0006', 350,  20, 'ACTIF'),
    ('BDG-100007', 'E-0007', 100, 630, 'ACTIF'),
    ('BDG-100008', 'E-0008', 700,  30, 'ACTIF'),
    ('BDG-100010', 'E-0010', 900,  10, 'SUSPENDU')
) AS x(numero, matricule, emis, expire, statut)
JOIN employe e ON e.matricule = x.matricule;

INSERT INTO autorisation_zone (badge_id, zone_id, date_debut, date_fin)
SELECT b.id, z.id, b.date_emission, NULL
FROM (VALUES
    ('BDG-100001', 'ZR-BAG'), ('BDG-100001', 'ZSAR-PIST'), ('BDG-100001', 'ZSAR-SALL'),
    ('BDG-100003', 'ZR-BAG'),
    ('BDG-100006', 'ZR-BAG'), ('BDG-100006', 'ZR-FRET'),
    ('BDG-100007', 'ZSAR-SALL'), ('BDG-100007', 'ZR-BAG'),
    ('BDG-100008', 'ZSAR-SALL')
) AS x(badge, zone)
JOIN badge_acces b   ON b.numero = x.badge
JOIN zone_aeroport z ON z.code = x.zone;

INSERT INTO journal_acces_zone (badge_id, numero_badge, zone_id, date_heure, sens, resultat, motif_refus)
SELECT b.id, x.numero, z.id, CURRENT_TIMESTAMP - x.depuis, x.sens, x.resultat, x.motif
FROM (VALUES
    ('BDG-100001', 'ZSAR-PIST', INTERVAL '3 hours',   'ENTREE', 'AUTORISE', NULL),
    ('BDG-100006', 'ZSAR-PIST', INTERVAL '2 hours',   'ENTREE', 'REFUSE',   'Aucune autorisation pour cette zone'),
    ('BDG-100007', 'ZSAR-SALL', INTERVAL '90 minutes','ENTREE', 'AUTORISE', NULL),
    ('BDG-100010', 'ZR-BAG',    INTERVAL '1 hour',    'ENTREE', 'REFUSE',   'Badge SUSPENDU'),
    ('BDG-999999', 'ZR-FRET',   INTERVAL '30 minutes','ENTREE', 'REFUSE',   'Badge inconnu')
) AS x(numero, zone, depuis, sens, resultat, motif)
JOIN zone_aeroport z     ON z.code = x.zone
LEFT JOIN badge_acces b  ON b.numero = x.numero;
