# Database Data Dictionary

## Identity schema

| Table | Purpose | Key columns | Constraints/indexes |
|---|---|---|---|
| users | Authenticated users | username, email, password_hash, status | unique username/email; status check; status index |
| roles | Application roles | name, status | unique name |
| permissions | Permission codes | code | unique code |
| role_permissions | Role-permission mapping | role_id, permission_id | composite primary key |
| user_roles | User-role mapping | user_id, role_id | composite primary key |
| banks | Bank master | code, name, country | unique code; status check |
| user_bank_access | Authorized bank mappings | user_id, bank_id | unique pair; bank index |
| user_sessions | Session lifecycle | session_id, user_id, expires_at, status | unique session; user/status and expiry indexes |
| refresh_tokens | Rotating refresh token hashes | token_hash, session_id, user_id | unique hash; user index |
| password_policies | Password and lockout policy | minimum_length, expiry_days, lockout_attempts | policy consistency check |
| password_history | Encoded password history | user_id, password_hash, changed_at | user/date index |
| password_reset_tokens | Hashed reset tokens | token_hash, user_id, expires_at | unique hash; user/expiry index |
| user_profiles | User profile fields | user_id, display_name | unique user |
| audit_outbox | Pending identity audit events | event_id, action, entity_name, trace_id | unique event ID; pending/status index |

## Configuration schema

| Table | Purpose | Key columns |
|---|---|---|
| code_masters | Reference codes | code_type, code_value, status |
| module_masters | Module registry | code, name, status |
| system_configurations | Runtime configuration | config_key, config_value, module_id |
| configuration_history | Configuration changes | configuration_id, old_value, new_value |
| audit_trails | Append-only audit events | event_id, actor_user_id, module, entity_name, entity_id |

## Ingestion schema

`source_systems`, `data_feeds`, `ingestion_schedules`, `ingestion_schedule_runs`,
`data_submissions`, and `submission_errors` store source metadata, scheduling, file metadata,
processing state, retry counters, malware scan status, and sanitized errors.

## Calculation schema

`calculation_runs`, `calculation_results`, `rwa_results`, `capital_results`,
`liquidity_results`, `leverage_results`, `calculation_history`, `calculation_approvals`,
and `calculation_snapshots` store reproducible calculation inputs/results, approvals, locking,
history, and immutable snapshot references. Financial fields use `NUMERIC(38,12)` or
`NUMERIC(20,8)` and map to `BigDecimal`.

## Reconciliation schema

The schema stores DQ files, validation rules/runs/results/issues, reconciliation and variance
records, exception/root-cause categories, investigations, findings, and approval cases.
Financial comparisons use `NUMERIC(38,12)`.

## Reporting schema

The schema stores report requests, templates and versions, reports, supporting document metadata,
workflow instances/stages/assignments, and approval history. Cross-service calculation references
are scalar IDs only.

## Notification schema

The schema stores regulatory queries, assignment history, responses, clarifications, attachments,
status history, and database-backed notifications.

## Entity relationship overview

```mermaid
erDiagram
  USERS ||--o{ USER_SESSIONS : has
  USERS ||--o{ USER_BANK_ACCESS : authorized
  USERS ||--o{ PASSWORD_HISTORY : has
  DATA_FEEDS ||--o{ INGESTION_SCHEDULES : scheduled
  DATA_SUBMISSIONS ||--o{ SUBMISSION_ERRORS : has
  CALCULATION_RUNS ||--o{ CALCULATION_RESULTS : produces
  VALIDATION_RUNS ||--o{ VALIDATION_RESULTS : produces
  RECONCILIATION_RUNS ||--o{ RECONCILIATION_RESULTS : produces
  REPORT_REQUESTS ||--o{ REGULATORY_REPORTS : generates
  WORKFLOW_INSTANCES ||--o{ WORKFLOW_STAGES : contains
  REGULATORY_QUERIES ||--o{ QUERY_RESPONSES : receives
```
