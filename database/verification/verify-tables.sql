SELECT table_schema, table_name FROM information_schema.tables
WHERE table_schema IN ('identity_schema','configuration_schema','ingestion_schema','calculation_schema',
'reconciliation_schema','reporting_schema','notification_schema')
ORDER BY table_schema, table_name;
