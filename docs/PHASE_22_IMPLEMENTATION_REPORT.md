# Phase 22 Implementation Report

## Status

**IN PROGRESS — authorized local migration, provisioning, and runtime verification are complete.**
Phase 22 is not declared fully complete: business workflow fixtures were intentionally not invented,
and report-generation/assignment integrations remain blocked on approved service contracts.

The local database was backed up, the exact approved migrations were applied transactionally, and
the proposal-checksum-guarded development access bootstrap completed. Only Identity and API Gateway
were stopped and restarted for the fixes in this report; other services were preserved.

## Implemented and applied

- Applied the Identity report-stage permission migration and Reporting workflow schema migration.
  The local catalog has seven schemas, 83 application tables, the required workflow columns, and
  the expected indexes. The backup and proposal-checksum evidence is recorded in the
  [runtime approval packet](proposals/phase22-runtime-approval-packet.md).
- Provisioned only the approved local data: two demo banks, eleven employee identities, eleven
  employee roles in addition to five existing roles, 235 role-permission links, eleven
  user-role links, and fourteen bank-access links. No business or workflow records were seeded.
- Preserved `.env`; secret values, passwords, and tokens were not written to the reports. The
  environment loader distributes the derived JWT signing key only to Identity and Gateway and
  keeps internal request-signing keys separate and caller/target scoped.
- Updated the non-web Identity security configuration so the guarded seeder can use its password
  encoder without requiring a servlet filter chain. Added regression coverage.
- Fixed Gateway authentication: the filter ran before route selection and could not identify a
  trusted target service, and registering it both as a component WebFilter and in the security
  chain caused it to run twice and strip the bearer header before authorization. The filter now
  resolves the matching configured route for signing and is instantiated only in the security
  chain.
- Fixed refresh-token replay handling: a reused rotated token now commits revocation of the
  replacement token family and the associated active session instead of rolling those writes back
  with the rejected request.
- Completed the supported-reference-data audit. Existing required values are the password policy,
  role/permission catalog, and seven Configuration modules. No source or approved specification
  defines Code Master values, so no Code Masters were invented.

## Verification

- The verified custom-format database backup was created before migrations and its restore listing
  was checked. The configured local database target was compared by the guarded preflight.
- Post-migration and post-provisioning verification found 16 active roles, 108 permissions (106
  active), one password policy, two banks, eleven users, 235 role-permission links, eleven
  user-role links, and fourteen bank-access links.
- A read-only transaction counted all 83 tables and rolled back. Twelve tables contain records;
  the other 71 are empty. Exact per-table counts are in
  [DATABASE_READINESS_REPORT.md](DATABASE_READINESS_REPORT.md). No calculation, ingestion,
  reconciliation, reporting, notification, or workflow business fixtures were seeded.
- Authentication succeeded for all eleven approved development employees. Each employee's role,
  exact permission set, bank scope, profile access, and logout were checked. The Data Operations
  Analyst received HTTP 403 for user-list access.
- Refresh rotation succeeded. Reuse of the prior refresh token returned HTTP 401; its replacement
  refresh token and the associated access token were then rejected, confirming family/session
  revocation. Invalid and expired JWTs were rejected, and logout invalidated profile access.
  Tokens and credentials were not printed.
- Identity and Gateway report healthy/ready. All nine service health endpoints are `UP`; Eureka
  returns HTTP 200 and has all eight application services registered `UP`. Gateway Swagger UI,
  Gateway API docs, and all seven service API-doc routes return HTTP 200.
- Historical generated-password warnings are masked: 89 log files were scanned, 40 warning
  entries were redacted, and zero unredacted entries remain. The latest startup captures for all
  nine services contain no generated-password warnings; no secret values were printed.
- Clean full-reactor `mvn clean verify` passed: all nine service modules succeeded; 2,414 tests in
  81 suites, zero failures, errors, or skips. This includes 24 Gateway tests and 373 Identity tests.
  JaCoCo totals are 44.31% line (3,572/8,062) and 28.00% branch (1,165/4,160), below the 95%/90%
  targets. See [JACOCO_AGGREGATE_COVERAGE_REPORT.md](JACOCO_AGGREGATE_COVERAGE_REPORT.md).
- Fresh isolated-build application classes for Gateway and Identity match the classes in their
  installed, running executable JARs. Gateway JAR SHA-256:
  `C5E25D1DF62C8DAB7785EBB7F8E9F44D2EC3A85B7C59A44170A6D29B0142A180`; Identity JAR SHA-256:
  `E8E362DF9440CF9FA017F76DD291BDC5BC3D06E85EFB02F279FBBEB5ABAFA3B5`.
- Coverage remains below the project targets. This did not block the expressly authorized local
  changes.

## Remaining boundaries

- Reporting has no approved signed Calculation snapshot contract or Identity eligibility contract.
  Report generation, explicit individual workflow assignment, and verified correction handoff
  remain fail-closed; all reporting workflow tables are empty.
- Gmail/outbox delivery, external filing, financial-policy inputs, and malware scanning are not
  configured. Operations requiring those providers remain unavailable or fail-closed.
- The configured local PostgreSQL `postgres` superuser is a development-only privilege risk and
  must not be used as a production service identity.
- Phase 21 remains in progress/deferred. Do not start Phase 23 or Phase 21R3/R4 while Phase 22 is
  still in progress.
