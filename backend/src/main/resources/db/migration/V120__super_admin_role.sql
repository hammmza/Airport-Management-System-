-- =====================================================================
-- V120 - Super administrator (SUPER_ADMIN)
-- =====================================================================
-- One account only holds this role: it is created or updated at startup by
-- SuperAdminInitializer from the environment variables SUPERADMIN_EMAIL and
-- SUPERADMIN_PASSWORD (no email and no password are written here).
--
-- The role receives every permission. SuperAdminInitializer adds again, at
-- each startup, the permissions created by later migrations.
-- The backend refuses to give this role to another account, to remove it,
-- and to delete or deactivate its account (see UtilisateurAdminService).
-- =====================================================================

INSERT INTO role (code, libelle)
VALUES ('SUPER_ADMIN', 'Super administrateur')
ON CONFLICT (code) DO NOTHING;

INSERT INTO role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM role r CROSS JOIN permission_app p
WHERE r.code = 'SUPER_ADMIN'
ON CONFLICT DO NOTHING;
