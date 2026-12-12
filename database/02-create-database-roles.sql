-- Run by a database administrator. Replace placeholders in a secured deployment process.
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'identity_app') THEN
        CREATE ROLE identity_app LOGIN PASSWORD 'replace-in-secret-store';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'configuration_app') THEN
        CREATE ROLE configuration_app LOGIN PASSWORD 'replace-in-secret-store';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'ingestion_app') THEN
        CREATE ROLE ingestion_app LOGIN PASSWORD 'replace-in-secret-store';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'calculation_app') THEN
        CREATE ROLE calculation_app LOGIN PASSWORD 'replace-in-secret-store';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'reconciliation_app') THEN
        CREATE ROLE reconciliation_app LOGIN PASSWORD 'replace-in-secret-store';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'reporting_app') THEN
        CREATE ROLE reporting_app LOGIN PASSWORD 'replace-in-secret-store';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'notification_app') THEN
        CREATE ROLE notification_app LOGIN PASSWORD 'replace-in-secret-store';
    END IF;
END $$;
