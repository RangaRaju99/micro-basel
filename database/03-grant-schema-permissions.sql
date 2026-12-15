GRANT CONNECT ON DATABASE baseltrack TO identity_app, configuration_app, ingestion_app,
    calculation_app, reconciliation_app, reporting_app, notification_app;

GRANT USAGE ON SCHEMA identity_schema TO identity_app;
GRANT USAGE ON SCHEMA configuration_schema TO configuration_app;
GRANT USAGE ON SCHEMA ingestion_schema TO ingestion_app;
GRANT USAGE ON SCHEMA calculation_schema TO calculation_app;
GRANT USAGE ON SCHEMA reconciliation_schema TO reconciliation_app;
GRANT USAGE ON SCHEMA reporting_schema TO reporting_app;
GRANT USAGE ON SCHEMA notification_schema TO notification_app;

GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA identity_schema TO identity_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON identity_schema.user_access_codes TO identity_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA configuration_schema TO configuration_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA ingestion_schema TO ingestion_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA calculation_schema TO calculation_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA reconciliation_schema TO reconciliation_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA reporting_schema TO reporting_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA notification_schema TO notification_app;

GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA identity_schema TO identity_app;
GRANT USAGE, SELECT ON SEQUENCE identity_schema.user_access_codes_id_seq TO identity_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA configuration_schema TO configuration_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA ingestion_schema TO ingestion_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA calculation_schema TO calculation_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA reconciliation_schema TO reconciliation_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA reporting_schema TO reporting_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA notification_schema TO notification_app;
