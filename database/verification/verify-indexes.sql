SELECT schemaname, tablename, indexname, indexdef FROM pg_indexes
WHERE schemaname IN ('identity_schema','configuration_schema','ingestion_schema','calculation_schema',
'reconciliation_schema','reporting_schema','notification_schema')
ORDER BY schemaname, tablename, indexname;
