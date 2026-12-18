-- Read-only checks for provisioned BaselTrack schemas and objects.
-- Run on demand; application startup does not require this file.

-- Schemas
SELECT schema_name
FROM information_schema.schemata
WHERE schema_name IN (
    'identity_schema', 'configuration_schema', 'ingestion_schema',
    'calculation_schema', 'reconciliation_schema', 'reporting_schema',
    'notification_schema'
)
ORDER BY schema_name;

-- Tables
SELECT table_schema, table_name
FROM information_schema.tables
WHERE table_schema IN (
    'identity_schema', 'configuration_schema', 'ingestion_schema',
    'calculation_schema', 'reconciliation_schema', 'reporting_schema',
    'notification_schema'
)
ORDER BY table_schema, table_name;

-- Indexes
SELECT schemaname, tablename, indexname, indexdef
FROM pg_indexes
WHERE schemaname IN (
    'identity_schema', 'configuration_schema', 'ingestion_schema',
    'calculation_schema', 'reconciliation_schema', 'reporting_schema',
    'notification_schema'
)
ORDER BY schemaname, tablename, indexname;

-- Constraints
SELECT table_schema, table_name, constraint_name, constraint_type
FROM information_schema.table_constraints
WHERE table_schema IN (
    'identity_schema', 'configuration_schema', 'ingestion_schema',
    'calculation_schema', 'reconciliation_schema', 'reporting_schema',
    'notification_schema'
)
ORDER BY table_schema, table_name, constraint_type, constraint_name;

-- Table grants
SELECT grantee, table_schema, privilege_type
FROM information_schema.role_table_grants
WHERE table_schema IN (
    'identity_schema', 'configuration_schema', 'ingestion_schema',
    'calculation_schema', 'reconciliation_schema', 'reporting_schema',
    'notification_schema'
)
ORDER BY table_schema, grantee, privilege_type;
