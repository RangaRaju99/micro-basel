# BaselTrack Database, Startup, Swagger, and Coverage Guide

**Status date:** 2026-12-13
**Scope:** Documentation of the current repository and local verification state. No application
code was changed to produce this guide.

## 1. Short answer

The normal order is:

1. Prepare and verify PostgreSQL access and the seven service schemas.
2. Start or reuse Eureka.
3. Start the business services in the repository's scripted order; Gateway starts last.
4. Verify health, readiness, Eureka registration, and Gateway OpenAPI access.
5. In Gateway Swagger, log in through Identity, authorize with the access token, then proceed
   through permitted reads in Identity and Configuration.
6. Only continue into ingestion, reconciliation, calculation, reporting, or notifications when
   approved business inputs and external dependencies exist.

Changing a database username or password does **not** create schemas, tables, indexes, roles, or
grants. Startup validates the database schema; it does not migrate or seed it.

## 2. Database settings and initialization

### Changing the application's database account

The current local setup uses one shared application database account for all seven business
services. Keep these values consistent in the private root `.env`:

```text
DB_HOST=
DB_PORT=
DB_NAME=
DB_URL=
DB_USERNAME=
DB_PASSWORD=
```

`DB_URL` must point to the same host, port, and database as the other `DB_*` values. Do not put
passwords in this guide, Swagger, command history, or chat. The current local account was verified
as PostgreSQL `postgres`, which is a superuser and is a **local-development-only risk**.

If only the password changes, an authorized database administrator must update the database
account password and the private `.env` value together. If the username changes, that role must
already exist and have the required `CONNECT`, schema `USAGE`, table, and sequence privileges.
The application startup scripts do not create the role or grant permissions.

The repository includes reviewed SQL for database roles and grants:

- `database/02-create-database-roles.sql` defines separate service roles with placeholder
  passwords. It is not a ready-to-run credential script.
- `database/03-grant-schema-permissions.sql` grants each service access to its own schema.
- `database/04-grant-local-shared-account.sql` is a local shared-account option and expects the
  `baseltrack_app` role to have already been created.

These are DBA operations. Review and approve them separately; do not run them with application
credentials or against a production database by assumption. The current local startup path uses a
shared `DB_USERNAME` and `DB_PASSWORD`, not seven independently configured DB accounts.

### Schemas, tables, migrations, and indexes

The SQL entrypoint is [`database/initialize-baseltrack.sql`](../database/initialize-baseltrack.sql).
It applies schema creation, service table definitions, migrations, indexes, and reference/permission
data in a transaction. It intentionally does not create database roles or grants and is separate
from application startup.

The wrapper [`scripts/initialize-baseltrack.ps1`](../scripts/initialize-baseltrack.ps1):

- Requires the explicit `-Approved` switch.
- Restricts initialization to `localhost:5432/baseltrack`.
- Does not initialize an arbitrary host or database name.

Therefore, if `DB_HOST`, `DB_PORT`, or `DB_NAME` changes to another target, this wrapper will reject
that target. A DBA must review and apply the SQL to the approved database through an authorized
process; do not alter the scripts just to bypass the restriction.

Before startup, the read-only preflight is:

```powershell
.\scripts\check-db-readiness.ps1 -ReadOnly
```

For the currently documented local database, the latest readiness report records seven schemas,
83 application tables, 11 development users, two banks, seven Configuration modules, and empty
business/workflow tables. It also says the current database is already initialized. Do **not**
rerun initialization or development-access provisioning against it just to change a password.
See [`DATABASE_READINESS_REPORT.md`](DATABASE_READINESS_REPORT.md) and
[`database/README.md`](../database/README.md).

Development users are a separate, explicitly approved provisioning workflow. The normal startup
scripts keep seeding disabled. [`scripts/initialize-development-access.ps1`](../scripts/initialize-development-access.ps1)
requires the approved proposal and explicit apply authorization; do not run it against the current
database, which already has development users and bank access.

All service persistence configurations use schema validation (`ddl-auto=validate`). A missing or
incompatible mapped table/column should fail validation; startup does not create it. Indexes are
managed by the reviewed SQL and should be checked with the database verification scripts rather
than assumed to be created or checked by Hibernate validation.

## 3. Startup order

Run commands from the repository root in PowerShell. These scripts reuse healthy processes; they
do not apply SQL or seed employees.

### A. Verify PostgreSQL first

Run the read-only preflight above. Resolve any connectivity, schema, table, or permission problem
before starting the Java services.

### B. Start or reuse Eureka

```powershell
.\scripts\start-eureka.ps1 -EnvFile .env
```

Eureka uses port `8761` by default. The script checks health/readiness and the Eureka root/registry
endpoints. A healthy existing registry is reused, not restarted.

### C. Start or reuse business services

```powershell
.\scripts\start-business-services.ps1 -EnvFile .env
```

The script's order is:

1. Identity — `8081`
2. Configuration — `8082`
3. Ingestion — `8083`
4. Reconciliation — `8085`
5. Calculation — `8084`
6. Reporting — `8086`
7. Notification — `8087`
8. API Gateway — `8080`

For each application it checks health/readiness and Eureka registration. The Gateway is deliberately
started last. The order of service startup is not permission to execute every service's mutating
business APIs.

### D. Verify availability

| Component | Default port | Check |
|---|---:|---|
| Eureka | 8761 | `/actuator/health` and `/eureka/apps` |
| API Gateway | 8080 | `/actuator/health/readiness` |
| Identity | 8081 | `/actuator/health/readiness` |
| Configuration | 8082 | `/actuator/health/readiness` |
| Ingestion | 8083 | `/actuator/health/readiness` |
| Calculation | 8084 | `/actuator/health/readiness` |
| Reconciliation | 8085 | `/actuator/health/readiness` |
| Reporting | 8086 | `/actuator/health/readiness` |
| Notification | 8087 | `/actuator/health/readiness` |

Open centralized Swagger at:

```text
http://localhost:8080/swagger-ui/index.html
```

Gateway OpenAPI is available at `/v3/api-docs`; the seven proxied documents are under
`/{service-name}/v3/api-docs`. Swagger loading alone does not establish that the database or
business workflow is ready.

## 4. Swagger authentication rules

1. Use the Gateway Swagger UI, not direct business-service ports, for authenticated API calls.
2. Select the service document from the Swagger service selector.
3. In Identity, call `POST /api/auth/login` with a provisioned development username and its
   privately held password.
4. Copy only `data.accessToken` into **Authorize**. The bearer scheme adds `Bearer`; do not add
   internal HMAC headers, `X-User-Id`, `X-Roles`, `X-Permissions`, or `X-Bank-Ids`.
5. Confirm the generated request has an `Authorization: Bearer ...` header before calling a
   protected operation.
6. Record status, application code, domain status, and correlation ID. Never record the token,
   refresh token, or password.

The development personas are documented in
[`03-RBAC-AND-SECURITY.md`](swagger-testing/03-RBAC-AND-SECURITY.md). `EMP1001` is the Super Admin
development persona and has both demo-bank scopes in the documented local database. Use only the
private development password configured for that environment; no password is included here.

Expected security behavior:

- Protected API without, or with an invalid/expired/revoked, JWT: `401`.
- Authenticated user without the required permission or bank scope: `403`.
- Do not assume the `Super Admin` development role bypasses every service-level workflow rule.

## 5. Recommended API sequence

This is the safe verification order through Gateway Swagger. It starts with reads and stops where
the current database or integrations do not support a real business workflow.

| Order | Swagger service | API call(s) | Purpose / expected result |
|---:|---|---|---|
| 1 | Identity | `POST /api/auth/login` | Public login; obtain access/refresh tokens privately. |
| 2 | Identity | Authorize with access token; `GET /api/profile` | Confirm authenticated identity; expect `PROFILE_RETRIEVED`. |
| 3 | Identity | `GET /api/banks?page=0&size=100`; `GET /api/banks/{bankId}` | Read bank scopes and use returned numeric IDs, not guessed IDs. |
| 4 | Identity | `GET /api/roles?page=0&size=100`; optionally `GET /api/users` | Inspect role mappings/personas if the caller has the required permission. |
| 5 | Identity | `GET /api/password-policy`; optionally `GET /api/sessions` | Read policy or an authorized session ID; do not invent session IDs. |
| 6 | Configuration | `GET /api/modules`; `GET /api/configurations`; `GET /api/code-masters` | Read reference/configuration state. Seven modules exist; configuration and code-master rows are not seeded. |
| 7 | Ingestion | `GET /api/source-systems`; `GET /api/data-feeds`; `GET /api/ingestion-schedules` | Read current setup. These business tables are empty in the documented local state. |
| 8 | Ingestion, only with approved disposable test data | `POST /api/source-systems` → `POST /api/data-feeds` → verify with GETs; optionally create a schedule | Use IDs returned by the prior response. These writes are not required for startup; plan cleanup. |
| 9 | Ingestion | `POST /api/data-submissions` | Currently uploads remain `UNVERIFIED`; there is no configured malware scanner. Stop here—do not claim a validated or safe submission. |
| 10 | Reconciliation | `GET /api/dq/validated-risk-inputs`; read `/api/reconciliation` routes | Current validated-risk input result is blocked; no approved matching policy or eligible input is seeded. |
| 11 | Calculation | `GET /api/calculations/dependencies?reportingPeriod=YYYY-MM-DD` | Check eligibility for an authorized bank scope. Current dependencies report `eligible=false`. |
| 12 | Reporting | Read report/workflow routes only if a real approved record exists | No report/workflow fixtures, approved calculation snapshot handoff, template content, or renderer are available. Generation is fail-closed. |
| 13 | Notification | Read-only notification/query routes only if records exist | No notification fixtures or delivery provider are configured. `POST /api/notifications/send` is denied by Gateway default-deny; do not bypass it. |
| 14 | Identity | Optional refresh/logout test with a dedicated test session | Refresh rotates the token family. Logout requires a real session ID and permission; do not log out a shared identity. |

### If business workflow prerequisites are later approved

The intended data dependency is:

1. Approved Configuration/reference definitions.
2. Approved Ingestion source/feed and a supported file layout.
3. Submission accepted, scanned clean, and validated under approved DQ rules.
4. Reconciliation using approved matching rules and eligible input.
5. Calculation dependency check, then an approved calculation run and snapshot.
6. Reporting from the approved snapshot and a real approved template/renderer.
7. Reporting workflow stages, if a report is generated:
   Risk review → Finance review → automatic internal gate → Compliance approval →
   Management authorization → internal submission by a Regulatory Reporting Analyst →
   independent post-submission Regulatory Review.
8. Notifications only after an approved provider and delivery process are configured.

These are conditional business steps, not calls to execute with fabricated data. In the current
verified state, business tables are empty; ingestion scanning, calculation dependencies, report
rendering/snapshot handoff, and external notifications are not ready. An HTTP `2xx` or a persisted
`BLOCKED` record is not proof that the business operation succeeded.

## 6. API security and full contract test

The seven live Gateway OpenAPI documents currently describe 250 operations: 245 protected and
five public authentication operations:

- `POST /api/auth/login`
- `POST /api/auth/refresh-token`
- `POST /api/auth/forgot-password`
- `POST /api/auth/reset-password/validate`
- `POST /api/auth/reset-password`

The existing [`scripts/test-baseltrack-apis.ps1`](../scripts/test-baseltrack-apis.ps1) is a broad
automated Gateway contract and API smoke runner. It checks OpenAPI security contracts, unauthenticated
protected operations, public auth endpoints, provisioned personas, JWT lifecycle, and read-only
routes. It also creates and deletes disposable Ingestion source/feed records and changes test
sessions. Run it only against an approved isolated development database, after confirming the
required fixtures and cleanup permissions. Do not run it against production or shared data.

For operation schemas and endpoint-level details, see the
[`complete API reference`](swagger-testing/05-COMPLETE-API-TESTING-REFERENCE.md) and the numbered
guides for [Identity](swagger-testing/02-IDENTITY-AND-SESSIONS.md),
[Configuration](swagger-testing/04-CONFIGURATION-AND-REFERENCE-DATA.md),
[Ingestion](swagger-testing/06-INGESTION-AND-DATA-QUALITY.md),
[Reconciliation and Calculation](swagger-testing/07-RECONCILIATION-AND-CALCULATION.md),
[Reporting](swagger-testing/08-REPORTING-WORKFLOW-AND-QUERIES.md), and
[Notifications](swagger-testing/09-NOTIFICATIONS-AND-INTEGRATIONS.md).

## 7. Current test and coverage results

Fresh full-suite result for this documentation run:

- **Tests executed:** 2,566
- **Failures / errors / skipped:** 0 / 0 / 0
- **Modules:** all nine Maven applications
- **Coverage source sets:** `src/main/java` and `src/test/java`, aggregated across all modules

Coverage was recalculated from fresh JaCoCo execution data on 2026-12-13. `src/test/java` coverage
measures execution of test-source code; it is not the percentage of production code tested. The
combined column is the line/branch/instruction coverage of both Java source sets together.

| Scope | Line | Branch | Instruction |
|---|---:|---:|---:|
| `src/main/java` | **58.78%** | 40.61% | 48.84% |
| `src/test/java` | **98.79%** | 78.26% | 96.19% |
| Combined source sets | **73.70%** | 42.11% | 65.32% |

| Module | `src/main/java` line | `src/test/java` line |
|---|---:|---:|
| Eureka | 91.30% | 100.00% |
| API Gateway | 83.28% | 100.00% |
| Identity | 60.41% | 98.15% |
| Configuration | 50.52% | 98.35% |
| Ingestion | 62.50% | 96.52% |
| Calculation | 54.13% | 98.45% |
| Reconciliation | 58.13% | 99.35% |
| Reporting | 60.00% | 99.63% |
| Notification | 43.73% | 99.52% |

The current main-source line result is below the project's configured 95% line / 90% branch
coverage gate, and below a 90% `src/main/java` target. A passing test run does not mean that
coverage target was met.

To reproduce the reports in a build workspace, with no service depending on generated `target`
artifacts:

```powershell
mvn clean test
mvn jacoco:report
.\scripts\generate-jacoco-test-source-reports.ps1
node .\scripts\aggregate-jacoco-local.cjs
```

`mvn clean` removes generated build artifacts; rebuild packages before using startup scripts that
need JARs.

## 8. Related repository documentation

- [Scripts overview](../scripts/README.md)
- [Database guide](../database/README.md)
- [Database readiness report](DATABASE_READINESS_REPORT.md)
- [Swagger startup and access](swagger-testing/01-STARTUP-AND-ACCESS.md)
- [RBAC and security](swagger-testing/03-RBAC-AND-SECURITY.md)
- [Swagger troubleshooting and database checks](swagger-testing/10-TROUBLESHOOTING-AND-DATABASE-CHECKS.md)
