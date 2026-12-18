-- =====================================================================
-- V105 - Permissions of every module (step 1b of the login)
-- =====================================================================
-- Each module has a "read" permission (GET) and a "manage" permission
-- (POST, PUT, DELETE). SecurityConfig maps URL prefixes to these codes.
-- =====================================================================

INSERT INTO permission_app (code, libelle, module) VALUES
    ('PARKING_LIRE',        'Consulter parkings, transports et locations',       'PARKING'),
    ('PARKING_GERER',       'Gérer parkings, transports et locations',           'PARKING'),
    ('FACTURATION_LIRE',    'Consulter factures, contrats et budgets',           'FACTURATION'),
    ('FACTURATION_GERER',   'Gérer factures, contrats et budgets',               'FACTURATION'),
    ('STOCKS_LIRE',         'Consulter stocks, commandes et fournisseurs',       'STOCKS'),
    ('STOCKS_GERER',        'Gérer stocks, commandes et réceptions',             'STOCKS'),
    ('FRET_LIRE',           'Consulter les expéditions de fret',                 'FRET'),
    ('FRET_GERER',          'Gérer les expéditions de fret',                     'FRET'),
    ('COMMUNICATION_GERER', 'Publier des annonces et envoyer des notifications', 'COMMUNICATION'),
    ('MAINTENANCE_LIRE',    'Consulter équipements, inspections et maintenance', 'MAINTENANCE'),
    ('MAINTENANCE_GERER',   'Gérer équipements, inspections et maintenance',     'MAINTENANCE'),
    ('JOURNAL_LIRE',        'Consulter l''historique des actions et des accès',  'ADMINISTRATION');

-- ADMIN receives every permission it does not have yet (including the new ones).
INSERT INTO role_permission (role_id, permission_id)
SELECT r.id, p.id FROM role r CROSS JOIN permission_app p
WHERE r.code = 'ADMIN'
  AND NOT EXISTS (SELECT 1 FROM role_permission rp WHERE rp.role_id = r.id AND rp.permission_id = p.id);

INSERT INTO role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM (VALUES
    ('AGENT_PARKING',           'PARKING_LIRE'),
    ('AGENT_PARKING',           'PARKING_GERER'),
    ('RESPONSABLE_FACTURATION', 'FACTURATION_LIRE'),
    ('RESPONSABLE_FACTURATION', 'FACTURATION_GERER'),
    ('RESPONSABLE_FACTURATION', 'STOCKS_LIRE'),
    ('RESPONSABLE_FACTURATION', 'PARKING_LIRE'),
    ('AGENT_STOCK',             'STOCKS_LIRE'),
    ('AGENT_STOCK',             'STOCKS_GERER'),
    ('AGENT_FRET',              'FRET_LIRE'),
    ('AGENT_FRET',              'FRET_GERER'),
    ('AGENT_OPERATIONS',        'FRET_LIRE'),
    ('AGENT_OPERATIONS',        'PARKING_LIRE'),
    ('AGENT_OPERATIONS',        'COMMUNICATION_GERER'),
    ('AGENT_OPERATIONS',        'MAINTENANCE_LIRE'),
    ('TECHNICIEN',              'MAINTENANCE_LIRE'),
    ('TECHNICIEN',              'MAINTENANCE_GERER'),
    ('TECHNICIEN',              'STOCKS_LIRE'),
    ('RESPONSABLE_RH',          'JOURNAL_LIRE')
) AS rp(role_code, permission_code)
JOIN role r           ON r.code = rp.role_code
JOIN permission_app p ON p.code = rp.permission_code;
