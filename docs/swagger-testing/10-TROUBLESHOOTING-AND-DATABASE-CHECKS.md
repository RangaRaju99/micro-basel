# 10 — Troubleshooting and read-only database checks

## Fast diagnosis

| Symptom | Check |
|---|---|
| Swagger UI unavailable | Check Gateway readiness, then `/swagger-ui/index.html`; do not restart healthy services |
| A service document fails | Check that service's readiness and Eureka registration, then `/{service}/v3/api-docs` |
| `401` | Missing/expired/revoked token, wrong issuer/audience, or invalid JWT; obtain a fresh token privately |
| `403` | Valid identity lacks the mapped permission or bank scope; check the Gateway matrix and assigned role |
| Empty list | Expected before approved business fixtures; check the service-owned schema read-only |
| `BLOCKED` domain status | Follow the blocker in guides 06–09; an HTTP 2xx is not a business success |
| `404` | Check route spelling and whether it is one of the six legacy paths absent from live OpenAPI |
| `5xx` | Capture timestamp, method/path, response code/message and correlation ID; redact credentials |

## Database state

Current local verification found seven schemas and 83 application tables. There are 11 active
development users, two active banks, 108 permission rows (106 active), seven Configuration
modules, and no seeded business/workflow records. See
[DATABASE_READINESS_REPORT.md](../DATABASE_READINESS_REPORT.md) for exact table counts.

If PostgreSQL client access is available, use the following read-only transaction. Do not include
the database password in command history, output or chat. Substitute connection details from the
private environment without printing `.env`.

```sql
BEGIN TRANSACTION READ ONLY;
SELECT current_database(), version();
SELECT table_schema, count(*) AS table_count
FROM information_schema.tables
WHERE table_type = 'BASE TABLE'
  AND table_schema IN (
    'identity_schema', 'configuration_schema', 'ingestion_schema',
    'reconciliation_schema', 'calculation_schema', 'reporting_schema',
    'notification_schema'
  )
GROUP BY table_schema
ORDER BY table_schema;
SELECT 'users' AS area, count(*) FROM identity_schema.users;
SELECT 'banks' AS area, count(*) FROM identity_schema.banks;
SELECT 'permissions' AS area, count(*) FROM identity_schema.permissions;
SELECT 'modules' AS area, count(*) FROM configuration_schema.module_masters;
SELECT 'submissions' AS area, count(*) FROM ingestion_schema.data_submissions;
SELECT 'calculations' AS area, count(*) FROM calculation_schema.calculation_runs;
SELECT 'reconciliation runs' AS area, count(*) FROM reconciliation_schema.reconciliation_runs;
SELECT 'reports' AS area, count(*) FROM reporting_schema.regulatory_reports;
SELECT 'workflow queries' AS area, count(*) FROM reporting_schema.workflow_queries;
SELECT 'notifications' AS area, count(*) FROM notification_schema.notifications;
ROLLBACK;
```

If a table name differs, stop and inspect the deployed schema; do not make a migration or alter
records as part of Swagger testing. A read-only count can confirm persistence, not business validity.

## Evidence to collect

Record environment, timestamp, service, method/path, role persona (not password), bank code, HTTP
status, domain status/code, redacted response, correlation ID and expected-vs-actual result. Never
record tokens, passwords, private employee details or signing secrets.

