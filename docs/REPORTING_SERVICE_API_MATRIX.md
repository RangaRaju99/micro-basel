# Reporting Service API Matrix

The 41 route positions below are the historical inventory. Current live OpenAPI publishes 49
Reporting operations: 37 historical method/path pairs remain live, four historical paths are
absent, and 12 operations are live-only. See the
[current inventory reconciliation](OPENAPI_242_CONTRACT_MATRIX.md) and
[complete live API reference](swagger-testing/05-COMPLETE-API-TESTING-REFERENCE.md).

The 12 live-only operations comprise eight workflow-query operations, `POST /api/report-template-copies`,
`GET /api/workflows/{workflowId}/approval-history`, `GET /api/reports/audit`, and
`GET /api/reporting/dashboard`. Four historical paths are no longer in live OpenAPI; do not use
the route positions below as a current request catalog.

## Status summary

- Routes 6.1–6.5: report request management.
- Routes 6.6–6.11: templates and immutable historical version records.
- Routes 6.12–6.21: report generation, lifecycle, approvals, submission tracking and export/download.
- Routes 6.22–6.25: supporting-document metadata and fail-safe download/delete behavior.
- Routes 6.26–6.35: database-backed workflow, assignment, reassignment and stage approval.
- Routes 6.36–6.41: dashboards, submission status, audit history, template copy and archival.

External filing, real PDF/Excel/binary files and malware verification are explicitly blocked rather than simulated.
