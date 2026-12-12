SELECT schema_name FROM information_schema.schemata
WHERE schema_name IN ('identity_schema','configuration_schema','ingestion_schema','calculation_schema',
'reconciliation_schema','reporting_schema','notification_schema')
ORDER BY schema_name;
