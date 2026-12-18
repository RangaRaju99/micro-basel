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

Additive audit-column migrations are versioned with the service's Flyway
migrations:

| Service | Migration |
| --- | --- |
| Identity | `identity-service/src/main/resources/db/migration/V10__jpa_auditing.sql` |
| Configuration | `configuration-service/src/main/resources/db/migration/V5__jpa_auditing.sql` |
| Ingestion | `ingestion-service/src/main/resources/db/migration/V4__jpa_auditing.sql` |
| Calculation | `calculation-service/src/main/resources/db/migration/V6__jpa_auditing.sql` |
| Reconciliation | `reconciliation-service/src/main/resources/db/migration/V6__jpa_auditing.sql` |
| Reporting | `reporting-service/src/main/resources/db/migration/V4__jpa_auditing.sql` |
| Notification | `notification-service/src/main/resources/db/migration/V4__jpa_auditing.sql` |

The migrations add only missing columns and leave existing values and column
definitions alone. New audit columns are nullable: historical rows retain
`NULL` where the original timestamp or actor is unknown, rather than receiving
fabricated attribution. JPA inserts and updates populate the applicable
fields going forward. Flyway applies each service migration before Hibernate
validates the entity mappings.

No live database connection, migration, or database write was performed while
preparing this change.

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
