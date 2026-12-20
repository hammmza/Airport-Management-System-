-- =====================================================================
-- V109 - Module B2 "Parking, transports et location": demo data
-- =====================================================================
-- Times are relative to the moment the migration runs (CURRENT_TIMESTAMP /
-- CURRENT_DATE): vehicles inside entered a few hours ago, bookings and trips
-- are in the future. The rows respect the "no overlap" rules of the services.
-- =====================================================================

-- ---------- car parks, spaces, rates ----------
INSERT INTO parking_voiture (code, nom, type_parking, capacite, couvert) VALUES
    ('P1', 'Parking courte durée',   'COURTE_DUREE', 300, TRUE),
    ('P2', 'Parking longue durée',   'LONGUE_DUREE', 800, FALSE),
    ('PM', 'Dépose-minute',          'MINUTE',        40, FALSE),
    ('PP', 'Parking du personnel',   'PERSONNEL',    150, FALSE);

INSERT INTO place_parking (parking_id, numero, type_place)
SELECT p.id, x.numero, x.type_place
FROM (VALUES
    ('P1', 'A01', 'STANDARD'), ('P1', 'A02', 'STANDARD'), ('P1', 'A03', 'STANDARD'),
    ('P1', 'A04', 'STANDARD'), ('P1', 'A05', 'PMR'),      ('P1', 'A06', 'ELECTRIQUE'),
    ('P2', 'B01', 'STANDARD'), ('P2', 'B02', 'STANDARD'), ('P2', 'B03', 'STANDARD'),
    ('P2', 'B04', 'PMR'),      ('PM', 'M01', 'STANDARD'), ('PM', 'M02', 'STANDARD')
) AS x(parking, numero, type_place)
JOIN parking_voiture p ON p.code = x.parking;

INSERT INTO tarif_parking (parking_id, libelle, franchise_minutes, prix_heure, plafond_jour, date_debut)
SELECT p.id, x.libelle, x.franchise, x.prix_heure, x.plafond, DATE '2026-01-01'
FROM (VALUES
    ('P1', 'Courte durée 2026',  15, 2.000,  20.000),
    ('P2', 'Longue durée 2026',  15, 1.000,  12.000),
    ('PM', 'Dépose-minute 2026', 10, 3.000,  30.000),
    ('PP', 'Personnel (gratuit)', 0, 0.000,   0.000)
) AS x(parking, libelle, franchise, prix_heure, plafond)
JOIN parking_voiture p ON p.code = x.parking;

-- ---------- bookings (future) ----------
INSERT INTO reservation_parking (reference, place_id, client_nom, client_email, immatriculation,
                                 debut, fin, montant_estime, statut, date_creation)
SELECT x.reference, pl.id, x.nom, x.email, x.immat,
       CURRENT_DATE + x.jour_debut + TIME '06:00', CURRENT_DATE + x.jour_fin + TIME '22:00',
       x.montant, 'CONFIRMEE', CURRENT_TIMESTAMP - INTERVAL '3 days'
FROM (VALUES
    ('PDEMO001', 'P2', 'B01', 'Sami Trabelsi', 'sami.trabelsi@example.tn', '215 TU 4521', 1, 8, 96.000),
    ('PDEMO002', 'P1', 'A05', 'Nadia Chaabane', 'nadia.chaabane@example.tn', '198 TU 7730', 2, 2, 20.000),
    ('PDEMO003', 'P2', 'B02', 'Karim Jlassi', 'karim.jlassi@example.tn', '230 TU 1188', 3, 10, 96.000)
) AS x(reference, parking, numero, nom, email, immat, jour_debut, jour_fin, montant)
JOIN parking_voiture p ON p.code = x.parking
JOIN place_parking pl  ON pl.parking_id = p.id AND pl.numero = x.numero;

-- ---------- stays: 4 vehicles inside, 3 finished yesterday ----------
INSERT INTO session_parking (ticket, parking_id, place_id, immatriculation, entree, sortie, montant, statut)
SELECT x.ticket, p.id, pl.id, x.immat,
       CURRENT_TIMESTAMP - x.depuis, x.sortie, x.montant, x.statut
FROM (VALUES
    ('10000001', 'P1', 'A01', '201 TU 1001', INTERVAL '3 hours',  NULL::timestamp, NULL::numeric, 'EN_COURS'),
    ('10000002', 'P1', 'A02', '177 TU 2045', INTERVAL '1 hour',   NULL, NULL, 'EN_COURS'),
    ('10000003', 'P2', NULL,  '160 TU 9911', INTERVAL '2 days',   NULL, NULL, 'EN_COURS'),
    ('10000004', 'PM', 'M01', '225 TU 3302', INTERVAL '8 minutes', NULL, NULL, 'EN_COURS')
) AS x(ticket, parking, numero, immat, depuis, sortie, montant, statut)
JOIN parking_voiture p ON p.code = x.parking
LEFT JOIN place_parking pl ON pl.parking_id = p.id AND pl.numero = x.numero;

INSERT INTO session_parking (ticket, parking_id, immatriculation, entree, sortie, montant, statut)
SELECT x.ticket, p.id, x.immat, CURRENT_DATE - 1 + x.entree, CURRENT_DATE - 1 + x.sortie, x.montant, 'TERMINEE'
FROM (VALUES
    ('10000005', 'P1', '150 TU 4444', TIME '08:10', TIME '10:40',  6.000),
    ('10000006', 'P1', '188 TU 5050', TIME '12:00', TIME '12:12',  0.000),
    ('10000007', 'PM', '209 TU 6767', TIME '17:30', TIME '17:58',  3.000)
) AS x(ticket, parking, immat, entree, sortie, montant)
JOIN parking_voiture p ON p.code = x.parking;

-- ---------- ground transport ----------
INSERT INTO prestataire_transport (nom, type_prestation, telephone, email) VALUES
    ('Taxis de l''aéroport', 'TAXI',    '+216 71 800 100', 'contact@taxis-aeroport.example'),
    ('Navette Carthage',     'NAVETTE', '+216 71 800 200', 'navette@carthage.example'),
    ('Transtu',              'BUS',     '+216 71 800 300', NULL),
    ('VTC Tunis',            'VTC',     '+216 71 800 400', 'pro@vtc-tunis.example');

INSERT INTO vehicule_transport (immatriculation, prestataire_id, type_vehicule, capacite, statut)
SELECT x.immat, p.id, x.type_vehicule, x.capacite, x.statut
FROM (VALUES
    ('NAV-01', 'Navette Carthage',      'MINIBUS', 20, 'DISPONIBLE'),
    ('NAV-02', 'Navette Carthage',      'MINIBUS', 20, 'DISPONIBLE'),
    ('BUS-35', 'Transtu',               'BUS',     50, 'DISPONIBLE'),
    ('TX-101', 'Taxis de l''aéroport',  'BERLINE',  4, 'DISPONIBLE'),
    ('TX-102', 'Taxis de l''aéroport',  'BERLINE',  4, 'EN_MAINTENANCE'),
    ('VTC-07', 'VTC Tunis',             'VAN',      7, 'DISPONIBLE')
) AS x(immat, prestataire, type_vehicule, capacite, statut)
JOIN prestataire_transport p ON p.nom = x.prestataire;

INSERT INTO conducteur_transport (prestataire_id, nom, prenom, numero_permis, telephone)
SELECT p.id, x.nom, x.prenom, x.permis, x.tel
FROM (VALUES
    ('Navette Carthage',     'Hammami',  'Walid',  'TN-D-552001', '+216 22 100 001'),
    ('Navette Carthage',     'Ferchichi','Mouna',  'TN-D-552002', '+216 22 100 002'),
    ('Transtu',              'Bouazizi', 'Hatem',  'TN-D-552003', NULL),
    ('Taxis de l''aéroport', 'Mabrouk',  'Lotfi',  'TN-B-552004', '+216 22 100 004'),
    ('VTC Tunis',            'Zouari',   'Amel',   'TN-B-552005', '+216 22 100 005')
) AS x(prestataire, nom, prenom, permis, tel)
JOIN prestataire_transport p ON p.nom = x.prestataire;

INSERT INTO arret_transport (code, nom, type_arret, adresse) VALUES
    ('T1',  'Terminal 1 - Arrivées',      'TERMINAL', 'Aéroport Tunis-Carthage'),
    ('PKP2','Parking longue durée P2',    'PARKING',  'Aéroport Tunis-Carthage'),
    ('HLAC','Hôtel Les Berges du Lac',    'HOTEL',    'Les Berges du Lac, Tunis'),
    ('CTR', 'Tunis centre - Barcelone',   'VILLE',    'Place Barcelone, Tunis'),
    ('MAR', 'La Marsa',                   'VILLE',    'Avenue Habib Bourguiba, La Marsa');

INSERT INTO ligne_navette (code, nom, frequence_minutes) VALUES
    ('L1', 'Terminal ↔ Parking P2',   15),
    ('L2', 'Aéroport ↔ Tunis centre', 30);

INSERT INTO arret_ligne_navette (ligne_id, arret_id, ordre, minutes_depuis_depart)
SELECT l.id, a.id, x.ordre, x.minutes
FROM (VALUES ('L1', 'T1', 1, 0), ('L1', 'PKP2', 2, 6),
             ('L2', 'T1', 1, 0), ('L2', 'HLAC', 2, 10), ('L2', 'CTR', 3, 25)) AS x(ligne, arret, ordre, minutes)
JOIN ligne_navette l   ON l.code = x.ligne
JOIN arret_transport a ON a.code = x.arret;

INSERT INTO course_navette (ligne_id, vehicule_id, conducteur_id, depart_prevu, arrivee_prevue, statut)
SELECT l.id, v.id, c.id, CURRENT_DATE + 1 + x.depart, CURRENT_DATE + 1 + x.arrivee, 'PLANIFIEE'
FROM (VALUES
    ('L1', 'NAV-01', 'TN-D-552001', TIME '08:00', TIME '08:10'),
    ('L1', 'NAV-01', 'TN-D-552001', TIME '08:15', TIME '08:25'),
    ('L2', 'NAV-02', 'TN-D-552002', TIME '09:00', TIME '09:30'),
    ('L2', 'BUS-35', 'TN-D-552003', TIME '10:00', TIME '10:30')
) AS x(ligne, vehicule, permis, depart, arrivee)
JOIN ligne_navette l        ON l.code = x.ligne
JOIN vehicule_transport v   ON v.immatriculation = x.vehicule
JOIN conducteur_transport c ON c.numero_permis = x.permis;

INSERT INTO reservation_navette (course_id, passager_nom, passager_email, nombre_places, arret_montee_id, arret_descente_id)
SELECT c.id, x.nom, x.email, x.places, m.id, d.id
FROM (VALUES
    ('L2', TIME '09:00', 'Famille Ben Amor', 'benamor@example.tn', 4, 'T1', 'CTR'),
    ('L2', TIME '09:00', 'Julie Martin',     NULL,                 1, 'T1', 'HLAC'),
    ('L1', TIME '08:00', 'Youssef Ghanmi',   'yghanmi@example.tn', 1, 'T1', 'PKP2')
) AS x(ligne, depart, nom, email, places, montee, descente)
JOIN ligne_navette l   ON l.code = x.ligne
JOIN course_navette c  ON c.ligne_id = l.id AND c.depart_prevu = CURRENT_DATE + 1 + x.depart
JOIN arret_transport m ON m.code = x.montee
JOIN arret_transport d ON d.code = x.descente;

INSERT INTO demande_transport (demandeur_nom, demandeur_telephone, type_transport, adresse_prise_en_charge,
                               destination, date_heure_souhaitee, duree_estimee_minutes, nombre_passagers,
                               vehicule_id, conducteur_id, statut, commentaire)
SELECT x.nom, x.tel, x.type_transport, x.depart, x.destination, CURRENT_DATE + 1 + x.heure, x.duree, x.passagers,
       v.id, c.id, x.statut, x.commentaire
FROM (VALUES
    ('Mme Saïdi',      '+216 98 111 222', 'PMR',  'Terminal 1 - porte 3', 'Sousse',     TIME '11:00', 120, 2, NULL,     NULL,          'NOUVELLE', 'Fauteuil roulant'),
    ('M. Laroussi',    '+216 98 333 444', 'TAXI', 'Terminal 1',           'La Marsa',   TIME '14:30',  40, 1, 'TX-101', 'TN-B-552004', 'ACCEPTEE', NULL),
    ('Groupe Lumière', '+216 98 555 666', 'VTC',  'Terminal 1',           'Hammamet',   TIME '16:00',  90, 9, NULL,     NULL,          'REFUSEE',  'Aucun véhicule de 9 places disponible')
) AS x(nom, tel, type_transport, depart, destination, heure, duree, passagers, vehicule, permis, statut, commentaire)
LEFT JOIN vehicule_transport v   ON v.immatriculation = x.vehicule
LEFT JOIN conducteur_transport c ON c.numero_permis = x.permis;

-- ---------- car rental ----------
INSERT INTO client_location (nom, prenom, email, telephone, numero_permis, date_permis) VALUES
    ('Dupont',   'Claire', 'claire.dupont@example.fr', '+33 6 11 22 33 44', 'FR-12AB34567', DATE '2012-05-04'),
    ('Ben Ali',  'Mehdi',  'mehdi.benali@example.tn',  '+216 55 444 333',   'TN-B-778899',  DATE '2018-09-15'),
    ('Rossi',    'Marco',  'marco.rossi@example.it',   '+39 333 1234567',   'IT-U1234567X', DATE '2009-02-20');

INSERT INTO vehicule_location (immatriculation, marque, modele, categorie, tarif_jour, kilometrage, statut) VALUES
    ('240 TU 1001', 'Kia',        'Picanto',  'ECONOMIQUE', 85.000,  18200, 'DISPONIBLE'),
    ('240 TU 1002', 'Volkswagen', 'Polo',     'COMPACTE',  110.000,  25400, 'DISPONIBLE'),
    ('240 TU 1003', 'Peugeot',    '508',      'BERLINE',   180.000,  31050, 'DISPONIBLE'),
    ('240 TU 1004', 'Hyundai',    'Tucson',   'SUV',       220.000,  12400, 'EN_MAINTENANCE');

INSERT INTO reservation_location_vehicule (reference, client_id, vehicule_id, debut, fin, montant, statut)
SELECT x.reference, c.id, v.id, x.debut, x.fin, x.montant, x.statut
FROM (VALUES
    ('LDEMO001', 'claire.dupont@example.fr', '240 TU 1002',
        CURRENT_DATE - 2 + TIME '10:00', CURRENT_DATE + 3 + TIME '10:00', 550.000, 'EN_COURS'),
    ('LDEMO002', 'marco.rossi@example.it',   '240 TU 1003',
        CURRENT_DATE + 5 + TIME '09:00', CURRENT_DATE + 9 + TIME '09:00', 720.000, 'CONFIRMEE')
) AS x(reference, email, immat, debut, fin, montant, statut)
JOIN client_location c   ON c.email = x.email
JOIN vehicule_location v ON v.immatriculation = x.immat;
