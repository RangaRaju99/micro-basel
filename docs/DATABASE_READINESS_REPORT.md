# Database Readiness Report

## Local database inspection and initialization

Read-only inspection first verified the configured PostgreSQL 18.1 connection and found only the
empty `public` schema. After explicit approval, the prepared initializer was run successfully
against `baseltrack`. The existing `.env` was read but not modified, and no credentials were
printed.

| Check | Result |
|---|---|
| `.env` | Present, preserved, excluded from Git |
| `DB_URL` consistency | Host, port, and database name match |
| `psql` | Available at the installed PostgreSQL 18 path |
| PostgreSQL connection | Verified read-only |
| User schemas | Seven BaselTrack schemas now exist, plus `public` |
| Application tables | 80, matching all 80 mapped JPA entities |
| Constraints, indexes, sequences | Created by the reviewed DDL |
| Migration tables | None found; the project uses ordered SQL scripts |
| Table/sequence grants | No application grants; the chosen `postgres` superuser has inherent access |
| Database user | `postgres`; this is a superuser and is not recommended as a long-running application identity |
| SQL mutations | Approved initializer committed successfully |
| RBAC catalog | Approved migration added 10 permissions and marked 2 legacy broad permissions inactive; verified read-only |
| Runtime | Eureka is healthy and ready on port 8761 (PID 2996); all eight applications register UP; all health/readiness probes are UP; Gateway Swagger and all seven OpenAPI documents return HTTP 200 |

The database is reachable; the earlier blocker was only that `psql` was not on `PATH`. The expanded
script now finds it in `PATH`, the verified PostgreSQL 18 install location, or `-PsqlPath` /
`PSQL_PATH`. It remains read-only:

```powershell
.\scripts\check-db-readiness.ps1 -ReadOnly
```

## Source readiness

- Seven service schemas and their DDL are defined.
- A static comparison found 80 JPA entity mappings and 80 matching schema-qualified DDL tables;
  no mapped tables are missing after the current DDL updates. This is not a substitute for live
  Hibernate `ddl-auto=validate` startup.
- `database/initialize-baseltrack.sql` includes 24 schema/table/index/migration/reference-data
  scripts in one transaction with `ON_ERROR_STOP`. It does not create database roles or grants.
- `scripts/initialize-baseltrack.ps1` is approval-gated and restricted to local
  `localhost:5432/baseltrack`; the initial 23-script version completed successfully. The later
  RBAC permission migration was separately approved, applied transactionally, and verified.
- Each business service keeps `ddl-auto=validate`, `spring.sql.init.mode=never`, and
  `spring.jpa.open-in-view=false`.

## Remaining approval and runtime work

The approved schema, table, index, migration, and reference-catalog changes have been applied.
The current verified catalog contains 5 reference roles, 103 permission rows (101 active), 1
password-policy row, and 7 Configuration module rows. The approved RBAC migration verified both
legacy broad permissions inactive. No banks, employees, role-permission grants, or database roles
were created. Read-only verification confirmed all seven schemas, 80 tables, and the expected
permission status counts.

Employee email/bank mappings and role-permission assignments remain unapproved. The supplied
development password does not satisfy the existing 12-character minimum. Gmail and outbox delivery
remain disabled; external filings, financial policy inputs, and malware scanning remain unavailable.
All seven database-backed services started with Hibernate schema validation and report healthy and
ready. Eureka has eight UP registrations; Gateway Swagger and all seven provider OpenAPI documents
were verified. Authenticated business workflows and data-dependent Feign calls remain unverified
because no employee, bank, or role grants were provisioned.
See [DATABASE_ANALYSIS.md](DATABASE_ANALYSIS.md),
[RBAC_PERMISSION_MATRIX.md](RBAC_PERMISSION_MATRIX.md), and
[SWAGGER_RUNTIME_CREDENTIAL_CHECKLIST.md](SWAGGER_RUNTIME_CREDENTIAL_CHECKLIST.md).
