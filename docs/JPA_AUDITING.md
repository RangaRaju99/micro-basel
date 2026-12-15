# Centralized JPA auditing

## Scope and behavior

JPA auditing is enabled in the seven persistence services: Identity, Configuration,
Ingestion, Calculation, Reconciliation, Reporting, and Notification. API Gateway and
Eureka do not own JPA entities and are not configured for persistence auditing.

Each persistence service has a local `BaseEntity` mapped superclass. Its fields are:

| Field | Behavior |
| --- | --- |
| `createdAt` | Set on insert and left unchanged afterward |
| `updatedAt` | Set on insert and refreshed on JPA updates |
| `createdBy` | Set on insert from the trusted gateway principal |
| `updatedBy` | Set on insert and refreshed on JPA updates |

Entity identifiers and existing business fields remain in their entity classes. Audit
timestamps and auditor fields are read-only through entity getters; application services
should not assign them manually.

The service-local `JpaAuditingConfiguration` reads the `GatewayPrincipal` from Spring
Security's `SecurityContext`. It uses that principal's username, never a request parameter
or an unverified header. Missing, anonymous, or non-gateway authentication resolves to
`SYSTEM`, covering scheduled and background work without allowing the auditor provider
to fail.

Three existing numeric `created_by` fields represent user IDs rather than audit usernames.
Those business values are preserved as `createdByUserId` and remain mapped to their
existing `created_by` columns in `CalculationBatch`, `CalculationSnapshot`, and
`UserAccessCode`. The shared audit username for those entities is stored separately in
`audit_created_by`.

## Schema migrations

Additive migrations are prepared, but have **not** been run:

| Service | Migration |
| --- | --- |
| Identity | `database/identity/08-jpa-auditing.sql` |
| Configuration | `database/configuration/04-jpa-auditing.sql` |
| Ingestion | `database/ingestion/03-jpa-auditing.sql` |
| Calculation | `database/calculation/05-jpa-auditing.sql` |
| Reconciliation | `database/reconciliation/05-jpa-auditing.sql` |
| Reporting | `database/reporting/03-jpa-auditing.sql` |
| Notification | `database/notification/03-jpa-auditing.sql` |

The scripts add only missing columns and leave existing values and column definitions
alone. New audit columns are nullable: historical rows retain `NULL` where the original
timestamp or actor is unknown, rather than receiving fabricated attribution. JPA inserts
and updates populate the applicable fields going forward. Apply each script to its
service schema before deploying that service's audited entities.

No database connection, migration, or database write was performed while preparing this
change.

## Operations outside JPA callbacks

Spring Data auditing runs for entity lifecycle callbacks. Bulk or native SQL and direct
JDBC do not invoke those callbacks. In this repository, the Identity service's
`OtpAttemptRateLimitRepository.recordAttempt` upsert and `deleteExpiredWindows` cleanup
are native writes. The optional `RemoteDevelopmentAccessBootstrap` also uses
`JdbcTemplate` for provisioning. These paths do not automatically populate the new
auditor fields; retain that limitation in mind when changing them. Read-only native
queries do not require audit handling. Deletion events are not captured by these
creation/modification fields.

## Verification

`JpaAuditingConfigurationTest` verifies trusted-principal attribution and the `SYSTEM`
fallback. Service tests should continue to cover business behavior; a database-backed
integration test requires an explicitly configured test database and is not run against
the application's configured PostgreSQL database.
