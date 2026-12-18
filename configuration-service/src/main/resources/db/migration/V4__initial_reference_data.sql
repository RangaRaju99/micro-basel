INSERT INTO configuration_schema.module_masters(code, name) VALUES
('IDENTITY','Identity and Access'), ('CONFIGURATION','Configuration'), ('INGESTION','Data Ingestion'),
('RECONCILIATION','Reconciliation'), ('CALCULATION','Calculation'), ('REPORTING','Reporting'),
('NOTIFICATION','Query Management')
ON CONFLICT (code) DO NOTHING;
