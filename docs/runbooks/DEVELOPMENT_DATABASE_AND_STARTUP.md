# BaselTrack database and service runbook

This project uses one environment-variable layout for a local PostgreSQL
server, a remote PostgreSQL server, and the Jenkins Stage Secret File. Change
only the values in the private `.env` (or Stage Secret File); do not create a
second local/remote configuration file.

The seven data services run their own Flyway migrations from
`<service>/src/main/resources/db/migration`. Each schema has an independent
`flyway_schema_history` table. Flyway applies each numbered migration once;
Hibernate `update` is enabled for local development and `validate` is used in
Stage. `clean` is disabled. Neither normal startup nor a migration drops
tables or truncates application data.

## Database permissions and configuration

Copy `.env.example` to `.env` only when `.env` does not already exist. The
actual `.env` is ignored by Git. Jenkins uses the same variable names in the
`baseltrack-stage-env` Secret File; pass that file directly to Podman Compose.

Set `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, and
`DB_SSL_MODE`. Compose derives a schema-specific `DB_URL` for each service.
Local PostgreSQL normally uses `DB_HOST=localhost`.
For a remote database, set `DB_HOST` to its approved private hostname/IP and
select the appropriate TLS mode.

The database itself must already exist. Flyway creates the seven BaselTrack
schemas for a new database when its migration role has permission to create
schemas. The migration role must own the relevant schemas/tables (or be
granted equivalent DDL rights); `USAGE` and `CREATE` alone do not let a role
alter tables owned by someone else. By default Flyway uses `DB_USERNAME` and
`DB_PASSWORD`. For Stage, preferably set the optional
`DB_MIGRATION_USERNAME` and `DB_MIGRATION_PASSWORD` to a restricted migration
role while the application datasource keeps its runtime credentials.

If a DBA must provision schemas or grants, the optional SQL files are only
for that one-time administrative step. They are not application migrations
and are not rerun on normal startup. For separate migration and runtime roles,
have the DBA create the schemas and run the grants from PowerShell:

```powershell
psql -h <DB_HOST> -p <DB_PORT> -U <DBA_ROLE> -d <DB_NAME> -W `
  -f .\database\01-create-schemas.sql
psql -h <DB_HOST> -p <DB_PORT> -U <DBA_ROLE> -d <DB_NAME> -W `
  -v migration_role=baseltrack_migrator -v app_role=baseltrack_app `
  -f .\database\02-grant-service-access.sql
```

Replace role names with the approved roles. Run as a DBA/schema owner. The
migration role needs schema `CREATE` and ownership of existing objects it
alters; the script grants the runtime role current and future DML/sequence
access. It does not transfer existing table ownership.

## First-time setup

### A. First local execution

**Files/settings:** Copy `.env.example` to `.env`; set local `DB_*` values,
`JPA_DDL_AUTO=update`, `SPRING_PROFILES_ACTIVE=local`, and independent signing
keys. Keep `FLYWAY_BASELINE_ON_MIGRATE=false` for an empty schema. No manual
table/index/seed SQL is required.

If the role/database do not yet exist, create them once with PostgreSQL tools
(use your own approved role name):

```powershell
createuser -U postgres --pwprompt baseltrack_app
createdb -U postgres -O baseltrack_app baseltrack
```

Set `DB_USERNAME` to that role and enter the same private password in
`.env`. Build and start the Local containers:

```powershell
mvn -B clean package
.\baseltrack.ps1 -Action Build -Environment Local
.\baseltrack.ps1 -Action Deploy -Environment Local
.\baseltrack.ps1 -Action SmokeTest -Environment Local
```

**Migration/restart/data:** No manual migration command. Flyway creates each
schema and applies its baseline, indexes, and reference data before the
service's Hibernate `update`. Existing rows are not dropped. The first
startup may take longer.

### B. Second and later local executions

**Files/settings:** No changes unless the database target or credentials
changed.

```powershell
.\baseltrack.ps1 -Action Deploy -Environment Local
```

**Migration/restart/data:** No SQL rerun. Flyway checks its history and only
applies migrations not recorded there; existing data is preserved.

### C. First remote PostgreSQL execution

**Files/settings:** Use the same `.env` structure as local; change only the
remote `DB_HOST`, `DB_PORT`, `DB_NAME`, credentials, and TLS mode. Keep
`FLYWAY_BASELINE_ON_MIGRATE=false` if the seven service schemas are empty.
For a database user that cannot create schemas, ask the DBA to create the
database/schemas and make the configured migration role their owner before
starting the services.

Run on the Local Podman host with its private `.env`:

```powershell
.\baseltrack.ps1 -Action Deploy -Environment Local
.\baseltrack.ps1 -Action SmokeTest -Environment Local
```

Startup verifies database connectivity through Flyway, then applies the same
migrations as on local PostgreSQL. It does not create the PostgreSQL database
itself or change the remote database host firewall. Existing data in a
newly-created database is not affected.

### D. Second and later remote executions

**Files/settings:** No changes unless the remote target/credentials changed.

```powershell
.\baseltrack.ps1 -Action Deploy -Environment Local
```

**Migration/restart/data:** No manual SQL. Flyway applies only new versions.
Existing records remain in place.

## Unified application commands

These commands operate on the selected Podman Compose project. They never stop
PostgreSQL or alter database data.

### E. Stop, start, or restart all applications

**Files/settings:** None for a routine restart. No schema migration runs unless
an unapplied Flyway version exists. **Data:** No application rows are changed.

```powershell
.\baseltrack.ps1 -Action Stop
.\baseltrack.ps1 -Action Start
.\baseltrack.ps1 -Action Restart
```

`Restart` restarts only containers in the selected Compose project. `Stop` and
`Cleanup` remove that project's containers and network; neither removes
volumes, images, or PostgreSQL data.

To rebuild changed images, first package the JARs, then build and deploy:

```powershell
mvn -B clean package
.\baseltrack.ps1 -Action Build -Environment Local
.\baseltrack.ps1 -Action Deploy -Environment Local
```

Check container state, logs, and diagnostics with:

```powershell
.\baseltrack.ps1 -Action Status -Environment Local
.\baseltrack.ps1 -Action Logs -Environment Local -Service identity-service
.\baseltrack.ps1 -Action Diagnostics -Environment Local -Service identity-service
```

Logs are read from the selected Compose containers. The scripts redact
recognizable secrets and JWTs. PostgreSQL logs remain with the database
operator.

### F. Restart or rebuild one service

**Files/settings:** Change only the selected service's source/configuration.
Add a migration only when its schema/data needs to change. **Data:** Other
services and database records are unaffected; the selected service does not
recreate its schema.

Restart the current image without rebuilding:

```powershell
.\baseltrack.ps1 -Action Restart -Service identity-service
```

For source changes, rebuild the Maven artifacts and images, then deploy. Image
tags ensure unchanged service images are reused:

```powershell
mvn -B clean package
.\baseltrack.ps1 -Action Build -Environment Local
.\baseltrack.ps1 -Action Deploy -Environment Local
```

Replace `identity-service` with one of:
`eureka-server`, `api-gateway`, `identity-service`,
`configuration-service`, `ingestion-service`, `calculation-service`,
`reconciliation-service`, `reporting-service`, or `notification-service`.
Other service images are reused when their build inputs are unchanged.
PostgreSQL is external and is never restarted by these commands.

## Schema changes and reference data

Flyway migrations are immutable after deployment: add a new version instead
of editing an applied file. Use the next unused integer in that service's
`db/migration` directory. Use additive, guarded SQL where local Hibernate
`update` may have already created the object. Review the migration against a
backup and the actual existing schema before deploying.

### G. Add a new entity/table

**Files:** Add the entity to the owning service. Add the next
`Vn__description.sql` in that service's `src/main/resources/db/migration`.
**Migration:** Required for shared/Stage databases. Local `update` can create
the table, but it does not replace the versioned migration.

Use the local restart to verify the entity. The Stage migration should create
the table and required keys using the mapped types and the repository's actual
query needs. Make the migration safe if local Hibernate already created the
table (for example, `CREATE TABLE IF NOT EXISTS` with a complete schema).

```powershell
.\baseltrack.ps1 -Action Restart -Service reporting-service
```

**Data:** A new table is added; no existing table is dropped. Existing records
in other tables are unchanged.

### H. Add a column

**Files:** Update the entity and add a new versioned migration to its service.
**Migration:** Required outside local development. Include an explicit safe
default/backfill plan; for large tables prefer nullable-add, batched
backfill, then a later constraint migration.

```sql
ALTER TABLE reporting_schema.regulatory_reports
    ADD COLUMN IF NOT EXISTS external_reference VARCHAR(100);
```

Replace the example schema/table/column/type with the real mapping.
**Restart/data:** Restart the owning service after the migration is deployed.
Existing rows receive only the SQL default/backfill you explicitly specify;
the example nullable column does not rewrite user data.

```powershell
.\baseltrack.ps1 -Action Restart -Service reporting-service
```

### I. Modify a column

**Files:** Update the entity and add one or more incremental migrations.
**Migration:** Required. Do not expect Hibernate `update` to safely infer a
rename, type conversion, data transformation, or destructive change. For a
rename, use expand-and-contract: add the new column, deploy compatible code,
backfill, switch reads/writes, and remove the old column in a later approved
migration after backups and usage checks.

**Restart/data:** Restart the affected service after each compatible phase.
Data is preserved unless the reviewed backfill/conversion explicitly changes
it. Never drop the old column in the same deployment that first introduces
the replacement.

```powershell
.\baseltrack.ps1 -Action Restart -Service reporting-service
```

### J. Add an index

**Files:** Add the next migration in the owning service. The existing
per-service index migrations are retained and are based on current repository
query patterns.
**Migration:** Required for shared/Stage. Add only an index justified by
frequent filters, joins, ordering, uniqueness, or measured query plans, for
example:

```sql
CREATE INDEX IF NOT EXISTS idx_report_bank_status
    ON reporting_schema.regulatory_reports(bank_id, approval_status);
```

Avoid duplicate/low-selectivity indexes. For a large production table, assess
lock impact and use an approved online-index procedure rather than blindly
running a blocking index build.
**Restart/data:** No application data is changed; restart the owning service
to apply the migration.

```powershell
.\baseltrack.ps1 -Action Restart -Service reporting-service
```

### K. Add predefined data

**Files:** Add a versioned migration in the service that owns the reference
data. Development-only sample employees remain in the opt-in development
seeder, not in production migrations.

For new rows, use a unique business key and `INSERT ... ON CONFLICT DO
NOTHING`. This makes a new migration repeat-safe without replacing a user's
existing value.

**Restart/data:** Restart the owning service to apply the new version. Only
the new reference rows are inserted.

```powershell
.\baseltrack.ps1 -Action Restart -Service identity-service
```

### L. Update predefined data

**Files:** Add a new versioned migration in the service that owns the
reference data. Do not edit the old seed migration.
**Migration:** Use a narrowly scoped `UPDATE` by stable key and document the
expected old/new values. Avoid broad updates that can replace operator-managed
values. For example, include the current value in the `WHERE` condition when
the change is only valid from a known prior state.
**Restart/data:** Restart the owning service to apply the new version. Only
the explicit reference rows in the migration are updated.

```powershell
.\baseltrack.ps1 -Action Restart -Service identity-service
```

## Already initialized databases and environment switching

### M. Apply migrations to a database initialized by the old SQL/JPA process

An existing schema without `flyway_schema_history` is not silently assumed to
be current. Keep `FLYWAY_BASELINE_ON_MIGRATE=false` by default; with that
setting, startup fails closed and reports the missing history instead of
guessing.

Before adopting:

1. Take a database backup and test the adoption against a staging copy.
2. Verify the seven schemas and that the migration role owns them and existing
   tables.
3. Check for duplicate investigation approvals; the existing reconciliation
   unique index migration will stop rather than discard duplicates:

   ```sql
   SELECT investigation_id, COUNT(*)
   FROM reconciliation_schema.approval_cases
   GROUP BY investigation_id
   HAVING COUNT(*) > 1;
   ```

4. For this one adoption startup, set `FLYWAY_BASELINE_ON_MIGRATE=true` and
   `FLYWAY_BASELINE_VERSION=0` in the private `.env` (or Jenkins Stage Secret
   File). Flyway records a baseline marker and then runs the numbered
   migrations. The historic baseline DDL and indexes use `IF NOT EXISTS`;
   reference inserts use unique-key conflict handling. The
   `V7__retire_deprecated_permissions.sql` migration intentionally marks the
   deprecated `REPORT_UPDATE` and `WORKFLOW_UPDATE` permissions inactive.
5. Start the services and verify health, readiness, and the migration history.
   Then restore `FLYWAY_BASELINE_ON_MIGRATE=false` and restart/redeploy.

```powershell
.\baseltrack.ps1 -Action Deploy -Environment Local
.\baseltrack.ps1 -Action SmokeTest -Environment Local
.\baseltrack.ps1 -Action Status -Environment Local
```

For Jenkins, update the existing Secret File in place, deploy the verified
Stage image, verify the migration and health, then update the same Secret File
back to `false`. Do not create a second Jenkins credential or copy the file
into the workspace.

If the schema already has Flyway history, leave baseline mode off. Flyway
validates checksums and applies only pending versions. If a migration fails,
do not manually mark it successful: inspect the error, repair the data/schema
under change control, and retry the same version.

**Data:** Baseline adoption records migration history; it does not delete
tables or rows. Existing DDL is reconciled with additive migrations. The
deprecated-permission change above is intentional. Unique-index conflicts
require an explicit data review; the migration never deletes duplicate rows.

### N. Switch between local and remote PostgreSQL

**Files/settings:** Change `DB_HOST`, port, database name, credentials, and
TLS mode in the same `.env`. No source code or alternate configuration file
changes are needed.

```powershell
.\baseltrack.ps1 -Action Deploy -Environment Local
```

The deployment recreates containers with the selected database settings and applies
pending migrations there. It does not copy data between databases. The local
and remote databases retain separate data and separate Flyway history.

## Stage and container operation

Stage deployment is performed by Jenkins using the existing agent,
`container_registry` credential, and `baseltrack-stage-env` Secret File. Use
the public entry point for approved Stage operations; do not copy the Secret
File into the workspace:

```powershell
$stageEnvFile = 'C:\approved\secrets\baseltrack-stage.env'
.\baseltrack.ps1 -Action Status -Environment Stage -EnvFilePath $stageEnvFile
.\baseltrack.ps1 -Action Logs -Environment Stage -EnvFilePath $stageEnvFile -Service identity-service
.\baseltrack.ps1 -Action Restart -Environment Stage -EnvFilePath $stageEnvFile -Service identity-service
.\baseltrack.ps1 -Action Diagnostics -Environment Stage -EnvFilePath $stageEnvFile
```

Use Jenkins' publication and approval stages for Stage image build/push and
deployment. Do not put database credentials, tokens, or Secret File contents
in shell arguments, logs, or Git.

## Database inspection notes and limits

- The project has seven JPA/PostgreSQL services and separate schemas; Gateway
  and Eureka do not connect to PostgreSQL.
- The inspected entities do not use JPA `@OneToMany`, `@ManyToOne`,
  `@ManyToMany`, or `@OneToOne` mappings. Therefore the classic ORM
  relationship N+1 issue is not present in the current mappings. Query count
  and SQL still need production-like profiling.
- Existing indexes were retained as migrations. No new index was added
  without a live query plan or measured access pattern.
- Hikari pool sizing remains configurable through the existing `DB_POOL_*`
  settings. Tune it with the database connection limit and total service
  replicas in mind.
- Podman diagnostics verify the selected containers and health endpoints. No
  live local or remote database is changed by this guide.
