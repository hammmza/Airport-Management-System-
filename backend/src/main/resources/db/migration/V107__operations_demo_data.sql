-- =====================================================================
-- V107 - Module A2 "Vols et opérations": demo data
-- =====================================================================
-- Dates are relative to the day the migration runs (CURRENT_DATE), like V2.
-- The rules checked by the services (no overlap, aircraft rotation) are
-- respected by these rows.
-- =====================================================================

UPDATE compagnie_aerienne SET code_oaci = 'TAR' WHERE code_iata = 'TU';
UPDATE compagnie_aerienne SET code_oaci = 'LBT' WHERE code_iata = 'BJ';
UPDATE compagnie_aerienne SET code_oaci = 'AFR' WHERE code_iata = 'AF';

-- ---------- fleet ----------
INSERT INTO modele_avion (code, constructeur, designation, capacite_economique, capacite_affaires, autonomie_km) VALUES
    ('A320N', 'Airbus',  'A320neo',     162, 18, 6300),
    ('A321',  'Airbus',  'A321-200',    200, 20, 5900),
    ('B738',  'Boeing',  '737-800',     168, 12, 5400),
    ('A332',  'Airbus',  'A330-200',    238, 26, 13400),
    ('AT72',  'ATR',     'ATR 72-600',   70,  0, 1500);

INSERT INTO avion (immatriculation, modele_id, compagnie_id, date_mise_service, statut)
SELECT a.immat, m.id, c.id, a.mise_service, a.statut
FROM (VALUES
    ('TS-IMW', 'A320N', 'TU', DATE '2021-05-12', 'EN_SERVICE'),
    ('TS-IMV', 'A320N', 'TU', DATE '2022-03-01', 'EN_SERVICE'),
    ('TS-IOR', 'B738',  'TU', DATE '2015-09-20', 'EN_SERVICE'),
    ('TS-ION', 'A332',  'TU', DATE '2014-06-02', 'EN_MAINTENANCE'),
    ('TS-INA', 'A321',  'BJ', DATE '2019-04-15', 'EN_SERVICE'),
    ('TS-INB', 'A320N', 'BJ', DATE '2023-01-10', 'EN_SERVICE'),
    ('F-HPNA', 'A320N', 'AF', DATE '2020-11-30', 'EN_SERVICE'),
    ('F-HPNB', 'A320N', 'AF', DATE '2021-02-18', 'EN_SERVICE')
) AS a(immat, modele, compagnie, mise_service, statut)
JOIN modele_avion m       ON m.code = a.modele
JOIN compagnie_aerienne c ON c.code_iata = a.compagnie;

-- Aircraft of the flights created in V2 (at least 45 min between two flights of TS-IMW).
UPDATE vol SET avion_id = (SELECT id FROM avion WHERE immatriculation = 'TS-IMW') WHERE numero_vol IN ('TU712', 'TU514');
UPDATE vol SET avion_id = (SELECT id FROM avion WHERE immatriculation = 'TS-IOR') WHERE numero_vol = 'TU851';
UPDATE vol SET avion_id = (SELECT id FROM avion WHERE immatriculation = 'TS-INA') WHERE numero_vol IN ('BJ204', 'BJ318');
UPDATE vol SET avion_id = (SELECT id FROM avion WHERE immatriculation = 'F-HPNA') WHERE numero_vol = 'AF1185';

-- ---------- flights of the day ----------
INSERT INTO vol (numero_vol, compagnie_id, avion_id, aeroport_depart, aeroport_arrivee,
                 date_heure_depart, date_heure_arrivee, capacite, statut, date_heure_depart_reelle)
SELECT v.numero, c.id, a.id, v.depart, v.arrivee,
       CURRENT_DATE + v.heure_depart, CURRENT_DATE + v.heure_depart + v.duree,
       v.capacite, v.statut,
       CASE WHEN v.statut = 'PARTI' THEN CURRENT_DATE + v.heure_depart + INTERVAL '8 minutes' END
FROM (VALUES
    ('TU202',  'TU', 'TS-IOR', 'Tunis-Carthage', 'Djerba-Zarzis',  TIME '07:00', INTERVAL '1 hour',               150, 'PARTI'),
    ('BJ110',  'BJ', 'TS-INB', 'Tunis-Carthage', 'Paris-Orly',     TIME '09:30', INTERVAL '2 hours 30 minutes',  180, 'RETARDE'),
    ('AF2185', 'AF', 'F-HPNB', 'Paris-CDG',      'Tunis-Carthage', TIME '11:00', INTERVAL '2 hours 20 minutes',  174, 'PROGRAMME'),
    ('TU745',  'TU', 'TS-IMV', 'Tunis-Carthage', 'Marseille',      TIME '15:00', INTERVAL '1 hour 35 minutes',   180, 'PROGRAMME')
) AS v(numero, compagnie, immat, depart, arrivee, heure_depart, duree, capacite, statut)
JOIN compagnie_aerienne c ON c.code_iata = v.compagnie
JOIN avion a              ON a.immatriculation = v.immat;

-- ---------- infrastructure ----------
INSERT INTO terminal (code, nom, capacite_passagers_heure) VALUES
    ('T1', 'Terminal 1 - International', 3500),
    ('T2', 'Terminal 2 - Régional',      1200);

INSERT INTO porte_embarquement (code, terminal_id, type_porte, statut)
SELECT p.code, t.id, p.type_porte, p.statut
FROM (VALUES
    ('A1', 'T1', 'CONTACT',  'DISPONIBLE'), ('A2', 'T1', 'CONTACT',  'DISPONIBLE'),
    ('A3', 'T1', 'CONTACT',  'DISPONIBLE'), ('A4', 'T1', 'AU_LARGE', 'EN_MAINTENANCE'),
    ('B1', 'T2', 'CONTACT',  'DISPONIBLE'), ('B2', 'T2', 'AU_LARGE', 'DISPONIBLE'),
    ('B3', 'T2', 'AU_LARGE', 'FERME')
) AS p(code, terminal, type_porte, statut)
JOIN terminal t ON t.code = p.terminal;

INSERT INTO piste (code, longueur_m, largeur_m, revetement, statut) VALUES
    ('01/19', 3200, 45, 'Asphalte', 'DISPONIBLE'),
    ('11/29', 2840, 45, 'Asphalte', 'DISPONIBLE');

INSERT INTO poste_stationnement_avion (code, terminal_id, type_poste, statut)
SELECT p.code, t.id, p.type_poste, 'DISPONIBLE'
FROM (VALUES
    ('P01', 'T1', 'CONTACT'), ('P02', 'T1', 'CONTACT'), ('P03', 'T1', 'CONTACT'),
    ('P04', 'T2', 'CONTACT'), ('P05', NULL, 'AU_LARGE'), ('P06', NULL, 'AU_LARGE')
) AS p(code, terminal, type_poste)
LEFT JOIN terminal t ON t.code = p.terminal;

INSERT INTO hangar (code, nom, capacite_avions, statut) VALUES
    ('H1', 'Hangar de maintenance lourde', 2, 'DISPONIBLE'),
    ('H2', 'Hangar de maintenance légère', 1, 'DISPONIBLE');

INSERT INTO comptoir_enregistrement (code, terminal_id, statut)
SELECT c.code, t.id, c.statut
FROM (VALUES ('C01', 'T1', 'DISPONIBLE'), ('C02', 'T1', 'DISPONIBLE'), ('C03', 'T1', 'DISPONIBLE'),
             ('C04', 'T1', 'FERME'),      ('C05', 'T2', 'DISPONIBLE'), ('C06', 'T2', 'DISPONIBLE'))
     AS c(code, terminal, statut)
JOIN terminal t ON t.code = c.terminal;

INSERT INTO carrousel_bagage (code, terminal_id, statut)
SELECT c.code, t.id, 'DISPONIBLE'
FROM (VALUES ('K1', 'T1'), ('K2', 'T1'), ('K3', 'T2')) AS c(code, terminal)
JOIN terminal t ON t.code = c.terminal;

-- ---------- ground handling ----------
INSERT INTO societe_handling (code, nom, telephone, email) VALUES
    ('TAH', 'Tunisair Handling',       '+216 71 754 000', 'operations@tunisairhandling.tn'),
    ('SWP', 'Swissport Tunisie',       '+216 71 755 100', 'tunis@swissport.example'),
    ('NCS', 'Nord Catering Services',  '+216 71 756 200', NULL);

INSERT INTO engin_piste (code, type_engin, societe_handling_id, statut)
SELECT e.code, e.type_engin, s.id, e.statut
FROM (VALUES
    ('TR-01',  'TRACTEUR',         'TAH', 'DISPONIBLE'),
    ('TR-02',  'TRACTEUR',         'SWP', 'DISPONIBLE'),
    ('PB-01',  'PASSERELLE',       'TAH', 'DISPONIBLE'),
    ('CC-01',  'CAMION_CARBURANT', 'SWP', 'DISPONIBLE'),
    ('BUS-01', 'BUS_PISTE',        'TAH', 'EN_MAINTENANCE'),
    ('CH-01',  'CHARGEUR',         'NCS', 'DISPONIBLE')
) AS e(code, type_engin, societe, statut)
JOIN societe_handling s ON s.code = e.societe;

-- ---------- crews ----------
INSERT INTO membre_equipage (matricule, nom, prenom, fonction, compagnie_id, numero_licence)
SELECT m.matricule, m.nom, m.prenom, m.fonction, c.id, m.licence
FROM (VALUES
    ('TU-P001', 'Gharbi',   'Nabil',  'COMMANDANT',  'TU', 'TN-ATPL-1021'),
    ('TU-P002', 'Saidi',    'Ines',   'COPILOTE',    'TU', 'TN-CPL-2044'),
    ('TU-C001', 'Mejri',    'Rania',  'CHEF_CABINE', 'TU', NULL),
    ('TU-C002', 'Khelifi',  'Aymen',  'PNC',         'TU', NULL),
    ('BJ-P001', 'Ayari',    'Sami',   'COMMANDANT',  'BJ', 'TN-ATPL-1187'),
    ('BJ-P002', 'Brahmi',   'Olfa',   'COPILOTE',    'BJ', 'TN-CPL-2311')
) AS m(matricule, nom, prenom, fonction, compagnie, licence)
JOIN compagnie_aerienne c ON c.code_iata = m.compagnie;

INSERT INTO equipage_vol (vol_id, membre_id)
SELECT v.id, m.id FROM vol v JOIN membre_equipage m ON m.matricule IN ('TU-P001', 'TU-P002', 'TU-C001', 'TU-C002')
WHERE v.numero_vol = 'TU745' AND v.date_heure_depart::date = CURRENT_DATE;

INSERT INTO equipage_vol (vol_id, membre_id)
SELECT v.id, m.id FROM vol v JOIN membre_equipage m ON m.matricule IN ('BJ-P001', 'BJ-P002')
WHERE v.numero_vol = 'BJ110' AND v.date_heure_depart::date = CURRENT_DATE;

-- ---------- assignments of the flights of the day ----------
-- Gate: 60 min before departure until departure (same window as AffectationPorteService).
INSERT INTO affectation_porte_vol (vol_id, porte_id, debut, fin)
SELECT v.id, p.id, v.date_heure_depart - INTERVAL '60 minutes', v.date_heure_depart
FROM (VALUES ('TU202', 'B1'), ('BJ110', 'A1'), ('TU745', 'A2')) AS x(numero, porte)
JOIN vol v                ON v.numero_vol = x.numero AND v.date_heure_depart::date = CURRENT_DATE
JOIN porte_embarquement p ON p.code = x.porte;

-- Check-in counters: 3 h to 45 min before departure.
INSERT INTO affectation_comptoir_vol (vol_id, comptoir_id, debut, fin)
SELECT v.id, c.id, v.date_heure_depart - INTERVAL '3 hours', v.date_heure_depart - INTERVAL '45 minutes'
FROM (VALUES ('BJ110', 'C01'), ('BJ110', 'C02'), ('TU745', 'C03'), ('TU202', 'C05'))
     AS x(numero, comptoir)
JOIN vol v                     ON v.numero_vol = x.numero AND v.date_heure_depart::date = CURRENT_DATE
JOIN comptoir_enregistrement c ON c.code = x.comptoir;

-- Carousel for the arriving Air France flight.
INSERT INTO affectation_carrousel_vol (vol_id, carrousel_id, debut, fin)
SELECT v.id, k.id, v.date_heure_arrivee, v.date_heure_arrivee + INTERVAL '45 minutes'
FROM vol v JOIN carrousel_bagage k ON k.code = 'K1'
WHERE v.numero_vol = 'AF2185' AND v.date_heure_depart::date = CURRENT_DATE;

-- Runway slots (take-off: departure + 5 min).
INSERT INTO creneau_vol (vol_id, piste_id, type_mouvement, debut, fin)
SELECT v.id, p.id, 'DECOLLAGE', v.date_heure_depart, v.date_heure_depart + INTERVAL '5 minutes'
FROM vol v JOIN piste p ON p.code = '01/19'
WHERE v.numero_vol IN ('TU202', 'BJ110', 'TU745') AND v.date_heure_depart::date = CURRENT_DATE;

INSERT INTO creneau_vol (vol_id, piste_id, type_mouvement, debut, fin)
SELECT v.id, p.id, 'ATTERRISSAGE', v.date_heure_arrivee - INTERVAL '5 minutes', v.date_heure_arrivee
FROM vol v JOIN piste p ON p.code = '11/29'
WHERE v.numero_vol = 'AF2185' AND v.date_heure_depart::date = CURRENT_DATE;

-- Air France aircraft parked after landing, with its turnaround.
INSERT INTO affectation_stationnement_avion (poste_id, avion_id, vol_id, debut, fin)
SELECT p.id, v.avion_id, v.id, v.date_heure_arrivee, v.date_heure_arrivee + INTERVAL '2 hours'
FROM vol v JOIN poste_stationnement_avion p ON p.code = 'P02'
WHERE v.numero_vol = 'AF2185' AND v.date_heure_depart::date = CURRENT_DATE;

INSERT INTO escale_avion (avion_id, vol_arrivee_id, poste_id, arrivee_prevue, depart_prevu, statut)
SELECT v.avion_id, v.id, p.id, v.date_heure_arrivee, v.date_heure_arrivee + INTERVAL '2 hours', 'PREVUE'
FROM vol v JOIN poste_stationnement_avion p ON p.code = 'P02'
WHERE v.numero_vol = 'AF2185' AND v.date_heure_depart::date = CURRENT_DATE;

INSERT INTO tache_sol (escale_id, societe_handling_id, engin_id, type_tache, debut_prevu, fin_prevue, statut)
SELECT e.id, s.id, g.id, t.type_tache,
       e.arrivee_prevue + t.decalage, e.arrivee_prevue + t.decalage + t.duree, 'PLANIFIEE'
FROM (VALUES
    ('SWP', 'CC-01', 'AVITAILLEMENT', INTERVAL '20 minutes', INTERVAL '30 minutes'),
    ('TAH', 'CH-01', 'BAGAGES',       INTERVAL '5 minutes',  INTERVAL '40 minutes'),
    ('NCS', NULL,    'CATERING',      INTERVAL '30 minutes', INTERVAL '35 minutes'),
    ('TAH', 'TR-01', 'REPOUSSAGE',    INTERVAL '110 minutes', INTERVAL '10 minutes')
) AS t(societe, engin, type_tache, decalage, duree)
JOIN societe_handling s ON s.code = t.societe
LEFT JOIN engin_piste g ON g.code = t.engin
CROSS JOIN escale_avion e;

INSERT INTO affectation_hangar (hangar_id, avion_id, debut, fin, motif)
SELECT h.id, a.id, CURRENT_DATE - INTERVAL '2 days', CURRENT_DATE + INTERVAL '5 days', 'Visite C programmée'
FROM hangar h JOIN avion a ON a.immatriculation = 'TS-ION'
WHERE h.code = 'H1';

-- ---------- history ----------
INSERT INTO mouvement_vol (vol_id, type_mouvement, nouveau_statut, date_heure, commentaire, auteur)
SELECT id, 'CREATION', 'PROGRAMME', CURRENT_DATE - INTERVAL '7 days', 'Programme de vols de la saison', 'système'
FROM vol;

INSERT INTO mouvement_vol (vol_id, type_mouvement, ancien_statut, nouveau_statut, date_heure, commentaire, auteur)
SELECT v.id, 'STATUT', x.ancien, x.nouveau, v.date_heure_depart + x.decalage, x.commentaire, 'operations@airport.tn'
FROM (VALUES
    ('TU202', 'PROGRAMME',    'EMBARQUEMENT', INTERVAL '-40 minutes', NULL),
    ('TU202', 'EMBARQUEMENT', 'PARTI',        INTERVAL '8 minutes',   NULL),
    ('BJ110', 'PROGRAMME',    'RETARDE',      INTERVAL '-90 minutes', 'Arrivée tardive de l''avion')
) AS x(numero, ancien, nouveau, decalage, commentaire)
JOIN vol v ON v.numero_vol = x.numero AND v.date_heure_depart::date = CURRENT_DATE;
