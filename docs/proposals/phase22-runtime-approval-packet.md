# Phase 22 Runtime Completion Evidence

## Execution status

The user explicitly authorized the local Phase 22 backup, reviewed migrations, checksum-bound
development access provisioning, and affected-service restarts. Those authorized operations are
complete for local PostgreSQL database `baseltrack`. No production or remote target was changed.
This document records execution; it does not extend the approval to other databases or data.

| Item | Result |
|---|---|
| Pre-change backup | Verified custom-format backup at `C:\Users\hp\AppData\Local\BaselTrack\Backups\Phase22-20261212T224721Z\baseltrack_before_phase22_migrations_20261212T224721Z.dump`; 268,667 bytes; SHA-256 `6010EE817B125F41D6FC002887CEAF25097899E976CE078CA4A8997C53562241` |
| Identity stage-permission migration | Applied transactionally; five stage permissions now active |
| Reporting workflow-schema migration | Applied transactionally; three tables, seven required columns, and indexes verified |
| Access-proposal approval | `APPROVED`; proposal SHA-256 `70E567D0BF14F092F36748FA7EA2FBCE7029ECE4242C347F1BFBFFEA37B28D76` |
| Guarded bootstrap | Preflight, checksum guard, exact approved provisioning, and post-write verification passed |
| Provisioned records | 2 banks, 11 employees, 11 proposed roles in addition to five existing roles, 235 role-permission links, 11 user-role links, 14 bank-access links |
| Service restart scope | Only Identity and API Gateway were gracefully stopped/restarted for verified fixes; unrelated services were preserved |
| Runtime checks | All nine health endpoints `UP`; eight Eureka application registrations `UP`; Gateway Swagger and all seven service OpenAPI routes HTTP 200 |
| Employee/auth checks | All 11 approved logins and exact role/permission/bank scopes passed; least-privilege denial, refresh rotation/replay revocation, invalid/expired JWT rejection, and logout invalidation passed |
| Database row-count audit | Read-only transaction, all 83 tables counted, ended with `ROLLBACK`; see [DATABASE_READINESS_REPORT.md](../DATABASE_READINESS_REPORT.md) |
| Secrets | `.env` preserved; no credentials, passwords, or token values included in this report |

## Database result

The current database has seven service schemas and 83 tables. The migration added the workflow
assignment history, query, and query history tables; required provenance columns and indexes were
verified. There are 108 permissions, 106 active, and 16 active roles. There are 38 audit-outbox
rows from the authorized auth/bootstrap activity. No business or workflow data was fabricated.

Mandatory project-defined reference values are present: one password policy, the role/permission
catalog, and seven Configuration modules. `code_masters` has zero rows because the project does not
define an approved value set. Report the exact count for every table in
[DATABASE_READINESS_REPORT.md](../DATABASE_READINESS_REPORT.md).

## Remaining design boundaries

### Reporting-to-Calculation snapshot

Calculation exposes snapshot endpoints, but Reporting has no approved Feign client, caller-target
signing key, or snapshot-verification contract. Its `calculation_result_id` is not the Calculation
snapshot ID. Before enabling report generation, approve and implement a signed contract defining
snapshot ownership, bank/period/type/status and content-hash verification, identity and bank-scope
propagation, versioning, idempotency, retries, audit, and failure behavior. Until then report
generation remains blocked and cannot create an actionable workflow or exportable report.

### Reporting-to-Identity eligibility

Reporting has no approved Identity contract that verifies active status, role, permissions, and
bank eligibility for an assigned employee. Do not query Identity tables from Reporting or trust a
body-supplied assignee. Approve a narrowly scoped signed eligibility contract and distinct internal
key before enabling individual assignment or delegation.

### Other unavailable providers

Email/outbox delivery, external filing, financial-policy inputs, and malware scanning are not
configured. Operations that require these providers remain unavailable or fail-closed. Coverage is
below the repository's stated 95% line / 90% branch target; provisioning was not delayed because
the user explicitly approved the local execution.

## Authorization record

| Scope | Status |
|---|---|
| Local pre-change backup and verification | Complete |
| Two reviewed local migrations | Complete |
| Exact approved local employee/bank/role provisioning | Complete |
| Graceful restart of affected Identity and Gateway services | Complete |
| Reporting integration contracts and external-provider enablement | Pending separate design/configuration work |
| Production changes | Not authorized or performed |
