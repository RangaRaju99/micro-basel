# Phase 18 Test Audit

## Baseline

- Phase 17 baseline: 2,303 tests.
- Phase 18 final: 2,335 tests.
- Failures: 0.
- Errors: 0.
- Skipped: 0.
- Maven clean verify: passed.

## Coverage

| Counter | Covered | Missed | Total | Percentage |
|---|---:|---:|---:|---:|
| Instructions | 8,885 | 35,682 | 44,567 | 19.94% |
| Lines | 1,238 | 2,905 | 4,143 | 29.88% |
| Branches | 577 | 2,511 | 3,088 | 18.69% |

## Root causes

- Endpoint contract tests dominate test discovery but execute mostly metadata assertions.
- Generic controller implementations contain substantial HTTP/security behavior without dedicated MockMvc/WebTestClient tests.
- Domain services had been tested only partially before this phase.
- Entity and DTO getters/setters account for executable code but are not meaningful business coverage.
- Live PostgreSQL, Eureka, Feign and distributed runtime tests remain unavailable.
- 95% line and 90% branch targets require broader implementation and test coverage than one remediation batch.

## Meaningful tests added

- Reconciliation reconciliation variance, rule duplication, readiness and maker-checker approval tests.
- Calculation provenance, missing input, RWA, lock and full-execution-block tests.
- Reporting request, duplicate template, generation, CSV export and maker-checker tests.
- Ingestion active-feed, schedule, retry, archive and bulk-size tests.
- Notification bank scope, query creation, cross-bank access, reopen, attachment quarantine and export tests.
- Identity audit-outbox acknowledgment, retry and disabled-dispatch tests.
- Reconciliation approval dispatch defect was corrected.
