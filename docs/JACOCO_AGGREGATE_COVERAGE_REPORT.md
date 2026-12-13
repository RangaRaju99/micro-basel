# JaCoCo Aggregate Coverage Report

## Latest testing campaign checkpoint — batch 3

The third focused behavior-test batch was executed on 2026-12-13:

- Added trusted-header authentication filter tests in all seven business services.
- Added Ingestion internal-request signature validation tests and a Gateway signed session-verification client test.
- Added Reporting fixed workflow creation, stage assignment and query-resolution behavior tests.
- Continued the existing Reporting, Notification, Identity, Ingestion, Reconciliation, Calculation, Configuration and Gateway behavior-test batch.
- Fixed the Notification aging route so `/api/queries/aging` reaches its dedicated bank-scoped response.
- Fresh full-reactor `mvn test`: 2,558 tests, 0 failures, 0 errors and 0 skips.
- JaCoCo reports were regenerated from that full-reactor run.

Fresh weighted coverage:

The `src/main/java` results include JaCoCo source files whose corresponding
`.java` file exists under that folder. `src/test/java` results are calculated
separately from test-class JaCoCo reports. Generated-only source files are
excluded from both scopes.

| Scope | Metric | Covered | Missed | Total | Coverage |
|---|---|---:|---:|---:|---:|
| `src/main/java` | Lines | 4,541 | 2,763 | 7,304 | 62.17% |
| `src/main/java` | Branches | 1,754 | 2,420 | 4,174 | 42.02% |
| `src/main/java` | Instructions | 28,340 | 28,329 | 56,669 | 50.01% |
| `src/test/java` | Lines | 4,541 | 57 | 4,598 | 98.76% |
| `src/test/java` | Branches | 138 | 36 | 174 | 79.31% |
| `src/test/java` | Instructions | 29,945 | 1,202 | 31,147 | 96.14% |
| Combined source | Lines | 9,082 | 2,820 | 11,902 | 76.31% |
| Combined source | Branches | 1,892 | 2,456 | 4,348 | 43.51% |
| Combined source | Instructions | 58,285 | 29,531 | 87,816 | 66.37% |

Line coverage by module:

| Module | `src/main/java` | `src/test/java` | Combined |
|---|---:|---:|---:|
| Eureka | 91.30% | 100.00% | 95.83% |
| Gateway | 84.54% | 100.00% | 91.52% |
| Identity | 63.11% | 98.14% | 77.52% |
| Configuration | 54.12% | 98.35% | 75.57% |
| Ingestion | 65.92% | 96.52% | 78.40% |
| Calculation | 57.76% | 98.45% | 72.47% |
| Reconciliation | 59.65% | 99.35% | 72.94% |
| Reporting | 64.18% | 99.61% | 76.23% |
| Notification | 50.36% | 99.47% | 70.32% |
| **Weighted aggregate** | **62.17%** | **98.76%** | **76.31%** |

Test-source coverage measures execution of test code; it is not application
coverage and should not be used to claim production coverage above 90%. The
user's >90% production-source goal remains unmet. At least 2,033 additional
`src/main/java` lines must be covered to exceed 90% line coverage.

To regenerate all scopes after a full test run:

```powershell
mvn test
mvn jacoco:report
mvn dependency:get "-Dartifact=org.jacoco:org.jacoco.cli:0.8.13:jar:nodeps"
.\scripts\generate-jacoco-test-source-reports.ps1
node scripts\aggregate-jacoco-local.cjs
```

The test-source report uses JaCoCo's test-class outputs; the aggregate script
prints production, test-source and combined source counters separately.

## Testing campaign batch 1

The first dedicated behavior-test batch added 9 Calculation snapshot, lock and
approval tests, 13 Configuration behavior tests and 8 Ingestion lifecycle tests.
Its full-reactor test total was 2,486, with 48.16% line, 30.81% branch and
38.84% instruction coverage.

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

- Current weighted line coverage: 51.68%; required 95%; not achieved.
- Current weighted branch coverage: 35.14%; required 91%; not achieved.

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
