# 08 — Reporting workflow and queries

## Report generation gate

Report generation requires an approved Calculation snapshot handoff, an approved template version
with real content, and a configured renderer. These dependencies are unavailable. Current source
creates a fail-closed `BLOCKED` report; it must not claim to have generated a report, file, PDF,
spreadsheet or usable calculation snapshot.

No report, report request, workflow, stage, assignment or query fixtures are seeded. A report ID or
workflow ID must come from an approved API response; do not invent one.

## Approved internal stage order

1. Risk review
2. Finance review
3. Internal gate satisfied automatically after both Risk and Finance
4. Compliance approval
5. Management authorization
6. Internal submission by a Regulatory Reporting Analyst, distinct from the Management approver
7. Independent post-submission Regulatory Review

Stage permissions and maker-checker restrictions apply. Direct report approval is disabled in
favor of the assigned workflow stage. A changed report version starts a new review sequence.
External regulator filing remains unavailable.

## Workflow query API versus Notification query API

- `POST/GET /api/workflows/{workflowId}/queries...` is the Reporting workflow-query API. It uses
  `reporting_schema.workflow_queries` and its history tables and is tied to a workflow.
- `/api/queries/**` is a separate Notification-owned query API backed by Notification tables.
  It is not the same query record or workflow.
- The eight workflow-query operations are present in current OpenAPI. Additional live routes are
  listed separately in the [complete API reference](05-COMPLETE-API-TESTING-REFERENCE.md).
- Individual assignment/delegation and correction handoff are blocked pending an approved
  Identity employee-eligibility contract. Do not supply arbitrary user IDs or bypass eligibility.
- Resolved queries require independent reviewer acceptance; open queries prevent stage approval.

## Test boundaries

Use read-only workflow/dashboard/history operations only if real approved workflow data exists.
Creating a workflow, raising/responding/resolving/reopening/assigning a query, approving/rejecting
a stage, submitting or archiving a report are state changes. Do not execute them without explicit
test authorization and a valid workflow produced through the approved prerequisite path.

