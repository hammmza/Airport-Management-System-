-- =====================================================================
-- V111 - Module B3 "Facturation": demo data
-- =====================================================================
-- Invoice totals are NOT typed: they are computed below from the lines,
-- the payments and the credit notes, exactly like FactureService.recalculer.
-- =====================================================================

-- ---------- commercial units, customers, price list ----------
INSERT INTO local_commercial (code, designation, terminal_id, type_local, surface_m2, statut)
SELECT x.code, x.designation, t.id, x.type_local, x.surface, x.statut
FROM (VALUES
    ('B-T1-01', 'Boutique hors taxes - zone départ', 'T1', 'BOUTIQUE',   250.00, 'LOUE'),
    ('R-T1-02', 'Restaurant panoramique',            'T1', 'RESTAURANT', 180.00, 'LOUE'),
    ('C-T1-05', 'Comptoir de location de voitures',  'T1', 'COMPTOIR',    12.00, 'LOUE'),
    ('BU-T2-01','Bureau compagnie',                  'T2', 'BUREAU',      40.00, 'LIBRE'),
    ('E-T2-03', 'Entrepôt de stockage',              'T2', 'ENTREPOT',   300.00, 'EN_TRAVAUX')
) AS x(code, designation, terminal, type_local, surface, statut)
LEFT JOIN terminal t ON t.code = x.terminal;

INSERT INTO client_facturation (code, raison_sociale, type_client, matricule_fiscal, email, telephone, adresse, compagnie_id)
SELECT x.code, x.nom, x.type_client, x.mf, x.email, x.tel, x.adresse, c.id
FROM (VALUES
    ('CLI-TU',  'Tunisair',                   'COMPAGNIE', '0000001A/M/000', 'facturation@tunisair.example', '+216 70 100 100', 'Boulevard du 7 novembre, Tunis', 'TU'),
    ('CLI-BJ',  'Nouvelair',                  'COMPAGNIE', '0000002B/M/000', 'compta@nouvelair.example',     '+216 70 100 200', 'Zone touristique, Monastir',     'BJ'),
    ('CLI-AF',  'Air France',                 'COMPAGNIE', NULL,             'escale.tunis@airfrance.example', '+216 70 100 300', 'Aéroport Tunis-Carthage',     'AF'),
    ('CLI-DF',  'Tunisie Duty Free',          'LOCATAIRE', '0000010D/A/000', 'finance@dutyfree.example',     '+216 70 200 100', 'Aéroport Tunis-Carthage',       NULL),
    ('CLI-CAF', 'Café des Voyageurs',         'LOCATAIRE', '0000011E/A/000', 'gerance@cafe.example',         '+216 70 200 200', 'Aéroport Tunis-Carthage',       NULL),
    ('CLI-RAC', 'Rent a Car Carthage',        'LOCATAIRE', '0000012F/A/000', 'contact@rentacar.example',     '+216 70 200 300', 'Aéroport Tunis-Carthage',       NULL)
) AS x(code, nom, type_client, mf, email, tel, adresse, compagnie)
LEFT JOIN compagnie_aerienne c ON c.code_iata = x.compagnie;

INSERT INTO bareme_tarifaire (code, libelle, categorie, unite, prix_unitaire, taux_tva) VALUES
    ('ATT-TONNE', 'Redevance d''atterrissage (par tonne)',       'REDEVANCE_ATTERRISSAGE',  'TONNE',    4.500, 19),
    ('STA-HEURE', 'Stationnement avion (par heure)',              'REDEVANCE_STATIONNEMENT', 'HEURE',   25.000, 19),
    ('PAX-DEP',   'Redevance passager au départ',                 'REDEVANCE_PASSAGER',      'PASSAGER', 9.000,  0),
    ('LOY-M2',    'Loyer de surface commerciale (m² / mois)',     'LOYER',                   'M2_MOIS', 35.000, 19),
    ('PASSERELLE','Mise à disposition d''une passerelle',         'SERVICE',                 'FORFAIT',120.000, 19);

-- ---------- contracts and leases ----------
INSERT INTO contrat_commercial (reference, client_id, objet, date_debut, date_fin, montant_mensuel, statut)
SELECT x.reference, c.id, x.objet, x.debut, x.fin, x.mensuel, 'ACTIF'
FROM (VALUES
    ('CT-2026-001', 'CLI-DF',  'Concession boutique hors taxes T1',       DATE '2026-01-01', DATE '2030-12-31', 9250.000),
    ('CT-2026-002', 'CLI-CAF', 'Concession restauration T1',              DATE '2026-01-01', DATE '2028-12-31', 6600.000),
    ('CT-2026-003', 'CLI-RAC', 'Comptoir de location de voitures',        DATE '2026-03-01', DATE '2027-02-28',  420.000),
    ('CT-2026-004', 'CLI-TU',  'Accord de redevances aéroportuaires',     DATE '2026-01-01', NULL,              NULL)
) AS x(reference, client, objet, debut, fin, mensuel)
JOIN client_facturation c ON c.code = x.client;

INSERT INTO bail_commercial (contrat_id, local_id, date_debut, date_fin, loyer_mensuel, charges_mensuelles, pourcentage_ca, depot_garantie)
SELECT ct.id, l.id, ct.date_debut, ct.date_fin, x.loyer, x.charges, x.pct, x.depot
FROM (VALUES
    ('CT-2026-001', 'B-T1-01', 8750.000, 500.000, 8.00, 27750.000),
    ('CT-2026-002', 'R-T1-02', 6300.000, 300.000, 6.00, 19800.000),
    ('CT-2026-003', 'C-T1-05',  420.000,   0.000, 0.00,  1260.000)
) AS x(contrat, local_code, loyer, charges, pct, depot)
JOIN contrat_commercial ct ON ct.reference = x.contrat
JOIN local_commercial l    ON l.code = x.local_code;

-- ---------- services waiting to be invoiced ----------
INSERT INTO prestation_facturable (client_id, bareme_id, vol_id, date_prestation, quantite, description)
SELECT c.id, b.id, v.id, CURRENT_DATE - x.jours, x.quantite, x.description
FROM (VALUES
    ('CLI-TU', 'ATT-TONNE',  'TU202',  0, 79.000, 'Atterrissage B737-800'),
    ('CLI-TU', 'PASSERELLE', 'TU202',  0,  1.000, NULL),
    ('CLI-BJ', 'ATT-TONNE',  'BJ110',  0, 77.000, 'Atterrissage A320neo'),
    ('CLI-AF', 'STA-HEURE',  'AF2185', 0,  2.000, 'Stationnement poste P02')
) AS x(client, bareme, vol, jours, quantite, description)
JOIN client_facturation c ON c.code = x.client
JOIN bareme_tarifaire b   ON b.code = x.bareme
LEFT JOIN vol v           ON v.numero_vol = x.vol AND v.date_heure_depart::date = CURRENT_DATE;

-- ---------- invoices (the comment is used below to attach the lines) ----------
INSERT INTO facture (numero, client_id, contrat_id, date_emission, date_echeance, statut, commentaire, date_validation)
SELECT CASE WHEN x.statut = 'BROUILLON' THEN NULL
            ELSE 'FA-' || to_char(CURRENT_DATE - x.emis, 'YYYY') || '-' || lpad(x.n::text, 5, '0') END,
       c.id, ct.id, CURRENT_DATE - x.emis, CURRENT_DATE - x.emis + x.delai, x.statut, x.commentaire,
       CASE WHEN x.statut = 'BROUILLON' THEN NULL ELSE (CURRENT_DATE - x.emis)::timestamp + TIME '10:00' END
FROM (VALUES
    (1, 'CLI-TU',  'CT-2026-004', 40, 30, 'VALIDEE',   'DEMO-1 Redevances d''atterrissage du mois précédent'),
    (2, 'CLI-DF',  'CT-2026-001', 10, 30, 'VALIDEE',   'DEMO-2 Loyer et charges du mois'),
    (3, 'CLI-CAF', 'CT-2026-002', 45, 15, 'VALIDEE',   'DEMO-3 Loyer et charges du mois précédent'),
    (4, 'CLI-AF',  NULL,           5, 30, 'VALIDEE',   'DEMO-4 Stationnement avion'),
    (5, 'CLI-BJ',  NULL,           1, 30, 'BROUILLON', 'DEMO-5 Passerelles')
) AS x(n, client, contrat, emis, delai, statut, commentaire)
JOIN client_facturation c       ON c.code = x.client
LEFT JOIN contrat_commercial ct ON ct.reference = x.contrat;

INSERT INTO ligne_facture (facture_id, designation, quantite, prix_unitaire, taux_tva, montant_ht, montant_tva, montant_ttc, bareme_id)
SELECT f.id, x.designation, x.quantite, x.prix, x.tva,
       round(x.quantite * x.prix, 3),
       round(round(x.quantite * x.prix, 3) * x.tva / 100, 3),
       round(x.quantite * x.prix, 3) + round(round(x.quantite * x.prix, 3) * x.tva / 100, 3),
       b.id
FROM (VALUES
    ('DEMO-1', 'Redevance d''atterrissage - 3 vols (220 t)', 220.000,    4.500, 19, 'ATT-TONNE'),
    ('DEMO-2', 'Loyer boutique B-T1-01',                       1.000, 8750.000, 19, NULL),
    ('DEMO-2', 'Charges communes',                             1.000,  500.000, 19, NULL),
    ('DEMO-3', 'Loyer restaurant R-T1-02',                     1.000, 6300.000, 19, NULL),
    ('DEMO-3', 'Charges communes',                             1.000,  300.000, 19, NULL),
    ('DEMO-4', 'Stationnement avion F-HPNB (10 h)',           10.000,   25.000, 19, 'STA-HEURE'),
    ('DEMO-5', 'Mise à disposition d''une passerelle',          2.000,  120.000, 19, 'PASSERELLE')
) AS x(marqueur, designation, quantite, prix, tva, bareme)
JOIN facture f ON f.commentaire LIKE x.marqueur || ' %'
LEFT JOIN bareme_tarifaire b ON b.code = x.bareme;

-- Payments (unique references) and a credit note on the Air France invoice.
INSERT INTO reglement_facture (facture_id, reference, date_reglement, montant, mode_reglement)
SELECT f.id, x.reference, CURRENT_DATE - x.jours, x.montant, x.mode
FROM (VALUES
    ('DEMO-1', 'VIR-TU-2026-1001', 20, 1178.100, 'VIREMENT'),
    ('DEMO-2', 'VIR-DF-2026-0042',  2, 5000.000, 'VIREMENT')
) AS x(marqueur, reference, jours, montant, mode)
JOIN facture f ON f.commentaire LIKE x.marqueur || ' %';

INSERT INTO avoir_facture (numero, facture_id, date_avoir, motif, montant_ht, taux_tva, montant_tva, montant_ttc)
SELECT 'AV-' || to_char(CURRENT_DATE, 'YYYY') || '-00001', f.id, CURRENT_DATE - 1,
       'Durée de stationnement surévaluée (8 h au lieu de 10 h)', 50.000, 19, 9.500, 59.500
FROM facture f WHERE f.commentaire LIKE 'DEMO-4 %';

-- Totals computed from the lines, payments and credit notes (same rule as the service).
UPDATE facture f SET
    total_ht      = COALESCE((SELECT sum(montant_ht)  FROM ligne_facture l WHERE l.facture_id = f.id), 0),
    total_tva     = COALESCE((SELECT sum(montant_tva) FROM ligne_facture l WHERE l.facture_id = f.id), 0),
    total_ttc     = COALESCE((SELECT sum(montant_ttc) FROM ligne_facture l WHERE l.facture_id = f.id), 0),
    montant_regle = COALESCE((SELECT sum(montant) FROM reglement_facture r WHERE r.facture_id = f.id), 0),
    total_avoirs  = COALESCE((SELECT sum(montant_ttc) FROM avoir_facture a WHERE a.facture_id = f.id), 0);

UPDATE facture SET statut = CASE
        WHEN total_ttc - total_avoirs - montant_regle <= 0 THEN 'PAYEE'
        WHEN montant_regle > 0 THEN 'PAYEE_PARTIELLEMENT'
        ELSE 'VALIDEE' END
WHERE statut <> 'BROUILLON';

-- Remove the technical markers from the comments.
UPDATE facture SET commentaire = substring(commentaire FROM 8) WHERE commentaire LIKE 'DEMO-_ %';

-- ---------- tenant sales of last month ----------
INSERT INTO rapport_ventes_locataire (bail_id, periode, chiffre_affaires, redevance_calculee, date_declaration)
SELECT b.id, date_trunc('month', CURRENT_DATE - INTERVAL '1 month')::date, x.ca,
       round(x.ca * b.pourcentage_ca / 100, 3), CURRENT_DATE - 3
FROM (VALUES ('B-T1-01', 125000.000), ('R-T1-02', 48000.000)) AS x(local_code, ca)
JOIN local_commercial l ON l.code = x.local_code
JOIN bail_commercial b  ON b.local_id = l.id;

-- ---------- budgets of the current year ----------
INSERT INTO budget_departement (departement_id, annee, montant_alloue, statut)
SELECT d.id, EXTRACT(YEAR FROM CURRENT_DATE)::int, x.montant, 'VALIDE'
FROM (VALUES ('OPS', 2500000.000), ('MAINT', 1200000.000), ('FIN', 400000.000), ('COM', 300000.000)) AS x(code, montant)
JOIN departement d ON d.code = x.code;

INSERT INTO ligne_budget (budget_id, categorie, libelle, montant_prevu)
SELECT b.id, x.categorie, x.libelle, x.montant
FROM (VALUES
    ('OPS',   'FONCTIONNEMENT', 'Carburant des engins de piste',     420000.000),
    ('OPS',   'INVESTISSEMENT', 'Remplacement des passerelles',      900000.000),
    ('OPS',   'PERSONNEL',      'Heures supplémentaires saison',     350000.000),
    ('MAINT', 'MAINTENANCE',    'Contrats de maintenance balisage',  380000.000),
    ('MAINT', 'FONCTIONNEMENT', 'Pièces détachées',                  260000.000),
    ('FIN',   'FONCTIONNEMENT', 'Audit et commissariat aux comptes',  85000.000),
    ('COM',   'AUTRE',          'Campagne de promotion des lignes',  120000.000)
) AS x(code, categorie, libelle, montant)
JOIN departement d        ON d.code = x.code
JOIN budget_departement b ON b.departement_id = d.id AND b.annee = EXTRACT(YEAR FROM CURRENT_DATE)::int;

INSERT INTO depense_operationnelle (ligne_budget_id, date_depense, libelle, montant, fournisseur, reference_piece, statut)
SELECT l.id, date_trunc('year', CURRENT_DATE)::date + x.jour, x.libelle, x.montant, x.fournisseur, x.piece, x.statut
FROM (VALUES
    ('Carburant des engins de piste',    10, 'Gasoil - janvier',               31500.000, 'Société Nationale de Distribution', 'BL-0112', 'PAYEE'),
    ('Carburant des engins de piste',    40, 'Gasoil - février',               29800.000, 'Société Nationale de Distribution', 'BL-0245', 'PAYEE'),
    ('Contrats de maintenance balisage', 15, 'Maintenance balisage piste 01/19', 95000.000, 'Balisage Services',              'FA-7781',  'PAYEE'),
    ('Pièces détachées',                 60, 'Lampes de balisage',              18400.000, 'Électro Aéro',                   'FA-1209',  'ENGAGEE'),
    ('Audit et commissariat aux comptes', 90, 'Audit intermédiaire',            25000.000, 'Cabinet Audit Conseil',          'FA-0304',  'ENGAGEE')
) AS x(ligne, jour, libelle, montant, fournisseur, piece, statut)
JOIN ligne_budget l ON l.libelle = x.ligne;
