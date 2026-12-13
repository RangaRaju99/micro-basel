# RBAC Permission Matrix

## Authorization model

- `identity_schema.permissions` is the canonical permission catalog. The current source scripts
  define 108 permission codes; the RBAC migration deactivates the two legacy broad codes
  `REPORT_UPDATE` and `WORKFLOW_UPDATE`, leaving 106 active codes.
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
| Reporting | `REPORT_REQUEST_CREATE`, `REPORT_REQUEST_UPDATE`, `REPORT_REQUEST_CANCEL`, `REPORT_REQUEST_READ`, `REPORT_TEMPLATE_CREATE`, `REPORT_TEMPLATE_UPDATE`, `REPORT_TEMPLATE_READ`, `REPORT_GENERATE`, `REPORT_APPROVE`, `REPORT_RISK_REVIEW`, `REPORT_FINANCE_REVIEW`, `REPORT_COMPLIANCE_APPROVE`, `REPORT_MANAGEMENT_APPROVE`, `REPORT_REGULATORY_REVIEW`, `REPORT_SUBMIT`, `REPORT_EXPORT`, `REPORT_ARCHIVE`, `REPORT_READ`, `DOCUMENT_CREATE`, `DOCUMENT_READ`, `DOCUMENT_DELETE`, `WORKFLOW_CREATE`, `WORKFLOW_ASSIGN`, `WORKFLOW_APPROVE`, `WORKFLOW_READ` |
| Notification and queries | `QUERY_UPDATE`, `QUERY_READ`, `QUERY_DELETE` |

`REPORT_UPDATE` and `WORKFLOW_UPDATE` remain as inactive legacy codes for migration compatibility;
they are not accepted by Gateway or Reporting authorization. The permission catalog is not a
role-permission approval. Do not assign access based only on role names or example personas.
The verified local database contains 108 permission rows (106 active) and 83 application tables;
The five report-stage permissions and the Reporting workflow schema are applied. It also contains
16 active roles, 11 active development users, two active banks, 11 user-role links, 14 bank-access
links and 235 role-permission links. Do not rerun migrations or provisioning against this database.

## Development employee role mappings

The [development access proposal](proposals/development-access-proposal.json) records the
owner-approved local-development identities, synthetic `.invalid` emails, bank scopes and
least-privilege role mappings. Those mappings have been provisioned and runtime-verified in the
current local database. No passwords or tokens are included here.

| Employee ID | Role | Mapping state |
|---|---|---|
| `EMP1001` | `Super Admin` | Approved for implementation; all active permissions, subject to resource and workflow controls |
| `EMP1002` | `Regulatory Admin` | Approved for implementation; see proposal |
| `EMP1003` | `Data Operations Analyst` | Approved for implementation; see proposal |
| `EMP1004` | `Data Quality Analyst` | Approved for implementation; see proposal |
| `EMP1005` | `Regulatory Reporting Analyst` | Approved for implementation; see proposal |
| `EMP1006` | `Risk Analyst` | Approved for implementation; see proposal |
| `EMP1007` | `Finance Approver` | Approved for implementation; see proposal |
| `EMP1008` | `Compliance Officer` | Approved for implementation; see proposal |
| `EMP1009` | `Senior Manager` | Approved for implementation; see proposal |
| `EMP1010` | `Auditor` | Approved for implementation; see proposal |
| `EMP1011` | `Regulatory Reviewer` | Approved for implementation; see proposal |

The database also has its original `ADMIN`, `OPERATOR`, `ANALYST`, `REPORT_VIEWER`, and `AUDITOR`
roles. They are separate from the eleven provisioned employee personas.

For any existing role, the seeder fails closed unless its active permission set exactly matches
the supplied approved mapping. It does not repair or broaden an existing role. Super Admin's
existing mapping must contain every active permission.

## Approved implementation workflow

The approved sequence is Risk → Finance → an internal gate satisfied by both reviews → Compliance
→ Management authorization → internal submission by a separate Regulatory Reporting Analyst →
independent post-submission Regulatory Review. The five stage permissions are enforced by Gateway
and Reporting. Super Admin and `ROLE_ADMIN` cannot bypass the required stage role, bank/resource
checks, maker-checker, or independent-approver rules. The Senior Manager coordinates queries and
may delegate corrections only to the approved operational roles. A changed report starts a new
version at Risk; unchanged clarifications preserve completed approvals. External filing remains
blocked until an approved provider exists.

Reporting workflow query reads are authorized at the Gateway by `WORKFLOW_READ`; Reporting also
checks the exact business role, stage, report version and query state. Notification's
`/api/queries/**` endpoints are a separate API family.

## Approval and verification

For future environments:

1. Verify the migration/schema state before provisioning; do not rerun the already-applied local
   migrations.
2. Keep seed and migration actions separately authorized and use a private, policy-compliant
   development password.
3. Verify that a non-admin user is denied an unassigned operation and that an authorized user
   passes both Gateway and downstream method security.
4. Re-approve role mappings when permissions or responsibilities change.
