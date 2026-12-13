# BaselTrack Class-Level Coverage Progress

## Module coverage from fresh JaCoCo reports

| Module | Line | Branch | Instruction |
|---|---:|---:|---:|
| Eureka | 91.30% | 60.00% | 92.66% |
| API Gateway | 76.91% | 59.49% | 70.95% |
| Identity | 52.95% | 33.33% | 37.70% |
| Configuration | 44.04% | 13.95% | 27.84% |
| Ingestion | 46.74% | 14.57% | 29.52% |
| Calculation | 34.24% | 21.40% | 32.63% |
| Reconciliation | 47.69% | 31.91% | 43.66% |
| Reporting | 43.87% | 34.42% | 36.04% |
| Notification | 38.13% | 24.69% | 28.88% |
| **Weighted aggregate** | **46.33%** | **29.43%** | **36.66%** |

## Post-batch progress

After the first dedicated behavior-test batch:

| Module | Line | Branch | Instruction |
|---|---:|---:|---:|
| Configuration | 48.81% | 19.47% | 36.58% |
| Ingestion | 49.04% | 17.63% | 32.80% |
| Calculation | 41.24% | 25.88% | 39.51% |
| Aggregate | 48.16% | 30.81% | 38.84% |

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
