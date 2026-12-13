# JaCoCo Aggregate Coverage Report

## Testing campaign batch 1

The first dedicated behavior-test batch was executed on 2026-12-13:

- Added 9 Calculation snapshot, lock and approval tests.
- Added 13 Configuration Code Master, configuration, history and audit tests.
- Added 8 Ingestion lifecycle tests.
- Added 30 net test executions; the fresh full-reactor test total is 2,486.

Fresh post-batch weighted coverage:

| Metric | Covered | Missed | Total | Coverage |
|---|---:|---:|---:|---:|
| Lines | 4,062 | 4,373 | 8,435 | 48.16% |
| Branches | 1,366 | 3,068 | 4,434 | 30.81% |
| Instructions | 23,418 | 36,877 | 60,295 | 38.84% |

Module progress:

| Module | Line | Branch | Instruction |
|---|---:|---:|---:|
| Eureka | 91.30% | 60.00% | 92.66% |
| Gateway | 76.91% | 59.49% | 70.95% |
| Identity | 52.95% | 33.33% | 37.70% |
| Configuration | 48.81% | 19.47% | 36.58% |
| Ingestion | 49.04% | 17.63% | 32.80% |
| Calculation | 41.24% | 25.88% | 39.51% |
| Reconciliation | 47.69% | 31.91% | 43.66% |
| Reporting | 43.87% | 34.42% | 36.04% |
| Notification | 38.13% | 24.69% | 28.88% |

## Verification

Fresh weighted baseline generated on 2026-12-13 with `mvn test` plus the local
`scripts/aggregate-jacoco-local.cjs` report parser:

| Metric | Covered | Missed | Total | Coverage |
|---|---:|---:|---:|---:|
| Lines | 3,908 | 4,527 | 8,435 | 46.33% |
| Branches | 1,305 | 3,129 | 4,434 | 29.43% |
| Instructions | 22,107 | 38,188 | 60,295 | 36.66% |

Fresh test baseline:

| Module | Tests |
|---|---:|
| Eureka | 5 |
| API Gateway | 26 |
| Identity | 380 |
| Configuration | 287 |
| Ingestion | 344 |
| Calculation | 312 |
| Reconciliation | 376 |
| Reporting | 412 |
| Notification | 314 |
| **Total** | **2,456** |

The 2,456 total is not cumulative with historical reports. It is the current source
revision test count after the Identity eligibility, Notification event and Reporting
snapshot changes.

Fresh results from a clean full-reactor `mvn clean verify` in an isolated build workspace.
All nine service modules completed successfully, including Spring Boot repackage; the running
services' JARs were not written by the build. Counters below are summed from the nine service-level
JaCoCo XML reports.

| Metric | Covered | Missed | Total | Coverage |
|---|---:|---:|---:|---:|
| Instructions | 20,018 | 38,024 | 58,042 | 34.49% |
| Lines | 3,572 | 4,490 | 8,062 | 44.31% |
| Branches | 1,165 | 2,995 | 4,160 | 28.00% |

## Required targets

- Current weighted line coverage: 46.33%; required 95%; not achieved.
- Current weighted branch coverage: 29.43%; required 91%; not achieved.

## Test results

| Module | Tests |
|---|---:|
| eureka-server | 5 |
| api-gateway | 24 |
| identity-service | 373 |
| configuration-service | 284 |
| ingestion-service | 338 |
| calculation-service | 309 |
| reconciliation-service | 373 |
| reporting-service | 402 |
| notification-service | 306 |
| **Total** | **2,414** |

All 2,414 tests in 81 suites passed with zero failures, errors, or skips. The full-reactor clean
verification completed with all modules successful. Coverage targets remain incomplete; database,
runtime, and authenticated Swagger verification are reported separately in
[PHASE_22_IMPLEMENTATION_REPORT.md](PHASE_22_IMPLEMENTATION_REPORT.md).
