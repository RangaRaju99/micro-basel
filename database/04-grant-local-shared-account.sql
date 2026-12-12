-- Local-only convenience for the single application database account.
-- Run only after reviewed schema and table migrations have been applied.
GRANT CONNECT ON DATABASE baseltrack TO baseltrack_app;

GRANT USAGE ON SCHEMA identity_schema, configuration_schema, ingestion_schema,
    calculation_schema, reconciliation_schema, reporting_schema, notification_schema
    TO baseltrack_app;

GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA identity_schema,
    configuration_schema, ingestion_schema, calculation_schema, reconciliation_schema,
    reporting_schema, notification_schema TO baseltrack_app;

GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA identity_schema, configuration_schema,
    ingestion_schema, calculation_schema, reconciliation_schema, reporting_schema,
    notification_schema TO baseltrack_app;

ALTER DEFAULT PRIVILEGES IN SCHEMA identity_schema
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO baseltrack_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA configuration_schema
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO baseltrack_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA ingestion_schema
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO baseltrack_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA calculation_schema
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO baseltrack_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA reconciliation_schema
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO baseltrack_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA reporting_schema
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO baseltrack_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA notification_schema
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO baseltrack_app;

ALTER DEFAULT PRIVILEGES IN SCHEMA identity_schema
    GRANT USAGE, SELECT ON SEQUENCES TO baseltrack_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA configuration_schema
    GRANT USAGE, SELECT ON SEQUENCES TO baseltrack_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA ingestion_schema
    GRANT USAGE, SELECT ON SEQUENCES TO baseltrack_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA calculation_schema
    GRANT USAGE, SELECT ON SEQUENCES TO baseltrack_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA reconciliation_schema
    GRANT USAGE, SELECT ON SEQUENCES TO baseltrack_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA reporting_schema
    GRANT USAGE, SELECT ON SEQUENCES TO baseltrack_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA notification_schema
    GRANT USAGE, SELECT ON SEQUENCES TO baseltrack_app;
