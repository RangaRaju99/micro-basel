# Final Blocker Report

## Database

- PostgreSQL connectivity and the approved schema initialization are verified read-only after the
  authorized migration. Seven schemas and 80 tables exist; 103 permission rows are present (101
  active). The new implementation expects 83 tables and 108 permissions (106 active); its
  report-workflow schema and five stage permissions are not yet applied. No employees, banks, role
  grants, or database grants were created.
- The configured application account is the `postgres` superuser; this is a local-only risk.
- Hibernate `ddl-auto=validate` passed during startup for all seven business services.

## Eureka

- Source is locally implemented and standalone tests pass.
- Eureka is healthy and ready on port 8761 (PID 2996); all eight clients are registered `UP`.
- All eight health/readiness checks are `UP`; Gateway Swagger and seven OpenAPI definitions return
  HTTP 200 in the previous runtime verification. Current Identity/Gateway/Reporting source changes
  have not been deployed to that runtime.
- The employee, bank-scope, role, and workflow decisions are approved for implementation, but not
  for database writes or seeding. The latest read-only preflight correctly fails on the stale
  database schema and five inactive stage permissions.

## Feign and outbox

- One real Identity audit client exists.
- Other provider contracts and caller-target keys remain incomplete.
- Distributed replay storage remains process-local.
- Live acknowledgment is blocked.

## Financial and reporting requirements

- Approved risk weights, capital/liquidity/leverage policies, reconciliation matching rules and report mappings remain unavailable.
- Fail-close behavior returns BLOCKED rather than invented results.

## File and external integrations

- Malware scanning, approved XLSX/XML/JSON parsers, external submission and external notification delivery remain unavailable.

## Testing

- Fresh `mvn verify -Dspring-boot.repackage.skip=true` passed 2,412 tests, with zero failures,
  errors, or skips. Repackaging was skipped because the healthy Gateway was using its existing JAR;
  no service was stopped or restarted.
- Line coverage: 43.89%.
- Branch coverage: 27.92%.
- Mandatory 95/90 targets are unmet.

## Current Reporting implementation blockers

- The pending 83-table workflow schema and five stage permissions are not in the current database;
  authenticated workflow behavior and current-source Hibernate validation remain unverified.
- Calculation snapshot endpoints exist, but Reporting has no approved Feign/internal-signing
  contract; the API snapshot ID also differs from the current `calculation_result_id` field.
- No approved report renderer/file service exists. Generation, regeneration, export, and download
  remain blocked rather than claiming success.
- Identity has no approved employee eligibility API for Reporting. Individual workflow assignment
  and query delegation remain blocked.
- Migration approval, backup/rollback evidence, user/bank provisioning approval, and live Swagger
  verification remain outstanding. See `proposals/phase22-runtime-approval-packet.md`.
