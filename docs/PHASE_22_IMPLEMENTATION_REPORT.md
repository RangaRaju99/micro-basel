# Phase 22 Implementation Report

## Status

**IN PROGRESS / PARTIAL.** Eureka, all seven business services, Gateway health/readiness, centralized
Swagger, and all seven OpenAPI provider documents are verified live. Employee seeding, login, and
authenticated business workflows remain unverified because access mappings have not been approved.

## Implemented

- Added `scripts/load-env.ps1` to validate a Base64 master key with at least 256 bits and derive
  HKDF-SHA256 keys using distinct JWT and caller-target context labels.
- The master key is not exported to Java. Derived JWT material is sent only to Identity and API
  Gateway. Active internal signing keys are limited to their caller/receiver processes.
- Fixed caller-target verification for Identity-to-Configuration audit delivery and
  Calculation-to-Reconciliation API 4.18. The target services now verify the corresponding
  caller-target key instead of trying to validate it with a Gateway key.
- Changed all seven business services to require the same local `DB_USERNAME` and `DB_PASSWORD`
  with `ddl-auto=validate`. Added a clearly local-only shared-role grant script; existing
  production per-service database-role scripts remain available.
- Added the missing 14 JPA entity tables to the seven service DDL scripts. A static comparison now
  finds 80 entity mappings and 80 matching schema-qualified DDL tables.
- Added and ran the initial 23-script `database/initialize-baseltrack.sql` entrypoint and a
  local-only PowerShell wrapper that requires `-Approved`. The current 24-script source includes
  the subsequently approved, separately applied and verified RBAC migration.
- Reworked the PowerShell launch scripts to reuse healthy Eureka, launch each Java service as a
  tracked process, capture persistent stdout/stderr logs and process evidence, and wait for health,
  readiness, and Eureka registration. Business services start sequentially in the prescribed order,
  with Gateway last. The final live run verified all eight applications.
- Exposed the readiness probe paths to unauthenticated health checks while retaining hidden health
  details. Disabled the Actuator mail health indicator when `MAIL_ENABLED=false`; Identity health
  no longer depends on the configured external SMTP credentials.
- Removed an unused legacy generic Gateway signer from component scanning. The Gateway now starts
  with only its target-specific signing keys and does not require an unconfigured generic secret.
- Updated the Gateway JWT filter to pass explicitly public Actuator, Swagger, and OpenAPI requests
  without attempting internal request signing, even when a client supplies an invalid bearer token.
  It removes client-supplied Authorization and trusted-identity headers on these unauthenticated
  routes. Regression coverage verifies readiness, spoofed identity-header removal, and service
  OpenAPI paths.
- Environment-loader verification confirms the JWT key is identical for Identity and Gateway and
  absent from other services; internal keys are scoped to active caller/receiver relationships.
  Eureka and Gateway receive no DB credentials. The master key is not exported, and seed, mail,
  and outbox settings are disabled.
- Local Eureka does not require credentials by default. Optional server-side HTTP Basic remains
  configurable; business-service security is unchanged.
- Added an opt-in seeder restricted to the `local` Spring profile. It creates the eleven supplied
  employee IDs and role names only when absent, BCrypt-encodes the private development password,
  checks it against the database password policy, and never resets an existing account or role.
- The initializer requires supplied emails, existing active bank codes, and permission-code
  mappings. It resolves bank IDs from persisted bank records and does not invent these values.
  A newly created Super Admin role receives all active permissions; maker-checker authorization
  remains enforced in business workflows. For existing roles it verifies the approved mapping
  without changing it and fails on a mismatch.
- Isolated Maven compiled classes and generated annotations under `target/maven-build`; normal JAR,
  test-report, and coverage output paths remain unchanged.
- Updated the local startup scripts, `.env.example`, Compose configuration, database guidance, key
  matrices, and implementation status. The existing `.env` was checked without printing values
  and was preserved without modification.
- Expanded the read-only PostgreSQL readiness script to discover `psql` from PATH, the verified
  PostgreSQL 18 path, or `PSQL_PATH`. It connected successfully to the configured local database,
  confirmed seven schemas and 80 tables, and completed with `ROLLBACK`; no database changes were
  made by the verification. Earlier approved initialization created five reference roles, 93
  initial permissions, one password-policy row, and seven Configuration modules. The separately
  approved migration then expanded the catalog to 103 permissions (101 active). No employees,
  banks, or role grants were created.
- Added distinct calculation-approval, report-lifecycle, report-request-cancel, and workflow-stage
  permissions at Gateway and Reporting service boundaries. The identity catalog script now defines
  103 codes. With explicit approval, the idempotent migration added the ten action permissions
  and deactivated the legacy broad `REPORT_UPDATE`/`WORKFLOW_UPDATE` codes; read-only verification
  confirmed 101 active permission rows and no role grants. Role-stage assignments remain
  unapproved.

## Verification

- Environment-loader checks: derived JWT value is shared only by Identity/Gateway; target-specific
  internal keys match across caller/receiver pairs, unrelated keys are omitted per target, the
  master is not exported, and API Gateway does not inherit database credentials.
- Fresh full-reactor `mvn -DskipTests=false test` passed: 2,396 tests, zero failures, errors, or
  skips. The Gateway module passed all 23 tests, including five tests in the focused public-route
  contract class.
- Fresh per-module JaCoCo XML counters: 42.98% line (3,063/7,126) and 25.62% branch
  (974/3,802). The 95% line and 90% branch targets remain unmet. See
  `docs/JACOCO_AGGREGATE_COVERAGE_REPORT.md`.
- The new startup scripts pass PowerShell parsing. Scoped environment checks passed for all nine
  services without printing secrets, including the 256-bit JWT key floor and key distribution.
- Eureka is healthy and ready on port 8761 (PID 2996); root and registry return HTTP 200. All eight
  expected applications have one `UP` registry instance. All eight services report health and
  readiness `UP`.
- Gateway Swagger returns HTTP 200. All seven proxied OpenAPI JSON documents return HTTP 200,
  OpenAPI 3.1.0, and a non-empty path set.
- The read-only PostgreSQL check completed and rolled back without database changes. Seven schemas
  and 80 tables are present. No employee/bank/role data was seeded.
- The first launch pass exposed two issues and was stopped before the clean pass: readiness URLs
  were unauthorized and Identity's mail health indicator contacted SMTP despite mail delivery being
  disabled. The corrected configuration was rebuilt and the final eight-service runtime is healthy.
- The first Gateway attempt also exposed an unused generic signer bean with a missing property and
  a JWT filter that rejected public documentation/health routes. After removing the unused bean and
  adding public-route regression tests, Gateway starts and all docs pass, including requests carrying
  an invalid bearer header.

## Blockers and boundaries

- The supplied configuration snapshot contained exposed credentials. Rotate those credentials
  before use; none were copied into source or documentation. The existing `.env` remains excluded
  by `.gitignore`.
- The pasted common employee password conflicts with the existing minimum-length password policy.
  Supply a new development-only value through `DEFAULT_EMPLOYEE_PASSWORD` that satisfies the policy.
- Approved employee emails, bank-code assignments, and non-Super-Admin role-permission mappings
  are absent. The approved permission catalog migration is applied, but exact role assignments
  remain unapproved. Keep
  `DEVELOPMENT_USER_SEED_ENABLED=false` until exact mappings and any required permission-model
  changes are approved. See `docs/RBAC_PERMISSION_MATRIX.md` and
  `docs/SWAGGER_RUNTIME_CREDENTIAL_CHECKLIST.md`.
- The user confirmed the configured `postgres` superuser for local services. This remains a
  significant local-only privilege risk and must not be used in production.
- No frontend source or package manifest exists in this workspace, so client-side permission
  filtering cannot be implemented here.
- Regulatory review ordering and employee submission responsibilities conflict across the supplied
  references. Do not select or fabricate a workflow transition until the owner confirms the
  intended sequence.
- Approved financial policies, input provenance, filing, malware-scanning, and external-notification
  providers remain unavailable. Related operations continue to fail closed.
- Phase 21 remains in progress/deferred. Do not start Phase 21R3/R4 while Phase 22 is active.

## Next locally actionable work

Keep the verified runtime running; do not restart Eureka while healthy. Employee/bank/role approvals
are still needed before the seeded-account login, token lifecycle, RBAC, and authenticated workflow
tests can be performed. Review the approval checklist and role matrix; do not seed or alter the
initialized database without explicit approval. Re-run the full Maven verification and coverage
report after the remaining approved access data is configured.
