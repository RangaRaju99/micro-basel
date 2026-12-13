# Gateway Authorization Matrix

## Enforcement

`GatewayAuthorizationManager` applies method-and-path authorization using the current authenticated
authorities. `ROLE_ADMIN` is an explicit override except for report workflow stage decisions and
queries; otherwise the caller must have the mapped permission. Unmapped paths and missing
authentication are denied. Patterns using `/**` are the implemented URL families, not a claim that
every route has been independently runtime-tested.

The route matcher is first-match. More specific action mappings (upload/export, schedule,
submission, calculation approval, report/workflow lifecycle actions, and the source-system feed
lookup) precede broader family mappings. Gateway tests cover sensitive action routes and
deny-by-default behavior.

## Protected route families

| Service/API family | Method and path | Required permission |
|---|---|---|
| Auth | `POST /api/auth/logout` | `SESSION_TERMINATE` |
| Auth | `POST /api/auth/change-password` | `PASSWORD_CHANGE` |
| Users | `POST /api/users` | `USER_CREATE` |
| Users | `PUT /api/users/{userId}`, `PATCH /api/users/{userId}/activate`, `PATCH /api/users/{userId}/deactivate` | `USER_UPDATE` |
| Users | `GET /api/users`, `GET /api/users/{userId}` | `USER_READ` |
| Users | `PATCH /api/users/{userId}/unlock` | `USER_UNLOCK` |
| Users | `GET /api/users/dashboard` | `DASHBOARD_READ` |
| Roles | `POST /api/roles`, `PUT /api/roles/{roleId}`, `GET /api/roles/**`, `DELETE /api/roles/{roleId}` | `ROLE_CREATE`, `ROLE_UPDATE`, `ROLE_READ`, `ROLE_DELETE` respectively |
| User bank access | `POST` or `PUT /api/users/{userId}/banks` | `BANK_ACCESS_UPDATE` |
| User bank access | `GET /api/users/{userId}/banks` | `BANK_ACCESS_READ` |
| Banks | `GET /api/banks/**`, `POST /api/banks`, `PUT /api/banks/{bankId}` | `BANK_READ`, `BANK_CREATE`, `BANK_UPDATE` respectively |
| Password policy | `GET /api/password-policy`, `PUT /api/password-policy` | `PASSWORD_POLICY_READ`, `PASSWORD_POLICY_UPDATE` respectively |
| Password history | `GET /api/users/{userId}/password-history` | `PASSWORD_HISTORY_READ` |
| Sessions | `GET /api/sessions/**`, `PATCH /api/sessions/{sessionId}/terminate` | `SESSION_READ`, `SESSION_TERMINATE` respectively |
| Profile | `GET /api/profile`, `PUT /api/profile` | `PROFILE_READ`, `PROFILE_UPDATE` respectively |
| Code masters | `POST /api/code-masters/upload`; otherwise `POST`, `PUT`, `GET`, or `DELETE /api/code-masters/**` | `CODE_MASTER_UPLOAD`; otherwise `CODE_MASTER_CREATE`, `CODE_MASTER_UPDATE`, `CODE_MASTER_READ`, or `CODE_MASTER_DELETE` respectively |
| Modules | `POST`, `PUT`, `GET`, or `DELETE /api/modules/**` | `MODULE_CREATE`, `MODULE_UPDATE`, `MODULE_READ`, `MODULE_DELETE` respectively |
| Configurations | `POST`, `PUT`, `GET`, or `DELETE /api/configurations/**` | `CONFIGURATION_CREATE`, `CONFIGURATION_UPDATE`, `CONFIGURATION_READ`, `CONFIGURATION_DELETE` respectively |
| Lookups | `GET /api/lookups/**` | `LOOKUP_READ` |
| Audit trails | `POST /api/audit-trails/export`; otherwise `POST` or `GET /api/audit-trails/**` | `AUDIT_EXPORT`; otherwise `AUDIT_CREATE` or `AUDIT_READ` respectively |
| Source systems | `POST`, `PUT`, or `DELETE /api/source-systems/**`; `GET /api/source-systems/{sourceSystemId}/feeds`; other `GET /api/source-systems/**` | `SOURCE_SYSTEM_CREATE`, `SOURCE_SYSTEM_UPDATE`, `SOURCE_SYSTEM_DELETE`, `DATA_FEED_READ`, `SOURCE_SYSTEM_READ` respectively |
| Data feeds | `POST`, `PUT`, `GET`, or `DELETE /api/data-feeds/**` | `DATA_FEED_CREATE`, `DATA_FEED_UPDATE`, `DATA_FEED_READ`, `DATA_FEED_DELETE` respectively |
| Ingestion schedules | `POST /api/ingestion-schedules/{scheduleId}/execute`; `PATCH` pause/resume action paths; other `POST`, `PUT`, `PATCH`, or `GET /api/ingestion-schedules/**` | `SCHEDULE_EXECUTE`, `SCHEDULE_PAUSE`, `SCHEDULE_RESUME`, `INGESTION_SCHEDULE_CREATE`, `INGESTION_SCHEDULE_UPDATE`, or `INGESTION_SCHEDULE_READ` respectively |
| Schedule runs | `GET /api/ingestion-schedule-runs/**` | `INGESTION_SCHEDULE_READ` |
| Data submissions | Specific validate, reprocess, submit, retry, archive, and download actions under `/api/data-submissions/{submissionId}/...`; other `POST`, `GET`, or `DELETE /api/data-submissions/**` | `SUBMISSION_VALIDATE`, `SUBMISSION_REPROCESS`, `SUBMISSION_SUBMIT`, `SUBMISSION_RETRY`, `SUBMISSION_ARCHIVE`, `SUBMISSION_DOWNLOAD`; otherwise `DATA_SUBMISSION_CREATE`, `DATA_SUBMISSION_READ`, or `DATA_SUBMISSION_DELETE` respectively |
| Ingestion | `GET /api/ingestion/**` | `INGESTION_READ` |
| Data quality | `POST` or `PUT /api/dq/**`; `GET /api/dq/**` | `DQ_UPDATE`, `DQ_READ` respectively |
| Reconciliation | `POST` or `GET /api/reconciliation/**` | `RECONCILIATION_EXECUTE`, `RECONCILIATION_READ` respectively |
| Variance analysis | `POST` or `GET /api/variance-analysis/**` | `VARIANCE_ANALYSIS_EXECUTE`, `VARIANCE_ANALYSIS_READ` respectively |
| Exceptions | `GET` or `POST /api/exceptions/**` | `EXCEPTION_READ`, `EXCEPTION_CREATE` respectively |
| Root causes | `GET /api/root-causes/**` | `ROOT_CAUSE_READ` |
| Investigations | `POST` or `GET /api/investigations/**` | `INVESTIGATION_UPDATE`, `INVESTIGATION_READ` respectively |
| Approval cases | `POST /api/approval-cases/**` | `APPROVAL_UPDATE` |
| Calculations | `POST /api/calculations/{calculationId}/approve` or `/reject`; other `POST` or `GET /api/calculations/**` | `CALCULATION_APPROVE`; otherwise `CALCULATION_EXECUTE` or `CALCULATION_READ` respectively |
| Report requests | `POST /api/report-requests/{requestId}/cancel`; otherwise `POST /api/report-requests`, `PUT /api/report-requests/{requestId}`, or `GET /api/report-requests/**` | `REPORT_REQUEST_CANCEL`; otherwise `REPORT_REQUEST_CREATE`, `REPORT_REQUEST_UPDATE`, or `REPORT_REQUEST_READ` respectively |
| Report templates and versions | Template paths use `POST`, `PUT`, or `GET`; version paths use `POST` or `GET` | Create/update/read permissions are `REPORT_TEMPLATE_CREATE`, `REPORT_TEMPLATE_UPDATE`, and `REPORT_TEMPLATE_READ` |
| Report templates | `POST /api/report-template-copies` | `REPORT_TEMPLATE_CREATE` |
| Reports | Generate/regenerate, approve/reject, submit, export, or archive action paths; `GET /api/reports/**` | `REPORT_GENERATE`, `REPORT_APPROVE`, `REPORT_SUBMIT`, `REPORT_EXPORT`, `REPORT_ARCHIVE`; reads require `REPORT_READ` |
| Report audit | `GET /api/reports/audit` | `AUDIT_READ` |
| Supporting documents | `POST /api/reports/{reportId}/supporting-documents`; `POST`, `GET`, or `DELETE /api/supporting-documents/**` | `DOCUMENT_CREATE`, `DOCUMENT_CREATE`, `DOCUMENT_READ`, `DOCUMENT_DELETE` respectively |
| Reporting dashboard | `GET /api/reporting/dashboard` | `REPORT_READ` |
| Workflows and stages | `POST /api/workflows`; assign/reassign; approve/reject; `GET /api/workflows/**` or `/api/workflow-stage-masters/**` | `WORKFLOW_CREATE`, `WORKFLOW_ASSIGN`, one of the five `REPORT_*` stage permissions, or `WORKFLOW_READ` respectively; Reporting verifies the exact stage role and permission |
| Reporting workflow queries | `POST /api/workflows/{workflowId}/queries` and query accept/reopen; query assign/resolve; delegated response; query/history reads | `REPORT_REGULATORY_REVIEW`; `QUERY_UPDATE`; one of the approved delegated correction permissions; `WORKFLOW_READ` for GET routes. Reporting adds exact-role and workflow-state checks. `ROLE_ADMIN` cannot bypass these checks |
| Legacy query API | `POST` or `PUT`, `GET`, or `DELETE /api/queries/**` | `QUERY_UPDATE`, `QUERY_READ`, `QUERY_DELETE` respectively |

## Public and operational routes

Public authentication endpoints and approved health, Swagger, and CORS routes are configured
separately in `SecurityConfig`; they do not get an entry in this protected-operation matcher.
Internal session validation and audit-receiver routes are not public Gateway business APIs.

## Verification boundary

The matrix reflects the current source matcher; it does not claim each protected route was
exercised live. The current local database has 83 application tables, the workflow schema and all
108 permission rows (106 active). The approved development users, banks and role mappings are
provisioned. Runtime verification covered health/readiness, Eureka registration, Gateway Swagger,
all seven proxied OpenAPI documents, authentication, permission denials, bank scope, refresh
rotation and logout. Business workflow execution remains blocked by missing approved business
inputs and external providers. `POST /api/notifications/send` is present in OpenAPI but has no
Gateway permission mapping and is denied by default.
