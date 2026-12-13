# Database Readiness Report

## Current local state

Read-only verification was completed on 2026-12-13 against the configured local `baseltrack`
PostgreSQL database. The approved Phase 22 changes have been applied; the database is not blocked
on `psql` availability or migration approval.

| Check | Verified result |
|---|---|
| Database | Local `baseltrack`; PostgreSQL 18.1 |
| Schemas | Seven BaselTrack service schemas |
| Application tables | 83 |
| Reporting workflow migration | Applied; three workflow query/history tables and required provenance columns present |
| Report-stage permission migration | Applied; 108 permission rows, 106 active |
| Roles and password policy | 16 active roles; one password policy |
| Provisioned development access | 2 banks, 11 users, 11 user-role links, 14 bank-access links, 235 role-permission links |
| Code masters | 0; no project-approved code-value fixture set was found |
| Configuration modules | 7 |
| Business/workflow fixtures | None; all calculation, ingestion, reconciliation, reporting, notification, and workflow tables are empty |
| Backup | `C:\Users\hp\AppData\Local\BaselTrack\Backups\Phase22-20261212T224721Z\baseltrack_before_phase22_migrations_20261212T224721Z.dump`, verified custom-format archive; SHA-256 `6010EE817B125F41D6FC002887CEAF25097899E976CE078CA4A8997C53562241` |
| `.env` | Preserved; values were not printed or added to source |

`psql` was found at `C:\Program Files\PostgreSQL\18\bin\psql.exe`. The table-population
snapshot ran inside `BEGIN TRANSACTION READ ONLY` and ended with `ROLLBACK`. The exact row counts
for all 83 application tables are:

```text
calculation_schema.calculation_approvals|0
calculation_schema.calculation_batch_modules|0
calculation_schema.calculation_batches|0
calculation_schema.calculation_history|0
calculation_schema.calculation_results|0
calculation_schema.calculation_runs|0
calculation_schema.calculation_snapshots|0
calculation_schema.capital_results|0
calculation_schema.leverage_results|0
calculation_schema.liquidity_results|0
calculation_schema.regulatory_records|0
calculation_schema.rwa_results|0
configuration_schema.audit_trails|0
configuration_schema.code_masters|0
configuration_schema.configuration_history|0
configuration_schema.configuration_records|0
configuration_schema.module_masters|7
configuration_schema.regulatory_records|0
configuration_schema.system_configurations|0
identity_schema.audit_outbox|38
identity_schema.banks|2
identity_schema.identity_records|0
identity_schema.logins|0
identity_schema.password_history|0
identity_schema.password_policies|1
identity_schema.password_reset_tokens|0
identity_schema.permissions|108
identity_schema.refresh_tokens|21
identity_schema.regulatory_records|0
identity_schema.role_permissions|235
identity_schema.roles|16
identity_schema.user_bank_access|14
identity_schema.user_profiles|0
identity_schema.user_roles|11
identity_schema.user_sessions|18
identity_schema.users|11
ingestion_schema.data_feeds|0
ingestion_schema.data_submissions|0
ingestion_schema.ingestion_records|0
ingestion_schema.ingestion_schedule_runs|0
ingestion_schema.ingestion_schedules|0
ingestion_schema.regulatory_records|0
ingestion_schema.source_systems|0
ingestion_schema.submission_errors|0
notification_schema.notification_records|0
notification_schema.notifications|0
notification_schema.query_assignments|0
notification_schema.query_attachments|0
notification_schema.query_clarifications|0
notification_schema.query_responses|0
notification_schema.query_status_history|0
notification_schema.regulatory_queries|0
notification_schema.regulatory_records|0
reconciliation_schema.approval_cases|0
reconciliation_schema.business_exception_records|0
reconciliation_schema.data_quality_files|0
reconciliation_schema.exception_categories|0
reconciliation_schema.investigation_cases|0
reconciliation_schema.investigation_findings|0
reconciliation_schema.reconciliation_records|0
reconciliation_schema.reconciliation_results|0
reconciliation_schema.reconciliation_runs|0
reconciliation_schema.regulatory_records|0
reconciliation_schema.root_cause_categories|0
reconciliation_schema.validation_issues|0
reconciliation_schema.validation_results|0
reconciliation_schema.validation_rules|0
reconciliation_schema.validation_runs|0
reconciliation_schema.variance_analysis|0
reporting_schema.regulatory_records|0
reporting_schema.regulatory_reports|0
reporting_schema.report_records|0
reporting_schema.report_requests|0
reporting_schema.report_template_versions|0
reporting_schema.report_templates|0
reporting_schema.supporting_documents|0
reporting_schema.workflow_approval_history|0
reporting_schema.workflow_assignment_history|0
reporting_schema.workflow_assignments|0
reporting_schema.workflow_instances|0
reporting_schema.workflow_queries|0
reporting_schema.workflow_query_history|0
reporting_schema.workflow_stages|0
```

## Reference-data decision

The mandatory project-defined reference data is present: the password policy, role and permission
catalogs, and seven Configuration modules. The reviewed SQL/entity/API sources define the Code
Master structure and lifecycle but do not define a supported list of code types or values. No
Code Master rows or business fixtures were invented. Additional reference values require an
approved source specification; business data must come from an authorized fixture or real workflow.

## Runtime verification

Identity and Gateway were rebuilt from source and restarted individually after graceful shutdown.
All nine health endpoints are `UP`; Eureka returns HTTP 200 with all eight application services
registered `UP`. Gateway Swagger UI, its own API document, and all seven proxied service API
documents return HTTP 200.

Authentication checks passed for all 11 approved development employees: login, exact role and
permission assignments, bank scope, profile access, and logout. The Data Operations Analyst was
denied user-list access with HTTP 403. Refresh-token rotation passed; replaying the old token now
rejects the replacement token family and revokes the associated session. Invalid and expired JWTs
were rejected; logout invalidated subsequent profile access.

## Remaining boundaries

- The Reporting-to-Calculation snapshot and Reporting-to-Identity eligibility contracts remain
  unapproved/unimplemented. Report generation and explicit individual assignment therefore remain
  fail-closed; empty business/workflow tables are expected.
- Coverage remains below the project thresholds (see the current Phase 22 report). This did not
  block the explicitly approved local migration and access provisioning.
- The configured local PostgreSQL `postgres` superuser is a development-only privilege risk; do
  not use it as a production service identity.
- The startup and read-only inspection tools are documented in [scripts/README.md](../scripts/README.md).
- See the [Phase 22 implementation report](PHASE_22_IMPLEMENTATION_REPORT.md) and
  [runtime approval packet](proposals/phase22-runtime-approval-packet.md) for execution evidence.
