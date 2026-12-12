# RBAC Permission Matrix

## Authorization model

- `identity_schema.permissions` is the canonical permission catalog. The source scripts define
  103 permission codes; the additive RBAC migration deactivates the two legacy broad codes
  `REPORT_UPDATE` and `WORKFLOW_UPDATE`, leaving 101 active codes.
- `identity_schema.role_permissions` grants permissions to roles; `identity_schema.user_roles`
  assigns roles to users.
- The Gateway applies deny-by-default URL authorization using the operation permission. Business
  services verify the signed trusted request and apply their own method-level authorization.
- `ROLE_ADMIN` is an explicit Gateway override. The development seeder's `Super Admin` role is a
  separate role name and is granted all active permission codes when newly created; do not assume
  it maps to `ROLE_ADMIN`.
- Bank access is separately scoped. A permission does not itself grant access to every bank.

## Permission catalog

These are the current codes seeded by `database/identity/03-initial-data.sql`. Their presence in
the catalog does not authorize any role or user to use them.

| Area | Permission codes |
|---|---|
| Identity and access | `USER_CREATE`, `USER_UPDATE`, `USER_READ`, `USER_UNLOCK`, `ROLE_CREATE`, `ROLE_UPDATE`, `ROLE_READ`, `ROLE_DELETE`, `BANK_CREATE`, `BANK_UPDATE`, `BANK_READ`, `BANK_ACCESS_READ`, `BANK_ACCESS_UPDATE`, `PASSWORD_POLICY_READ`, `PASSWORD_POLICY_UPDATE`, `PASSWORD_HISTORY_READ`, `SESSION_READ`, `SESSION_TERMINATE`, `DASHBOARD_READ`, `PASSWORD_CHANGE`, `PROFILE_READ`, `PROFILE_UPDATE` |
| Configuration and audit | `CODE_MASTER_CREATE`, `CODE_MASTER_UPDATE`, `CODE_MASTER_READ`, `CODE_MASTER_DELETE`, `CODE_MASTER_UPLOAD`, `MODULE_CREATE`, `MODULE_UPDATE`, `MODULE_READ`, `MODULE_DELETE`, `CONFIGURATION_CREATE`, `CONFIGURATION_UPDATE`, `CONFIGURATION_READ`, `CONFIGURATION_DELETE`, `LOOKUP_READ`, `AUDIT_CREATE`, `AUDIT_READ`, `AUDIT_EXPORT` |
| Ingestion and data quality | `SOURCE_SYSTEM_CREATE`, `SOURCE_SYSTEM_UPDATE`, `SOURCE_SYSTEM_READ`, `SOURCE_SYSTEM_DELETE`, `DATA_FEED_CREATE`, `DATA_FEED_UPDATE`, `DATA_FEED_READ`, `DATA_FEED_DELETE`, `INGESTION_SCHEDULE_CREATE`, `INGESTION_SCHEDULE_UPDATE`, `INGESTION_SCHEDULE_READ`, `SCHEDULE_EXECUTE`, `SCHEDULE_PAUSE`, `SCHEDULE_RESUME`, `DATA_SUBMISSION_CREATE`, `DATA_SUBMISSION_READ`, `DATA_SUBMISSION_DELETE`, `SUBMISSION_ARCHIVE`, `SUBMISSION_DOWNLOAD`, `SUBMISSION_REPROCESS`, `SUBMISSION_RETRY`, `SUBMISSION_SUBMIT`, `SUBMISSION_VALIDATE`, `INGESTION_READ`, `DQ_UPDATE`, `DQ_READ` |
| Reconciliation | `RECONCILIATION_EXECUTE`, `RECONCILIATION_READ`, `VARIANCE_ANALYSIS_EXECUTE`, `VARIANCE_ANALYSIS_READ`, `EXCEPTION_CREATE`, `EXCEPTION_READ`, `ROOT_CAUSE_READ`, `INVESTIGATION_UPDATE`, `INVESTIGATION_READ`, `APPROVAL_UPDATE` |
| Calculation | `CALCULATION_EXECUTE`, `CALCULATION_APPROVE`, `CALCULATION_READ` |
| Reporting | `REPORT_REQUEST_CREATE`, `REPORT_REQUEST_UPDATE`, `REPORT_REQUEST_CANCEL`, `REPORT_REQUEST_READ`, `REPORT_TEMPLATE_CREATE`, `REPORT_TEMPLATE_UPDATE`, `REPORT_TEMPLATE_READ`, `REPORT_GENERATE`, `REPORT_APPROVE`, `REPORT_SUBMIT`, `REPORT_EXPORT`, `REPORT_ARCHIVE`, `REPORT_READ`, `DOCUMENT_CREATE`, `DOCUMENT_READ`, `DOCUMENT_DELETE`, `WORKFLOW_CREATE`, `WORKFLOW_ASSIGN`, `WORKFLOW_APPROVE`, `WORKFLOW_READ` |
| Notification and queries | `QUERY_UPDATE`, `QUERY_READ`, `QUERY_DELETE` |

`REPORT_UPDATE` and `WORKFLOW_UPDATE` remain as inactive legacy codes for migration compatibility;
they are not accepted by Gateway or Reporting authorization. The permission catalog is not a
role-permission approval. Do not assign access based only on role names or example personas.
The local database migration has been applied and verified; it created ten new permission rows,
marked both legacy broad codes inactive, and created no role grants.

## Development employee role mappings

The optional local seeder defines these employee personas. No approved non-Super-Admin
role-permission mappings are present in the repository; each must be supplied and approved
privately before enabling the seeder.

| Employee ID | Role | Mapping state |
|---|---|---|
| `EMP1001` | `Super Admin` | Explicitly approve elevated access; receives all active permissions if newly created |
| `EMP1002` | `Regulatory Admin` | Pending approved permission codes |
| `EMP1003` | `Data Operations Analyst` | Pending approved permission codes |
| `EMP1004` | `Data Quality Analyst` | Pending approved permission codes |
| `EMP1005` | `Regulatory Reporting Analyst` | Pending approved permission codes |
| `EMP1006` | `Risk Analyst` | Pending approved permission codes |
| `EMP1007` | `Finance Approver` | Pending approved permission codes |
| `EMP1008` | `Compliance Officer` | Pending approved permission codes |
| `EMP1009` | `Senior Manager` | Pending approved permission codes |
| `EMP1010` | `Auditor` | Pending approved permission codes |
| `EMP1011` | `Regulatory Reviewer` | Pending approved permission codes |

The database's initial `ADMIN`, `OPERATOR`, `ANALYST`, `REPORT_VIEWER`, and `AUDITOR` roles are
reference roles only; the seed script does not create role-permission mappings for them.

For any existing role, the seeder fails closed unless its active permission set exactly matches
the supplied approved mapping. It does not repair or broaden an existing role. Super Admin's
existing mapping must contain every active permission.

## Unapproved least-privilege proposal

The following is a review proposal based on the responsibilities in the supplied business-process
reference and the existing permission catalog. It is **not approved access data** and must not be
copied into `.env` or used to seed accounts until an access owner approves it.

```json
{
  "Regulatory Admin": [
    "CODE_MASTER_CREATE", "CODE_MASTER_UPDATE", "CODE_MASTER_READ",
    "REPORT_TEMPLATE_CREATE", "REPORT_TEMPLATE_UPDATE", "REPORT_TEMPLATE_READ"
  ],
  "Data Operations Analyst": [
    "SOURCE_SYSTEM_CREATE", "SOURCE_SYSTEM_UPDATE", "SOURCE_SYSTEM_READ",
    "DATA_FEED_CREATE", "DATA_FEED_UPDATE", "DATA_FEED_READ",
    "INGESTION_SCHEDULE_READ", "SCHEDULE_EXECUTE",
    "DATA_SUBMISSION_CREATE", "DATA_SUBMISSION_READ", "INGESTION_READ",
    "SUBMISSION_SUBMIT", "SUBMISSION_VALIDATE", "SUBMISSION_RETRY", "SUBMISSION_REPROCESS"
  ],
  "Data Quality Analyst": [
    "DQ_UPDATE", "DQ_READ", "RECONCILIATION_EXECUTE", "RECONCILIATION_READ",
    "VARIANCE_ANALYSIS_EXECUTE", "VARIANCE_ANALYSIS_READ", "EXCEPTION_CREATE",
    "EXCEPTION_READ", "ROOT_CAUSE_READ", "INVESTIGATION_UPDATE", "INVESTIGATION_READ"
  ],
  "Regulatory Reporting Analyst": [
    "REPORT_REQUEST_CREATE", "REPORT_REQUEST_UPDATE", "REPORT_REQUEST_READ",
    "REPORT_TEMPLATE_READ", "REPORT_READ", "DOCUMENT_CREATE", "DOCUMENT_READ",
    "WORKFLOW_READ"
  ],
  "Risk Analyst": [
    "CALCULATION_EXECUTE", "CALCULATION_READ", "DQ_READ", "RECONCILIATION_READ",
    "VARIANCE_ANALYSIS_READ", "REPORT_READ", "WORKFLOW_READ"
  ],
  "Finance Approver": [
    "CALCULATION_READ", "CALCULATION_APPROVE", "REPORT_READ"
  ],
  "Compliance Officer": [
    "AUDIT_READ", "REPORT_READ", "DOCUMENT_READ", "QUERY_READ",
    "WORKFLOW_READ"
  ],
  "Senior Manager": [
    "REPORT_READ", "DOCUMENT_READ", "QUERY_READ", "QUERY_UPDATE", "WORKFLOW_READ"
  ],
  "Auditor": [
    "AUDIT_READ", "REPORT_READ", "DOCUMENT_READ", "QUERY_READ", "CALCULATION_READ",
    "RECONCILIATION_READ", "DQ_READ", "WORKFLOW_READ"
  ],
  "Regulatory Reviewer": [
    "REPORT_READ", "DOCUMENT_READ", "QUERY_READ", "QUERY_UPDATE",
    "WORKFLOW_READ"
  ]
}
```

The API and service authorization boundaries now distinguish calculation execution from approval,
and report generation, approval, submission, export, and archival. Workflow creation, assignment,
and approval are also separate. Request cancellation has its own permission. The initial role
proposal intentionally does not assign the new reporting/workflow stage permissions because the
source references disagree on approval ordering. Confirm exact role-stage mappings with the access
owner before provisioning. No employee, bank, or role mapping has been seeded.

## Approval and verification

Before provisioning:

1. Approve or revise each persona's exact permission list, including assignments for the separated
   report and workflow stage permissions.
2. Approve each employee's email and active bank-code scope with the access owner.
3. Confirm every code exists and is active in the database.
4. Keep `DEVELOPMENT_USER_SEED_ENABLED=false` until employee email, bank-code, and role-permission
   mappings are approved and the database is ready.
5. Verify a non-admin user is denied an unassigned operation and a user with the exact permission
   is allowed through both Gateway and downstream method security.
6. Re-approve role mappings when permissions or responsibilities change.
