# Reporting Service API Matrix

All 41 routes are mapped to four module-specific controllers and `ReportServiceImpl`.

## Status summary

- Routes 6.1–6.5: report request management.
- Routes 6.6–6.11: templates and immutable historical version records.
- Routes 6.12–6.21: report generation, lifecycle, approvals, submission tracking and export/download.
- Routes 6.22–6.25: supporting-document metadata and fail-safe download/delete behavior.
- Routes 6.26–6.35: database-backed workflow, assignment, reassignment and stage approval.
- Routes 6.36–6.41: dashboards, submission status, audit history, template copy and archival.

External filing, real PDF/Excel/binary files and malware verification are explicitly blocked rather than simulated.
