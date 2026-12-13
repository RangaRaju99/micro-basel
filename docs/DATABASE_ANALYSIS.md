# Database Analysis

This report captures the original database initialization baseline. Later Phase 22 source changes
add three Reporting workflow tables and five stage permissions; the existing database remains at
the original 80-table, 103-permission state. See `PHASE_22_IMPLEMENTATION_REPORT.md` for current
readiness and validation.

## Architecture

BaselTrack uses one PostgreSQL database with seven service-owned schemas:

| Service | Schema |
|---|---|
| Identity | `identity_schema` |
| Configuration | `configuration_schema` |
| Ingestion | `ingestion_schema` |
| Reconciliation | `reconciliation_schema` |
| Calculation | `calculation_schema` |
| Reporting | `reporting_schema` |
| Notification | `notification_schema` |

Services use scalar IDs across service boundaries rather than cross-schema JPA relationships.
Business-service Hibernate settings use `validate`; SQL initialization is disabled.

## Live database snapshot

Read-only inspection verified PostgreSQL 18.1 connectivity to local `baseltrack`. Before
initialization, the only user schema was `public` and it contained no application objects. After
the user explicitly approved the prepared script, all seven service schemas and 80 tables were
created, along with their constraints, indexes, and migrations. The local `.env` was preserved.

The configured database user is `postgres` and is a superuser. The user explicitly approved this
local-only account for service startup; it grants applications broad cluster-level privileges and
must not be carried into production.

## Entity and DDL coverage

A static source comparison at initialization found 80 JPA entity mappings and 80 matching
schema-qualified tables. The current source adds three workflow tables, for a target of 83, but
these changes have not been applied to the live database. Fourteen mappings missing at the original
baseline were added to the base DDL, including each service's `regulatory_records` table and the
simple domain record mappings.

This static check does not verify column types, constraints, or Hibernate startup behavior against
the live database. `ddl-auto=validate` and repository queries remain unverified until services
start.

## Initialization and privilege plan

`database/initialize-baseltrack.sql` contains 24 schema, table, index, migration, and reference-data
scripts. It uses `ON_ERROR_STOP` and a single transaction. The approved initialization committed
the initial 93-code Identity permission catalog, default password policy, five reference roles, and
seven Configuration module records. The subsequently approved RBAC migration added ten
action-specific permissions and deactivated two legacy broad codes. The current database has 103
permission rows, 101 active, with no role-permission grants or employee accounts.

The initializer intentionally excludes:

- `02-create-database-roles.sql`, which contains placeholder passwords for separate service roles.
- `03-grant-schema-permissions.sql`, which is for the production per-service account model.
- `04-grant-local-shared-account.sql`, which assumes an existing `baseltrack_app` role and is not
  needed when using the currently configured superuser.
- Read-only verification queries, which are run separately.

`scripts/initialize-baseltrack.ps1` provides a local-only, explicit `-Approved` execution path and
completed successfully. No database roles, grants, banks, employee accounts, or role-permission
assignments were created.

## Provisioning and runtime blockers

- The Identity seeder is restricted to the `local` profile and disabled by default.
- It requires valid email addresses, active persisted bank codes, a compliant development password,
  and permission mappings for all non-Super-Admin roles.
- The provided password is shorter than the database's 12-character minimum; do not use it.
- The owner-approved implementation proposal contains the eleven employee IDs, synthetic emails,
  bank-code assignments, role mappings, and workflow responsibilities. It does not authorize
  database changes or seeding; no access records have been provisioned.
- Source and database authorization separate calculation/report approvals and report/workflow
  lifecycle actions. The current source includes five new stage permissions; the live database has
  not received them.
- Reporting schedules, calculation input provenance, financial policies, external filings,
  malware scanning, and real email delivery need owner-approved definitions/providers.

Read-only post-initialization checks confirmed all seven schemas, 80 tables, and expected
reference-data counts. Later Phase 22 work successfully verified a live Eureka/services/Swagger
run, but those runtime results predate the current source changes. The latest read-only preflight
still finds the old database schema and inactive stage permissions. Login and authenticated
workflow behavior remain unverified. Do not apply migrations or seed access without separate
authorization; see `PHASE_22_IMPLEMENTATION_REPORT.md` and the Swagger runtime checklist.

## Latest source-only update

The last read-only database snapshot remains seven service schemas, 80 tables, and 103 permissions
(101 active). The current source expects 83 tables and five additional report-stage permissions.
Neither the Reporting schema proposal nor the five-permission migration has been applied; the
employee/bank/role access proposal remains pending. No migration, seed, database write, or service
restart occurred during the latest implementation work. The previous Hibernate and runtime checks
pre-date the current Reporting source and must not be interpreted as validation of it. Review
[the Phase 22 approval packet](proposals/phase22-runtime-approval-packet.md) before any separately
authorized change.
