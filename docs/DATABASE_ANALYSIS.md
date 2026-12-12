# Database Analysis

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

A static source comparison found 80 JPA entity mappings and 80 matching schema-qualified tables
across the seven service DDL groups. No mapped entity tables are missing. Fourteen previously
missing mappings have been added to the base DDL, including each service's `regulatory_records`
table and the simple domain record mappings.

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
- The source documents contain the eleven employee IDs and responsibilities, but no approved bank
  code assignments or role-permission grants.
- Source and database authorization now separate calculation/report approvals and report/workflow
  lifecycle actions. Exact role grants remain subject to access-owner approval.
- Reporting schedules, calculation input provenance, financial policies, external filings,
  malware scanning, and real email delivery need owner-approved definitions/providers.

Read-only post-initialization checks confirmed all seven schemas, 80 tables, and the expected
reference-data counts. Live Hibernate validation, Eureka service discovery, login, authorization,
and Swagger tests remain pending. The original Eureka debugger launch ended without a responding
port. After explicit user approval, one retry reported a started session, but the health endpoint
refused connection and the debug session was no longer active. No current log explains why, and the
observed Java process was not identifiable as Eureka. No business service was launched.

Next, diagnose the unconfirmed Eureka launch; do not retry again until a cause is identified or
another retry is explicitly requested. Before seeding, obtain approved employee/bank mappings and
exact role grants. The database is initialized; do not rerun or alter it without approval.
