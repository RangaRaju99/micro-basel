# BaselTrack Class-Level Coverage Progress

## Latest `src/main/java` coverage from fresh JaCoCo reports

Only JaCoCo source files that map to a `.java` file physically present under
each module's `src/main/java` are counted. Generated-only sources and test
sources are excluded.

| Module | Line | Branch | Instruction |
|---|---:|---:|---:|
| Eureka | 91.30% | 60.00% | 92.66% |
| API Gateway | 84.54% | 62.31% | 80.49% |
| Identity | 63.11% | 38.56% | 42.53% |
| Configuration | 54.12% | 31.25% | 44.51% |
| Ingestion | 65.92% | 37.11% | 46.54% |
| Calculation | 57.76% | 40.13% | 51.98% |
| Reconciliation | 59.65% | 41.32% | 54.98% |
| Reporting | 64.18% | 42.08% | 49.38% |
| Notification | 50.36% | 45.55% | 47.76% |
| **Weighted aggregate** | **62.17%** | **42.02%** | **50.01%** |

## Previous batch checkpoint

Coverage after the first dedicated behavior-test batch:

| Module | Line | Branch | Instruction |
|---|---:|---:|---:|
| Configuration | 48.81% | 19.47% | 36.58% |
| Ingestion | 49.04% | 17.63% | 32.80% |
| Calculation | 41.24% | 25.88% | 39.51% |
| Aggregate | 48.16% | 30.81% | 38.84% |

The latest full-reactor run passed 2,558 tests with no failures, errors or skips.
The >90% line-coverage goal remains unmet; 2,033 more source lines must be
covered to exceed it.

## Test-source and combined line coverage

Test-source coverage counts execution of code in test classes. Combined
coverage sums production and test source counters and is informational only;
production coverage should be judged from the `src/main/java` column.

| Module | `src/main/java` | `src/test/java` | Combined |
|---|---:|---:|---:|
| Eureka | 91.30% | 100.00% | 95.83% |
| API Gateway | 84.54% | 100.00% | 91.52% |
| Identity | 63.11% | 98.14% | 77.52% |
| Configuration | 54.12% | 98.35% | 75.57% |
| Ingestion | 65.92% | 96.52% | 78.40% |
| Calculation | 57.76% | 98.45% | 72.47% |
| Reconciliation | 59.65% | 99.35% | 72.94% |
| Reporting | 64.18% | 99.61% | 76.23% |
| Notification | 50.36% | 99.47% | 70.32% |
| **Weighted aggregate** | **62.17%** | **98.76%** | **76.31%** |

## Newly implemented classes with meaningful tests

- `EmployeeEligibilityRequest`
- `EmployeeEligibilityResponse`
- `SessionServiceImpl.employeeEligible`
- `InternalIdentityController`
- `InternalRequestSigner` multi-caller HMAC support
- `InternalNotificationEventRequest`
- `InternalNotificationEventResponse`
- `InternalNotificationController`
- `NotificationServiceImpl.createEvent`
- `CalculationSnapshotProvider`
- `CalculationSnapshotClient`
- `CalculationSnapshotController.getInternal`
- Reporting snapshot fail-closed generation checks
- Trusted-header authentication filters in all seven business services
- Gateway signed Identity session-validation request
- Ingestion internal-request signature verification
- Reporting workflow creation, assignment and query-resolution paths

## Remaining implementation priorities

### Security

- Reporting-to-Identity eligibility caller
- Notification-to-Identity eligibility caller
- Reporting-to-Calculation live HTTP test
- Identity multi-caller HMAC positive verification test
- Replayed nonce tests for new callers

### Reporting

- Typed report request/template DTO coverage
- Genuine approved snapshot provenance
- Local CSV/PDF/Excel generation only for approved fixtures
- Rejection and version invalidation branch tests
- Workflow concurrency tests

### Notification

- Recipient eligibility provider
- Asynchronous transactional outbox delivery
- Receiver acknowledgment
- Retry/replay status
- External delivery remains not configured

### Data and providers

- Isolated PostgreSQL test database
- Calculation and reconciliation approved policy fixtures
- Ingestion malware boundary
- External parser/provider boundaries
