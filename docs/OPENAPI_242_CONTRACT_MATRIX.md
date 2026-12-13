# Historical API Inventory vs Live OpenAPI

The original API traceability inventory contains 242 route positions. A fresh comparison with the
seven live Gateway OpenAPI documents found **250 current operations**. The historical 242 count is
not the current live operation count.

| Service | Historical positions | Historical paths still live | Historical paths absent | Live-only paths | Current live operations |
|---|---:|---:|---:|---:|---:|
| Identity | 35 | 35 | 0 | 0 | 35 |
| Configuration | 30 | 30 | 0 | 0 | 30 |
| Ingestion | 35 | 35 | 0 | 0 | 35 |
| Reconciliation | 38 | 38 | 0 | 0 | 38 |
| Calculation | 31 | 31 | 0 | 0 | 31 |
| Reporting | 41 | 37 | 4 | 12 | 49 |
| Notification | 32 | 30 | 2 | 2 | 32 |
| **Total** | **242** | **236** | **6** | **14** | **250** |

The 14 live-only operations are the eight Reporting workflow-query operations, four other
Reporting operations, and two Notification operations:

| Service | Live-only operation |
|---|---|
| Reporting | `GET /api/workflows/{workflowId}/queries` |
| Reporting | `POST /api/workflows/{workflowId}/queries` |
| Reporting | `POST /api/workflows/{workflowId}/queries/{queryId}/responses` |
| Reporting | `POST /api/workflows/{workflowId}/queries/{queryId}/resolve` |
| Reporting | `POST /api/workflows/{workflowId}/queries/{queryId}/reopen` |
| Reporting | `POST /api/workflows/{workflowId}/queries/{queryId}/assign` |
| Reporting | `POST /api/workflows/{workflowId}/queries/{queryId}/accept` |
| Reporting | `GET /api/workflows/{workflowId}/queries/{queryId}/history` |
| Reporting | `POST /api/report-template-copies` |
| Reporting | `GET /api/workflows/{workflowId}/approval-history` |
| Reporting | `GET /api/reports/audit` |
| Reporting | `GET /api/reporting/dashboard` |
| Notification | `POST /api/notifications/send` |
| Notification | `GET /api/queries/aging` |

Six historical positions are not present in the current live OpenAPI documents:

| Historical ID | Method and path |
|---|---|
| `REPORTING-34` | `GET /api/workflows/{workflowId}/approvals` |
| `REPORTING-36` | `GET /api/reports/dashboard` |
| `REPORTING-39` | `GET /api/reports/{reportId}/audit-history` |
| `REPORTING-40` | `POST /api/report-templates/{templateId}/copy` |
| `NOTIFICATION-31` | `POST /api/queries/{queryId}/notify` |
| `NOTIFICATION-32` | `GET /api/queries/aging-report` |

Do not call those six paths as current routes based on the historical inventory. Use the
[complete current API reference](swagger-testing/05-COMPLETE-API-TESTING-REFERENCE.md), which was
generated from the live OpenAPI documents and compared with the historical API IDs.

## Verification boundary

OpenAPI presence confirms that a route is documented, not that its business behavior is
operationally complete. The reference reports current Gateway permission matching and identifies
known fail-closed integrations. Some OpenAPI operations expose internal identity headers as
parameters; these are Gateway-generated trusted headers and must not be sent by Swagger callers.
