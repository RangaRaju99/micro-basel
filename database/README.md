# BaselTrack database

One PostgreSQL database is used with seven service-owned schemas. No database-changing command is
executed by this repository or by the application startup; administrators must review and run scripts.

## Execution order

1. `01-create-schemas.sql`
2. `02-create-database-roles.sql` (administrator only)
3. `03-grant-schema-permissions.sql` (administrator only)
4. Each service's `01-create-tables.sql`
5. Each service's `02-create-indexes.sql`
6. Optional `03-initial-data.sql` scripts
7. Read-only scripts in `verification/`

## Schema ownership

| Service | Schema |
|---|---|
| identity-service | identity_schema |
| configuration-service | configuration_schema |
| ingestion-service | ingestion_schema |
| calculation-service | calculation_schema |
| reconciliation-service | reconciliation_schema |
| reporting-service | reporting_schema |
| notification-service | notification_schema |

Application users are intentionally separated. If a shared account is used, database-enforced
isolation cannot be guaranteed. Application properties use `validate`, never create or update.

## Environment

Set `DB_HOST`, `DB_PORT`, `DB_NAME`, the shared fallback credentials if used, and each
`<SERVICE>_DB_USERNAME` / `<SERVICE>_DB_PASSWORD`. Pool values may use `DB_POOL_MAX_SIZE`,
`DB_POOL_MIN_IDLE`, and `DB_CONNECTION_TIMEOUT`.

## Verification

Run the scripts in `verification/` with an approved PostgreSQL client. They are read-only and do not
modify schemas, tables, constraints, indexes, or grants.
