# BaselTrack Coverage Improvement Plan

## Dedicated testing campaign — current checkpoint

- Fresh full-reactor tests: 2,558
- Failures/errors/skips: 0/0/0
- Latest batch added seven trusted-header filter suites, Ingestion signature-verification tests, a Gateway signed session-validation client test, and Reporting workflow lifecycle tests
- Fixed the Notification aging endpoint dispatch uncovered by the new regression test
- `src/main/java` line coverage: 62.17%
- `src/main/java` branch coverage: 42.02%
- `src/main/java` instruction coverage: 50.01%
- `src/test/java` line coverage: 98.76% (test-code execution, not production coverage)
- Combined source line coverage: 76.31% (`src/main/java` plus `src/test/java`)
- At least 2,033 additional `src/main/java` lines must be covered to exceed 90% line coverage.

The requested >90% line goal remains unmet. These figures exclude test sources
and generated-only source files; the campaign is resumable from module-level
gaps listed below.

## Historical baseline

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

## Targets (`src/main/java` scope)

| Milestone | Line | Branch |
|---|---:|---:|
| Current measured coverage | 62.17% | 42.02% |
| Milestone 1 | 65% | 50% |
| Milestone 2 | 80% | 70% |
| User's sufficient threshold | >90% | — |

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
