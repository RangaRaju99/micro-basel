# JaCoCo Aggregate Coverage Report

## Verification

Fresh results from `mvn -DskipTests=false test`, followed by `mvn jacoco:report`. Counters below
are summed from the nine service-level JaCoCo XML reports.

| Metric | Covered | Missed | Total | Coverage |
|---|---:|---:|---:|---:|
| Instructions | 17,521 | 36,793 | 54,314 | 32.26% |
| Lines | 3,063 | 4,063 | 7,126 | 42.98% |
| Branches | 974 | 2,828 | 3,802 | 25.62% |

## Required targets

- Line coverage: 95% minimum; not achieved (42.98%).
- Branch coverage: 90% minimum; not achieved (25.62%).

## Test results

| Module | Tests |
|---|---:|
| eureka-server | 5 |
| api-gateway | 23 |
| identity-service | 368 |
| configuration-service | 284 |
| ingestion-service | 338 |
| calculation-service | 309 |
| reconciliation-service | 373 |
| reporting-service | 390 |
| notification-service | 306 |
| **Total** | **2,396** |

All tests passed with zero failures, errors, or skips. The full-reactor build succeeded. Coverage
targets remain incomplete; this report does not imply runtime, database, or Swagger verification.
