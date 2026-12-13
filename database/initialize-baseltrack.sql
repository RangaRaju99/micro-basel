\set ON_ERROR_STOP on
\echo 'Initializing BaselTrack schemas, tables, indexes, migrations, and reference data.'
\echo 'Run as an approved database owner against the intended baseltrack database.'
\echo 'This script does not create database roles or grant application privileges.'

BEGIN;

\ir 01-create-schemas.sql

\ir identity/01-create-tables.sql
\ir configuration/01-create-tables.sql
\ir ingestion/01-create-tables.sql
\ir reconciliation/01-create-tables.sql
\ir calculation/01-create-tables.sql
\ir reporting/01-create-tables.sql
\ir notification/01-create-tables.sql

\ir identity/04-authentication-migration.sql
\ir identity/04-audit-outbox-delivery.sql
\ir calculation/03-calculation-batches.sql
\ir calculation/04-calculation-history-audit-columns.sql
\ir reconciliation/03-approval-case-uniqueness.sql
\ir reconciliation/04-investigation-optimistic-locking.sql

\ir identity/02-create-indexes.sql
\ir configuration/02-create-indexes.sql
\ir ingestion/02-create-indexes.sql
\ir reconciliation/02-create-indexes.sql
\ir calculation/02-create-indexes.sql
\ir reporting/02-create-indexes.sql
\ir notification/02-create-indexes.sql

\ir identity/03-initial-data.sql
\ir configuration/03-initial-data.sql
\ir identity/05-narrow-rbac-permissions.sql
\ir identity/06-report-stage-permissions.sql

COMMIT;
\echo 'BaselTrack schema initialization committed successfully.'
