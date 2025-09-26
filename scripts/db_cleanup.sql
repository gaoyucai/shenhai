-- Danger: permanently drops unused tables. Backup before running.
-- Target DB: halltech (see application-mysql.yml)

DROP TABLE IF EXISTS admin_audit_logs;
DROP TABLE IF EXISTS system_settings;
DROP TABLE IF EXISTS translations;
DROP TABLE IF EXISTS preview_drafts;
DROP TABLE IF EXISTS homepage_config;


