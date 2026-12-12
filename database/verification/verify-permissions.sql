SELECT grantee, table_schema, privilege_type
FROM information_schema.role_table_grants
WHERE table_schema IN ('identity_schema','configuration_schema','ingestion_schema','calculation_schema',
'reconciliation_schema','reporting_schema','notification_schema')
ORDER BY table_schema, grantee, privilege_type;
