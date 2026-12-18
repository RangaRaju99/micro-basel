# PostgreSQL schema management

BaselTrack uses one PostgreSQL database with seven service schemas:
`identity_schema`, `configuration_schema`, `ingestion_schema`,
`calculation_schema`, `reconciliation_schema`, `reporting_schema`, and
`notification_schema`.

Each persistence service owns its Flyway migration history and ships its
numbered SQL migrations in
`<service>/src/main/resources/db/migration`. Flyway creates the service schema
and applies only migrations missing from `flyway_schema_history`. Hibernate
uses `JPA_DDL_AUTO=update` for local development and `validate` in Stage; it
never uses `create`, `create-drop`, or `drop`.

## Database files

- `database/01-create-schemas.sql` and
  `database/02-grant-service-access.sql` are optional, one-time DBA
  provisioning scripts for separate migration/runtime roles. They are not
  executed during normal startup.
- `database/verify-database.sql` contains optional read-only catalog checks;
  run it only when you want to inspect schemas, tables, indexes, constraints,
  or grants.
- Reporting workflow schema updates are versioned with the service under
  `reporting-service/src/main/resources/db/migration`. Flyway applies them at
  startup; review the migration and its duplicate-record checks before
  deploying it to an existing database. Report-stage permissions are managed
  by Identity Service migrations.
- Old aggregate `apply-migrations.sql`, `apply-indexes.sql`, and reference
  data entrypoints have been replaced by the service-local Flyway migrations.
  Do not execute legacy SQL copies or edit an applied migration.

Existing databases created before Flyway have no history table. Baseline
adoption is opt-in and fail-closed by default. Back up and review the target,
then temporarily set `FLYWAY_BASELINE_ON_MIGRATE=true` and
`FLYWAY_BASELINE_VERSION=0` for one deployment. This records the baseline and
replays the idempotent legacy baseline/index/reference migrations; then set
the flag back to `false`. Review the reconciliation uniqueness migration and
the explicit permission retirement migration first. Existing Flyway databases
must keep baseline mode off.

For exact first/subsequent local and remote steps, existing-database adoption,
schema evolution examples, permissions, service controls, and Jenkins usage,
see the [database and startup runbook](../runbooks/DEVELOPMENT_DATABASE_AND_STARTUP.md).
For service schema owners and migration versions, see the
[database migration catalog](MIGRATION_CATALOG.md).
The one checked-in environment template is [`.env.example`](../../.env.example);
keep actual local and Jenkins secret files outside Git.
