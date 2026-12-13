# JaCoCo Aggregate Coverage Report

## Verification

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

- Line coverage: 95% minimum; not achieved (44.31%).
- Branch coverage: 90% minimum; not achieved (28.00%).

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
