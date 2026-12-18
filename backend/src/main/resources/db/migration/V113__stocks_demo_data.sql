-- =====================================================================
-- V113 - Module B4 "Achats et stocks": demo data
-- =====================================================================
-- Like in the application, the stock is NOT typed: it is the sum of the
-- recorded movements (receptions of purchase orders, exits), computed at the end.
-- =====================================================================

INSERT INTO entrepot (code, nom, terminal_id, adresse)
SELECT x.code, x.nom, t.id, x.adresse
FROM (VALUES
    ('MAG-C', 'Magasin central',          'T2', 'Zone logistique, bâtiment L1'),
    ('ATL',   'Magasin de l''atelier',     NULL, 'Hangar H1'),
    ('CARB',  'Dépôt de carburant engins', NULL, 'Zone avitaillement')
) AS x(code, nom, terminal, adresse)
LEFT JOIN terminal t ON t.code = x.terminal;

INSERT INTO fournisseur (code, raison_sociale, email, telephone, adresse, delai_livraison_jours) VALUES
    ('F-ELEC', 'Électro Aéro',            'commandes@electroaero.example', '+216 71 300 100', 'Zone industrielle Charguia', 10),
    ('F-SNDP', 'Société Nationale de Distribution', 'pro@sndp.example',    '+216 71 300 200', 'Radès',                       2),
    ('F-BUR',  'Bureautique Plus',        'ventes@bureautique.example',    '+216 71 300 300', 'Tunis',                       5),
    ('F-SECU', 'Sécurité Industrielle TN','contact@secu-tn.example',       '+216 71 300 400', 'Ben Arous',                   14);

INSERT INTO article_stock (reference, designation, categorie, unite, seuil_alerte) VALUES
    ('LAMP-BAL-01', 'Lampe de balisage LED piste',       'PIECE_DETACHEE',      'UNITE',  40),
    ('FILT-HYD-02', 'Filtre hydraulique tracteur',       'PIECE_DETACHEE',      'UNITE',  10),
    ('GASOIL',      'Gasoil engins de piste',            'CARBURANT',           'LITRE', 5000),
    ('GILET-HV',    'Gilet haute visibilité',            'EQUIPEMENT_SECURITE', 'UNITE',  50),
    ('CASQ-ANTI',   'Casque antibruit',                  'EQUIPEMENT_SECURITE', 'UNITE',  20),
    ('PAPIER-A4',   'Papier A4 (carton de 5 ramettes)',  'FOURNITURE',          'CARTON', 15),
    ('ABS-SPILL',   'Absorbant pour hydrocarbures',      'CONSOMMABLE',         'KG',     100),
    ('CABLE-ELEC',  'Câble électrique 3G2,5',            'CONSOMMABLE',         'METRE',  200);

-- ---------- purchase orders ----------
INSERT INTO commande_achat (numero, fournisseur_id, entrepot_id, date_commande, date_livraison_prevue, statut, commentaire)
SELECT 'CA-' || to_char(CURRENT_DATE, 'YYYY') || '-' || lpad(x.n::text, 5, '0'), f.id, e.id,
       CURRENT_DATE - x.jours, CURRENT_DATE - x.jours + f.delai_livraison_jours, x.statut, x.commentaire
FROM (VALUES
    (1, 'F-ELEC', 'ATL',   30, 'RECUE',               'Réassort balisage et filtres'),
    (2, 'F-SECU', 'MAG-C', 12, 'PARTIELLEMENT_RECUE', 'Équipements de sécurité saison'),
    (3, 'F-SNDP', 'CARB',   2, 'ENVOYEE',             'Gasoil engins'),
    (4, 'F-BUR',  'MAG-C',  0, 'BROUILLON',           'Fournitures de bureau')
) AS x(n, fournisseur, entrepot, jours, statut, commentaire)
JOIN fournisseur f ON f.code = x.fournisseur
JOIN entrepot e    ON e.code = x.entrepot;

-- quantite_recue is set below from the reception lines (never typed).
INSERT INTO ligne_commande_achat (commande_id, article_id, quantite_commandee, prix_unitaire)
SELECT c.id, a.id, x.quantite, x.prix
FROM (VALUES
    (1, 'LAMP-BAL-01',  60,   38.500),
    (1, 'FILT-HYD-02',  12,   95.000),
    (2, 'GILET-HV',    100,   12.800),
    (2, 'CASQ-ANTI',    40,   45.000),
    (3, 'GASOIL',     8000,    2.050),
    (4, 'PAPIER-A4',    30,   42.000)
) AS x(n, reference, quantite, prix)
JOIN commande_achat c ON c.numero = 'CA-' || to_char(CURRENT_DATE, 'YYYY') || '-' || lpad(x.n::text, 5, '0')
JOIN article_stock a  ON a.reference = x.reference;

-- ---------- receptions (order 1 complete, order 2 partial) ----------
INSERT INTO reception_achat (numero, commande_id, date_reception, bon_livraison, recu_par)
SELECT 'RC-' || to_char(CURRENT_DATE, 'YYYY') || '-' || lpad(x.n::text, 5, '0'), c.id,
       (CURRENT_DATE - x.jours)::timestamp + TIME '10:30', x.bl, 'technicien@airport.tn'
FROM (VALUES (1, 1, 20, 'BL-EA-5521'), (2, 2, 3, 'BL-ST-0098')) AS x(n, commande, jours, bl)
JOIN commande_achat c ON c.numero = 'CA-' || to_char(CURRENT_DATE, 'YYYY') || '-' || lpad(x.commande::text, 5, '0');

INSERT INTO ligne_reception_achat (reception_id, ligne_commande_id, quantite_recue)
SELECT r.id, l.id, x.quantite
FROM (VALUES (1, 'LAMP-BAL-01', 60), (1, 'FILT-HYD-02', 12), (2, 'GILET-HV', 100), (2, 'CASQ-ANTI', 15))
     AS x(reception, reference, quantite)
JOIN reception_achat r      ON r.numero = 'RC-' || to_char(CURRENT_DATE, 'YYYY') || '-' || lpad(x.reception::text, 5, '0')
JOIN article_stock a        ON a.reference = x.reference
JOIN ligne_commande_achat l ON l.commande_id = r.commande_id AND l.article_id = a.id;

UPDATE ligne_commande_achat l
SET quantite_recue = COALESCE((SELECT sum(lr.quantite_recue) FROM ligne_reception_achat lr
                               WHERE lr.ligne_commande_id = l.id), 0);

UPDATE commande_achat c
SET total_ht = (SELECT COALESCE(sum(round(l.quantite_commandee * l.prix_unitaire, 3)), 0)
                FROM ligne_commande_achat l WHERE l.commande_id = c.id);

-- ---------- movements: receptions, initial counts, exits ----------
INSERT INTO mouvement_stock (article_id, entrepot_id, type_mouvement, quantite, date_mouvement, reference, motif, auteur)
SELECT l.article_id, c.entrepot_id, 'RECEPTION', lr.quantite_recue, r.date_reception, r.numero,
       'Commande ' || c.numero, r.recu_par
FROM ligne_reception_achat lr
JOIN reception_achat r      ON r.id = lr.reception_id
JOIN ligne_commande_achat l ON l.id = lr.ligne_commande_id
JOIN commande_achat c       ON c.id = r.commande_id;

INSERT INTO mouvement_stock (article_id, entrepot_id, type_mouvement, quantite, date_mouvement, reference, motif, auteur)
SELECT a.id, e.id, x.type_mouvement, x.quantite, CURRENT_TIMESTAMP - x.depuis, NULL, x.motif, 'technicien@airport.tn'
FROM (VALUES
    ('GASOIL',      'CARB',  'INVENTAIRE', 6200, INTERVAL '25 days', 'Inventaire d''ouverture'),
    ('PAPIER-A4',   'MAG-C', 'INVENTAIRE',   12, INTERVAL '25 days', 'Inventaire d''ouverture'),
    ('ABS-SPILL',   'MAG-C', 'INVENTAIRE',  250, INTERVAL '25 days', 'Inventaire d''ouverture'),
    ('CABLE-ELEC',  'ATL',   'INVENTAIRE',  150, INTERVAL '25 days', 'Inventaire d''ouverture'),
    ('LAMP-BAL-01', 'ATL',   'SORTIE',      -28, INTERVAL '10 days', 'Remplacement balisage piste 01/19'),
    ('FILT-HYD-02', 'ATL',   'SORTIE',       -4, INTERVAL '6 days',  'Entretien tracteurs TR-01 et TR-02'),
    ('GASOIL',      'CARB',  'SORTIE',    -2900, INTERVAL '4 days',  'Plein des engins de piste'),
    ('GILET-HV',    'MAG-C', 'SORTIE',      -35, INTERVAL '2 days',  'Dotation équipe de piste')
) AS x(reference, entrepot, type_mouvement, quantite, depuis, motif)
JOIN article_stock a ON a.reference = x.reference
JOIN entrepot e      ON e.code = x.entrepot;

-- The stock = sum of the movements (same rule as MouvementStockService).
INSERT INTO stock_entrepot (article_id, entrepot_id, quantite)
SELECT article_id, entrepot_id, sum(quantite) FROM mouvement_stock GROUP BY article_id, entrepot_id;

-- Average price: price of the received lines (one reception per item in this demo).
UPDATE article_stock a
SET prix_unitaire_moyen = COALESCE((SELECT max(l.prix_unitaire) FROM ligne_commande_achat l
                                    WHERE l.article_id = a.id AND l.quantite_recue > 0), 0);
UPDATE article_stock SET prix_unitaire_moyen = 2.050 WHERE reference = 'GASOIL';
UPDATE article_stock SET prix_unitaire_moyen = 41.500 WHERE reference = 'PAPIER-A4';
UPDATE article_stock SET prix_unitaire_moyen = 6.200 WHERE reference = 'ABS-SPILL';
UPDATE article_stock SET prix_unitaire_moyen = 3.400 WHERE reference = 'CABLE-ELEC';
