# Final Blocker Report

## Database

- PostgreSQL connectivity and the approved schema initialization are verified read-only after the
  authorized migration. Seven schemas and 80 tables exist; 103 permission rows are present (101
  active). No employees, banks, role grants, or database grants were created.
- The configured application account is the `postgres` superuser; this is a local-only risk.
- Hibernate `ddl-auto=validate` passed during startup for all seven business services.

## Eureka

- Source is locally implemented and standalone tests pass.
- Eureka is healthy and ready on port 8761 (PID 2996); all eight clients are registered `UP`.
- All eight health/readiness checks are `UP`; Gateway Swagger and seven OpenAPI definitions return
  HTTP 200.
- Authenticated API workflows remain blocked pending approved employees, banks, and role grants.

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

- Latest full-reactor tests passed with no failures, errors, or skips; see the Phase 22 report for
  the current count.
- Line coverage: 42.98%.
- Branch coverage: 25.62%.
- Mandatory 95/90 targets are unmet.
