# BaselTrack database reference

BaselTrack uses one PostgreSQL database with seven service-owned schemas.
Application startup validates the schema; it does not create or update it.
For ordered first-time setup, execution locations, and repeat startup commands,
use the canonical [runbook index](../docs/runbooks/README.md).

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

## Baseline and verification files

- [`initialize-baseltrack.sql`](./initialize-baseltrack.sql) is the local
  `psql` entrypoint. It includes the schema/table scripts, baseline data,
  auditing columns, indexes, and current migrations in one guarded transaction.
- [`initialize-baseltrack-remote.sql`](./initialize-baseltrack-remote.sql) is
  the standalone PostgreSQL script for an approved remote development
  database. Run it in the database client specified by the
  [remote runbook](../docs/runbooks/remote/README.md).
- [`verify-baseltrack-remote.sql`](./verify-baseltrack-remote.sql) and the
  read-only scripts in [`verification/`](./verification/) inspect schemas and
  database state; they do not repair or modify it.

Both baseline initializers refuse to run when a BaselTrack schema already
exists. Never rerun a baseline to apply a later change.

## Existing databases and additive migrations

For an existing database, determine which reviewed migrations have already
been applied before deploying code that depends on them. Do not apply a
migration twice unless its own instructions explicitly support that.

- [`identity/07-user-access-codes.sql`](./identity/07-user-access-codes.sql)
  creates the administrator-issued OTP tables and permission.
- JPA auditing migrations add the service audit columns when absent:
  [`identity/08-jpa-auditing.sql`](./identity/08-jpa-auditing.sql),
  [`configuration/04-jpa-auditing.sql`](./configuration/04-jpa-auditing.sql),
  [`ingestion/03-jpa-auditing.sql`](./ingestion/03-jpa-auditing.sql),
  [`calculation/05-jpa-auditing.sql`](./calculation/05-jpa-auditing.sql),
  [`reconciliation/05-jpa-auditing.sql`](./reconciliation/05-jpa-auditing.sql),
  [`reporting/03-jpa-auditing.sql`](./reporting/03-jpa-auditing.sql), and
  [`notification/03-jpa-auditing.sql`](./notification/03-jpa-auditing.sql).

Apply migrations using an authorized database owner/account. The application
runtime account must have the required table and sequence privileges. The
baseline scripts do not create database roles or grant privileges.

## Runtime account

All seven database-backed services currently use the same configured
`DB_USERNAME` and `DB_PASSWORD`. The local shared account does not provide
database-enforced service isolation. The configured `postgres` superuser is
for local development only; shared environments should use DBA-managed
least-privilege accounts. Role and grant SQL files are optional DBA
operations, not part of baseline setup.

Keep database credentials in ignored environment files; do not put passwords
in SQL, commands, logs, or source control.
