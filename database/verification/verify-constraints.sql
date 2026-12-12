SELECT tc.table_schema, tc.table_name, tc.constraint_name, tc.constraint_type
FROM information_schema.table_constraints tc
WHERE tc.table_schema IN ('identity_schema','configuration_schema','ingestion_schema','calculation_schema',
'reconciliation_schema','reporting_schema','notification_schema')
ORDER BY tc.table_schema, tc.table_name, tc.constraint_type, tc.constraint_name;
