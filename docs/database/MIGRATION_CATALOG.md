# Database migration catalog

Each persistence service owns the migration history for its PostgreSQL schema.
Flyway applies an unapplied version once at that service's startup. Hibernate
validates shared-environment mappings; it does not replace the migration
history.

Do not edit an applied SQL migration: Flyway validates migration checksums.
Document changes in a new version and keep database backups and adoption
procedures aligned with the [database setup guide](DATABASE_SETUP.md).

| Service | Schema | Module owner(s) | Migration sequence |
| --- | --- | --- | --- |
| Identity & Access | `identity_schema` | Raju, Charan, Subiksha | V1 tables; V2 regulatory records; V3 indexes; V4 reference data; V5 authentication outbox; V6 outbox delivery; V7 deprecated-permission retirement; V8 reporting-stage permissions; V9 user access codes; V10 JPA auditing |
| Configuration & Audit | `configuration_schema` | Lakshmi | V1 tables; V2 regulatory records; V3 indexes; V4 reference data; V5 JPA auditing |
| Data Ingestion | `ingestion_schema` | Bhavya, Yogapriya | V1 tables; V2 regulatory records; V3 indexes; V4 JPA auditing |
| Basel IV Calculation | `calculation_schema` | Naveen | V1 tables; V2 regulatory records; V3 indexes; V4 calculation batches; V5 calculation history audit columns; V6 JPA auditing |
| Data Quality & Reconciliation | `reconciliation_schema` | Yogapriya, Sathish | V1 tables; V2 regulatory records; V3 indexes; V4 approval-case indexes; V5 investigation optimistic locking; V6 JPA auditing |
| Regulatory Reporting & Workflow | `reporting_schema` | Sohail, Yuvan, Raju, Lakshmi | V1 tables; V2 regulatory records; V3 indexes; V4 JPA auditing; V5 existing workflow schema upgrade and history backfill |
| Query & Notification | `notification_schema` | Gowtham, Sankarrao, Subiksha | V1 tables; V2 regulatory records; V3 indexes; V4 JPA auditing |

Primary keys, foreign keys, table names, and columns are defined in the
migrations and corresponding JPA entities. Repository queries and measured
access patterns inform indexes; avoid adding indexes without reviewing query
usage and migration impact.

Configuration & Audit provides a shared platform capability. Each service
owner remains responsible for changes to that service's schema and for using
the shared audit capability correctly. The shared component does not transfer
schema ownership between services.

See the [ownership matrix](../project/TEAM_OWNERSHIP.md) and
[migration workflow](FLYWAY_MIGRATION_GUIDE.md).
