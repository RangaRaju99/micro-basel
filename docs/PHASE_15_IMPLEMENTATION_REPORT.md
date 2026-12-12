# Phase 15 Implementation Report

## API completion

All 32 Notification Service route positions are mapped.

| Module | Expected | Implemented | Partial | Blocked |
|---|---:|---:|---:|---:|
| Query management | 4 | 4 | 0 | 0 |
| Assignment and acceptance | 4 | 4 | 1 | 0 |
| Responses and clarifications | 4 | 4 | 0 | 0 |
| Query lifecycle | 6 | 6 | 1 | 0 |
| Attachments | 3 | 1 | 1 | 1 |
| Dashboards, lists and metrics | 6 | 6 | 0 | 0 |
| Bulk assignment, search and export | 3 | 3 | 1 | 0 |
| Notifications and aging | 2 | 2 | 1 | 0 |
| Total | 32 | 30 | 5 | 1 |

The implemented and partial counts overlap in reporting tables when a route has both local and unavailable behavior. The strict reconciliation below counts routes mutually exclusively.

## Functional status

- Persistent query CRUD, assignment, lifecycle history, responses and clarifications.
- Bank-scoped query retrieval and assignment-specific actor restrictions.
- In-application notification persistence.
- CSV query export and due-date aging metrics.
- Quarantine-only attachments; binary download is blocked.
- External email/SMS/push delivery is not implemented.
- Approved SLA, escalation hierarchy and aging thresholds remain unavailable.
- Live Reporting, Identity and Configuration integrations remain blocked.
- A daily overdue-reminder scheduler persists database notifications.

## Verification

| Metric | Phase 14 baseline | Phase 15 actual |
|---|---:|---:|
| Backend tests passed | 2,300 | 2,302 |
| Failures | 0 | 0 |
| Errors | 0 | 0 |
| Skipped | 0 | 0 |
| Aggregate instruction coverage | 14.55% | 13.86% |
| Aggregate line coverage | 23.78% | 23.21% |
| Aggregate branch coverage | 13.47% | 12.43% |
| Notification Service tests | existing baseline 296 | 298 |
| Notification instruction coverage | not available | 7% |
| Notification line coverage | not available | 11% |
| Notification branch coverage | not available | 3% |
| Maven clean verify | passed | passed |

The 80% line and 70% branch new-domain gate was not met. Remaining critical gaps are repository-backed service tests, real attachment storage/malware verification, live Feign integrations and end-to-end security.

## 242-API reconciliation

| Service | Expected | Mapped | Implemented | Partial | Blocked | Missing/Incorrect |
|---|---:|---:|---:|---:|---:|---:|
| Identity | 35 | 35 | 35 | 0 | 0 | 0 |
| Configuration | 30 | 30 | 30 | 0 | 0 | 0 |
| Ingestion | 35 | 35 | 35 | 0 | 0 | 0 |
| Reconciliation | 38 | 38 | 38 | 0 | 0 | 0 |
| Calculation | 31 | 31 | 31 | 0 | 0 | 0 |
| Reporting | 41 | 41 | 41 | 0 | 0 | 0 |
| Notification | 32 | 32 | 30 | 1 | 1 | 0 |
| Total | 242 | 242 | 240 | 1 | 1 | 0 |

These are source-level route/domain classifications, not claims of live PostgreSQL or distributed runtime verification. Runtime blockers from the prior phases are preserved, and the 240 implemented count excludes end-to-end operational verification.
