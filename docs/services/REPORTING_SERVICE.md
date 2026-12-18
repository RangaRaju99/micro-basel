# Regulatory Reporting & Workflow Service

**Module owners:** Sohail, Yuvan, Raju, Lakshmi.

The Reporting Service manages report requests, templates, regulatory reports,
supporting documents, and versioned review workflows in `reporting_schema`.

**Responsibilities:**

- Generates and manages regulatory-report records and supporting documents.
- Coordinates workflow assignments, approvals, queries, and history.
- Preserves report versions and audit metadata through Flyway migrations.
- Uses trusted identity, permissions, and bank scope for report operations.

See the [ownership matrix](../project/TEAM_OWNERSHIP.md),
[database guide](../database/DATABASE_SETUP.md), and
[database/startup runbook](../runbooks/DEVELOPMENT_DATABASE_AND_STARTUP.md).
