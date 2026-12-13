# BaselTrack Coverage Improvement Plan

## Dedicated testing campaign — current checkpoint

- Fresh full-reactor tests: 2,486
- Failures/errors/skips: 0/0/0
- Added 9 Calculation snapshot/lock/approval tests
- Added 13 Configuration behavior tests
- Added 8 Ingestion lifecycle tests
- Post-batch line coverage: 48.16%
- Post-batch branch coverage: 30.81%
- Post-batch instruction coverage: 38.84%

Mandatory targets remain unmet. The campaign is resumable from module-level
branch gaps listed below.

## Fresh baseline

- Source revision: current working tree after the first implementation slices.
- Fresh full-reactor test build: `mvn test`
- Tests: 2,449
- Failures: 0
- Errors: 0
- Skips: 0
- Weighted line coverage: 46.18%
- Weighted branch coverage: 29.20%
- Weighted instruction coverage: 36.57%

Coverage totals are weighted from the nine module JaCoCo XML reports, not an
unweighted average of module percentages.

## Targets

| Milestone | Line | Branch |
|---|---:|---:|
| Current baseline | 46.18% | 29.20% |
| Milestone 1 | 65% | 50% |
| Milestone 2 | 80% | 70% |
| Milestone 3 | 90% | 85% |
| Final | 95% | 91% |

## Highest-priority gaps

1. Reporting workflow and snapshot providers
2. Notification state transitions and event persistence
3. Identity session, refresh and eligibility branches
4. Calculation validation, snapshots and approval transitions
5. Reconciliation and DQ state transitions
6. Ingestion upload, parser and lifecycle branches
7. Gateway JWT and HMAC negative branches
8. Configuration history, lookup and audit branches
9. PostgreSQL repository behavior
10. Feign timeout, retry and circuit-breaker behavior

## Meaningful test design

- Controller validation and binding tests
- Service state-transition tests
- Exception-handler mapping tests
- Bank-scope and permission tests
- PostgreSQL repository integration tests
- Feign signed-request HTTP tests
- Snapshot provider success and blocker tests
- Notification duplicate-event tests
- Concurrent refresh and outbox tests
- Reporting maker-checker and obsolete-version tests

Contract-presence tests will remain separate from behavior tests and will not
be used alone to demonstrate completeness.
