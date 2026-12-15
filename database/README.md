# BaselTrack database

One PostgreSQL database is used with seven service-owned schemas. Application startup does not
change the database; database scripts require explicit review and approval before execution.

## Local initialization

Read-only inspection initially found only the `public` schema. The user approved and ran the local
initializer; it committed the seven BaselTrack schemas, 80 tables, indexes, migrations, and
reference data. It created no employee accounts, banks, role-permission grants, or database roles.

The idempotent initializer can be used again only after explicit approval:

```powershell
.\scripts\initialize-baseltrack.ps1 -Approved
```

The PowerShell wrapper reads the existing `.env` without printing credentials, restricts the target
to `localhost:5432/baseltrack`, discovers `psql` from `PATH`, `PSQL_PATH`, or the verified
PostgreSQL 18 path, and runs `initialize-baseltrack.sql`. The initial 23-script run completed successfully. The current entrypoint includes the
subsequently approved RBAC migration and the new JPA auditing migration bodies. Those JPA auditing
changes have not been executed against a database. Do not pass
`-Approved` again unless the target changes are reviewed and authorized.

The SQL entrypoint runs 25 SQL includes and seven JPA auditing migration bodies in this order:

1. Seven schema creation statements.
2. The seven service base-table scripts for the 85 current entity tables.
3. Identity authentication/outbox, Calculation batch/history, and Reconciliation uniqueness/
   optimistic-locking migrations.
4. The seven additive service-local JPA auditing migration bodies, inside the initializer's
   transaction.
5. The seven service index scripts.
6. Identity permission/password-policy/reference-role data and Configuration module data.
7. The narrow-RBAC migration, which deactivates the legacy broad `REPORT_UPDATE` and
   `WORKFLOW_UPDATE` codes.

All includes and migration bodies run inside one transaction with psql `ON_ERROR_STOP`; a failed
statement aborts the initialization. The entrypoint intentionally does not create database roles
or grants.

`02-create-database-roles.sql` and `03-grant-schema-permissions.sql` are for a production
per-service-account model and are not part of local initialization. The existing
`04-grant-local-shared-account.sql` requires a pre-created `baseltrack_app` role; it is not needed
when using the currently configured `postgres` account. The application-account choice must be
confirmed before launching services because `postgres` is a superuser.

Run read-only catalog verification separately:

```powershell
.\scripts\check-db-readiness.ps1 -ReadOnly
```

The five SQL scripts in `verification/` also remain read-only.

The current Identity initial data defines 103 permission codes. The approved local migration has
been applied and verified, leaving 101 active codes and two inactive legacy codes. The scripts do
not grant permissions to roles or create employee accounts. Role-permission assignments and
development employee accounts require separately approved mappings; see
`docs/RBAC_PERMISSION_MATRIX.md` and `docs/SWAGGER_RUNTIME_CREDENTIAL_CHECKLIST.md`.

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

Production deployments should use separately managed least-privilege service accounts, not the
local shared account. A local shared account across all seven schemas does not provide
database-enforced service isolation. The currently configured `postgres` superuser is especially
privileged and should be treated as a local-only choice.
Application properties use `validate`, never create or update.

## Environment

For local development set `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_URL`, `DB_USERNAME`, and
`DB_PASSWORD` for the one approved application account. The same account is used by all services.
Pool values may use `DB_POOL_MAX_SIZE`, `DB_POOL_MIN_IDLE`, and `DB_CONNECTION_TIMEOUT`.

## Verification

Run the scripts in `verification/` with an approved PostgreSQL client. They are read-only and do not
modify schemas, tables, constraints, indexes, or grants.

The local grant script is prepared only; it has not been executed. Review all SQL and obtain
authorization before applying it to any database.
