# BaselTrack — OpenFeign, Notification, Coverage and Completion Report

**Assessment date:** 2026-12-13  
**Scope:** Current source and latest live local runtime evidence.

This report distinguishes:

- **verified in the live application**
- **implemented in source but not live-verified**
- **database-backed but no external delivery**
- **partial**
- **blocked by missing approved providers or data**

No passwords, access tokens, refresh tokens or signing keys are included.

## 1. Executive result

| Area | Result |
|---|---|
| Unit/module test success | 2,414 / 2,414 passed, 0 failed, 0 errors, 0 skipped |
| Test success ratio | 100% |
| Protected API unauthenticated security checks | 245 / 245 passed |
| Identity/RBAC checks | 79 / 79 passed |
| Read-only API smoke checks | 95 passed, 25 fixture/provider blocked, 0 failed |
| Line coverage | 44.31%, below the 95% required target |
| Branch coverage | 28.00%, below the 90% required target |
| Instruction coverage | 34.49% |
| Live Gateway-to-Identity session check | Verified through `/api/profile` |
| Live Calculation-to-Reconciliation OpenFeign | Verified at the transport and response-contract level |
| Identity-to-Configuration Feign | Implemented, live call not verified |
| Notification database/query flow | Verified read-only |
| External Notification delivery | Not configured and Gateway-default denied |

## 2. OpenFeign communication

## 2.1 Gateway to Identity session verification

Implementation:

- [SessionVerificationClient.java](../api-gateway/src/main/java/com/baseltrack/client/SessionVerificationClient.java)
- [JwtAuthenticationFilter.java](../api-gateway/src/main/java/com/baseltrack/security/JwtAuthenticationFilter.java)
- [TargetedInternalRequestSigner.java](../api-gateway/src/main/java/com/baseltrack/security/TargetedInternalRequestSigner.java)

Flow:

1. Gateway validates the external HS256 JWT.
2. Gateway resolves the session and principal claims.
3. Gateway sends a signed internal session-validation request to Identity.
4. Identity verifies the session and user state.
5. Gateway adds target-specific trusted context to the business request.

Live verification:

- EMP1001 `GET /api/profile` through the Gateway returned `PROFILE_RETRIEVED`.
- This verifies JWT/Gateway/Identity session routing is operational.

## 2.2 Calculation to Reconciliation

Implementation:

- [ReconciliationRiskInputClient.java](../calculation-service/src/main/java/com/baseltrack/client/ReconciliationRiskInputClient.java)
- [ReconciliationRiskInputProvider.java](../calculation-service/src/main/java/com/baseltrack/service/impl/ReconciliationRiskInputProvider.java)
- [CalculationFeignConfig.java](../calculation-service/src/main/java/com/baseltrack/config/FeignConfig.java)

API:

```text
GET /api/dq/validated-risk-inputs
```

Security:

- Calculation and Reconciliation use distinct internal HMAC signing keys.
- The Feign interceptor strips untrusted identity headers.
- Roles, permissions, user context, bank scope and trace are propagated.
- The requested bank is checked against the authenticated principal and narrowed to one bank.
- The private bank-selection header is removed before transmission.
- The call has bounded retry and a circuit breaker.

Live verification:

| Check | Result |
|---|---|
| EMP1006 single-bank scope | Accepted |
| Gateway route | `200` |
| Live Reconciliation provider status | `BLOCKED` |
| Live provider reason | Approved validated-input contract and reconciliation approval evidence unavailable |
| Ingestion eligibility | `UNAVAILABLE` |
| Calculation policy | `UNAVAILABLE` |
| Overall eligible | `false` |

This proves the live HTTP/Feign chain works and returns a fail-closed domain result.
It does not prove approved financial eligibility or calculation success.

The endpoint requires `reportingPeriod`, for example:

```text
GET /api/calculations/dependencies?reportingPeriod=2026-12-31
```

Use EMP1006, not EMP1001, for this operation because EMP1001 has two bank scopes while
the dependency operation requires exactly one.

## 2.3 Identity to Configuration audit delivery

Implementation:

- [ConfigurationAuditClient.java](../identity-service/src/main/java/com/baseltrack/client/ConfigurationAuditClient.java)
- [FeignConfig.java](../identity-service/src/main/java/com/baseltrack/config/FeignConfig.java)
- Configuration internal audit receiver

Internal API:

```text
POST /internal/audit/events/{eventId}
```

Status:

- The client exists.
- It has target-specific HMAC signing.
- It removes untrusted identity headers.
- It uses bounded retry/circuit-breaker configuration.
- Idempotency foundation and audit-outbox concepts exist.
- The live HTTP acknowledgment was not separately established in the current verification.

To complete:

- Verify a real outbox event reaches Configuration.
- Verify duplicate event ID is idempotently accepted.
- Verify transient failure retry.
- Verify permanent-failure status and bounded replay.
- Verify Eureka discovery and live HMAC validation.

## 2.4 Feign relationships not implemented

The following have no exact approved provider contract:

| Caller | Proposed target | Status |
|---|---|---|
| Ingestion | Configuration | Not implemented |
| Reconciliation | Ingestion | Not implemented |
| Reconciliation | Configuration | Not implemented |
| Calculation | Ingestion | Not implemented |
| Calculation | Configuration | Not implemented |
| Reporting | Calculation | No signed snapshot contract |
| Reporting | Reconciliation | No approved handoff |
| Reporting | Configuration | No exact approved contract |
| Reporting | Identity | No employee-eligibility contract |
| Notification | Reporting | No live contract |
| Notification | Identity | No live contract |
| Notification | Configuration | No live contract |

Do not invent endpoint shapes or call methods that do not exist in live OpenAPI.

## 3. Notification implementation

Main implementation:

- [QueryController.java](../notification-service/src/main/java/com/baseltrack/controller/QueryController.java)
- [NotificationServiceImpl.java](../notification-service/src/main/java/com/baseltrack/service/impl/NotificationServiceImpl.java)
- [Notification.java](../notification-service/src/main/java/com/baseltrack/entity/Notification.java)
- [NotificationEntityRepository.java](../notification-service/src/main/java/com/baseltrack/repository/NotificationEntityRepository.java)

## 3.1 Implemented database-backed features

Notification and query functionality includes:

- Query create/read/update/delete
- Query assignment/reassignment
- Query acceptance/rejection
- Clarification request and response
- Hold/resume/escalate/close/reopen
- Responses
- Status history
- Attachments metadata/quarantine
- Bulk assignment
- Search
- CSV export
- Dashboard
- Metrics
- Aging
- Overdue queries
- In-application notifications
- Due-date reminder scheduling
- Bank scope enforcement
- HMAC trusted-principal construction
- Local unverified attachment state

Attachment storage is not a file-download success:

- Attachment files use quarantine/storage references.
- Downloads are BLOCKED.
- Malware verification is unavailable.

## 3.2 Live Notification verification

EMP1009 is the approved Senior Manager with `QUERY_READ`.

Live result:

```text
GET /api/queries/dashboard
HTTP 200
OPERATION_COMPLETED
total = 0
```

EMP1001 and EMP1009 were both denied:

```text
POST /api/notifications/send
HTTP 403
```

This is the expected Gateway default-deny behavior:

- No Gateway permission mapping exists for the send route.
- No external email/SMS/push provider exists.
- A 403 proves the route is not unintentionally open.

External delivery response fields are fail-closed:

- `deliveryStatus=PERSISTED`
- `externalDelivery=NOT_CONFIGURED`

This means an in-database notification record is not external delivery proof.

## 3.3 Notification remaining work

- Add approved external notification-provider contracts.
- Configure SMTP/SMS/push credentials privately.
- Define notification recipient eligibility.
- Add delivery acknowledgments and provider status.
- Add retry/dead-letter behavior for provider failures.
- Add malware scanning and authorized attachment storage.
- Add Reporting/Identity/Configuration client contracts only after approved business dependencies exist.
- Define SLA/policy lookup keys.
- Complete live Feign, timeout and exception-mapping tests.
- Distinguish Notification queries from Reporting workflow queries.

## 4. Test suite report

Latest clean full-reactor result:

| Module | Tests |
|---|---:|
| Eureka Server | 5 |
| API Gateway | 24 |
| Identity | 373 |
| Configuration | 284 |
| Ingestion | 338 |
| Calculation | 309 |
| Reconciliation | 373 |
| Reporting | 402 |
| Notification | 306 |
| **Total** | **2,414** |

All 2,414 tests passed:

- failures: 0
- errors: 0
- skips: 0
- success ratio: 100%

## 4.1 Test quality classification

The suite has significant contract coverage:

- OpenAPI method/path/media-type ownership
- Controller route presence
- Security scheme presence
- DTO and response envelope checks
- Mapper and entity behavior
- Domain-service behavior
- JWT and HMAC/security tests
- Resilience and Feign unit tests

The test inventory is stronger than the earlier generic route-only baseline, but it still does not
guarantee all runtime integration behavior.

Missing or weak areas include:

- isolated PostgreSQL repository test database
- real Feign HTTP integration
- Eureka LoadBalancer integration
- Gateway-to-target end-to-end routing
- real SMTP provider delivery
- malware scanner integration
- report renderer/file integration
- external filing integration
- complete calculation fixture lineage
- reporting-stage workflow browser execution
- Notification provider delivery
- full 250-operation browser automation

## 4.2 Endpoint contract tests versus behavior tests

OpenAPI contract tests are useful for route inventory but not enough for a success conclusion.
They verify path/method/document presence, not complete business behavior.

Behavior tests cover many service implementations, but runtime provider success remains
provider-dependent and intentionally blocked where evidence is missing.

## 5. JaCoCo coverage

Latest aggregate source:

| Metric | Covered | Missed | Total | Coverage |
|---|---:|---:|---:|---:|
| Instructions | 20,018 | 38,024 | 58,042 | 34.49% |
| Lines | 3,572 | 4,490 | 8,062 | 44.31% |
| Branches | 1,165 | 2,995 | 4,160 | 28.00% |

Required targets:

| Metric | Required | Actual | Gap |
|---|---:|---:|---:|
| Line | 95% | 44.31% | 50.69 percentage points |
| Branch | 90% | 28.00% | 62 percentage points |

Coverage is the largest explicit engineering quality gap.

The coverage report does not make unapproved integrations pass. It also cannot replace:

- database integration tests
- service HTTP tests
- browser Swagger verification
- provider contract tests
- security-negative tests
- state-machine tests

## 6. Partial implementations

## 6.1 Reporting

Partial rather than complete:

- Report requests and templates exist.
- Report template versions exist.
- Report records and workflows exist.
- Direct report approval is intentionally disabled.
- Report generation can persist a BLOCKED report.
- No approved Calculation snapshot provider exists.
- No approved template content exists.
- No report renderer exists.
- No generated binary file exists.
- External filing is unavailable.
- Individual workflow assignment requires an Identity eligibility contract.
- Supporting-document verification is unavailable.

## 6.2 Calculation

Partial rather than complete:

- Typed controllers and services exist.
- Repositories and state transitions exist.
- Single-bank and bank-scope guards exist.
- Calculation dependencies are typed.
- Live Feign to Reconciliation is implemented.
- Approved inputs/policies are unavailable.
- Full calculation remains BLOCKED.
- RWA/capital/liquidity/leverage results are not genuine approved results.

## 6.3 Reconciliation and DQ

Partial rather than complete:

- Rules, files, runs, results and investigation persistence exist.
- Safe expression evaluation exists.
- Maker-checker enforcement exists.
- DQ execution remains blocked by source content.
- Matching policies and tolerances are unavailable.
- Validated-risk-input handoff remains BLOCKED.

## 6.4 Ingestion

Partial rather than complete:

- Source/feed/schedule/submission lifecycle exists.
- CSV file storage and structural parsing exist.
- Malware status stays UNVERIFIED.
- External source connectors are unavailable.
- XML/JSON/XLSX parser integrations are unavailable.
- Schedules do not acquire external data.

## 6.5 Identity

Implemented but not fully operational in every provider path:

- Login, session, refresh, logout and JWT work.
- Password reset is implemented.
- Gmail delivery is optional and not currently verified.
- The audit outbox exists.
- Live receiver delivery is not separately verified.
- Individual assignment eligibility is unavailable.

## 6.6 Notification

Partial rather than complete:

- Database models and state transitions exist.
- Query dashboard read works.
- Query operations require a genuine workflow/query and bank scope.
- External delivery is not implemented.
- Attachments remain UNVERIFIED/BLOCKED.
- External recipient/department/SLA/provider contracts remain incomplete.

## 6.7 Configuration

Largely implemented for administration and auditing:

- Modules
- Code Masters
- configurations
- history
- audit
- lookups

Remaining:

- approved Code Master value catalog
- reference usage verification for safe delete
- live internal audit call verification

## 7. Remaining work by priority

## Priority 1 — approved provider contracts and data

1. Approved Calculation-to-Ingestion eligibility contract.
2. Approved calculation policy/version provider.
3. Approved validated-risk-input/regulatory evidence contract.
4. Approved Calculation-to-Reporting snapshot contract.
5. Approved Reporting template content and renderer.
6. Approved Identity employee-eligibility contract.
7. Approved external filing provider.
8. Approved matching rules/tolerances for reconciliation.

## Priority 2 — external integrations

1. Malware scanning.
2. SMTP/SMS/push delivery.
3. XLSX/XML/JSON parser provider or implementation.
4. Ingestion source connector.
5. Notification delivery acknowledgments/retries.
6. Supporting-document storage/retention.

## Priority 3 — live integration testing

1. Identity-to-Configuration live audit Feign.
2. Calculation-to-Reconciliation live success, timeout and circuit-breaker tests.
3. Gateway-to-Identity live revocation tests.
4. Eureka LoadBalancer retry behavior.
5. Live Reporting workflow with a genuine approved report.
6. Live Notification query and attachment lifecycle.
7. Browser Swagger verification for valid tokens across all seven definitions.

## Priority 4 — test and coverage

1. Increase JaCoCo line coverage from 44.31% toward 95%.
2. Increase branch coverage from 28.00% toward 90%.
3. Add isolated PostgreSQL repository tests.
4. Replace contract-heavy assertions with state and persistence behavior assertions.
5. Add full Feign failure and retry tests.
6. Add reporting-state and maker-checker tests.
7. Add file-scan and external-provider unavailable tests.
8. Add browser/HTTP 250-operation execution evidence.

## Priority 5 — implementation cleanup

1. Remove or isolate unused legacy generic entities/controllers.
2. Replace generic Map-based Reporting/Notification operation bodies with typed contracts.
3. Standardize exception and response behavior.
4. Review all 250 OpenAPI schemas.
5. Complete service-specific review and documentation.
6. Add aggregate JaCoCo HTML report automation.
7. Remove stale/report-conflicting documentation references.

## 8. Completion conclusion

The application has:

- a working security and discovery foundation
- working login/session/logout/refresh
- working Gateway and OpenFeign infrastructure
- working database-backed domain persistence
- working live Calculation-to-Reconciliation fail-closed communication
- working Notification database read and query structure
- working 2,414-test module success

It does not yet have:

- approved financial datasets/policies
- end-to-end Basel calculation completion
- end-to-end reporting/workflow completion
- external filing
- external notification delivery
- malware scanning
- complete live distributed provider integration
- required coverage targets

The correct current state is **security/runtime foundation implemented, business-provider
completion partial, external integration blocked, test execution high but coverage incomplete**.

## 9. Source index

- [JaCoCo aggregate coverage](JACOCO_AGGREGATE_COVERAGE_REPORT.md)
- [Feign communication matrix](FEIGN_COMMUNICATION_MATRIX.md)
- [Notification integration status](NOTIFICATION_SERVICE_INTEGRATION_STATUS.md)
- [Phase 22 implementation report](PHASE_22_IMPLEMENTATION_REPORT.md)
- [End-to-end project flow](BASELTRACK_END_TO_END_WORKING_FLOW.md)
