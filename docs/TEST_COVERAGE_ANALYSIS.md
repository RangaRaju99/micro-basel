# Test Coverage Analysis

## Actual test inventory

- 20 test Java files.
- 115 explicit JUnit annotations/imported test methods.
- 2,230 test executions reported by Surefire after `mvn test`.
- 2,178 dynamic endpoint contract executions.
- 35 Mockito service tests.
- 10 security tests.
- 7 Eureka contract tests.

The existing `TEST-SUITE.md` reports 2,221 generated tests, but current Surefire reports contain 2,230 executions. The discrepancy is caused by the newer security tests and should be treated as stale documentation.

## Test distribution

| Module | Existing executions | Target | Gap |
|---|---:|---:|---:|
| eureka-server | 7 | 50 | 43 |
| api-gateway | 10 | 300 | 290 |
| identity-service | ~? | 500 | substantial |
| configuration-service | 310 | 250 | contract-heavy but not behavior-heavy |
| ingestion-service | 315 | 350 | 35 |
| reconciliation-service | 342 | 300 | contract-heavy but not behavior-heavy |
| calculation-service | 279 | 350 | 71 |
| reporting-service | 369 | 250 | contract-heavy but not behavior-heavy |
| notification-service | 288 | 150 | contract-heavy but not behavior-heavy |

Exact per-module counts should be derived from Surefire XML; the endpoint contract tests dominate every business module.

## Existing test quality

The endpoint contract tests verify endpoint count, method, path, authentication flag, media type, and service ownership. They do not validate:

- DTO validation.
- Business rules.
- Persistence semantics.
- Correct response shape.
- Authorization roles or permissions.
- Bank isolation.
- JWT claim failures.
- Session revocation.
- Refresh rotation.
- Exception mappings.
- File handling.
- Financial calculations.
- State transitions.
- Feign failures.
- Runtime routing.

The Mockito service tests verify generic persistence operations only.

## Coverage

- No JaCoCo plugin exists.
- No coverage report exists.
- Line and branch coverage cannot be claimed.
- The 95% line / 90% branch targets are not currently measurable.

## Required test strategy

1. Replace meaningless contract assertions with behavior-focused tests.
2. Add unit tests for every domain service and validator.
3. Add MockMvc tests for controllers and exception handling.
4. Add WebTestClient tests for gateway routing and security.
5. Add Spring Security Test authorization tests.
6. Add JWT algorithm, issuer, audience, expiry, and claim tests.
7. Add trusted-header tamper, replay, expiry, caller, and target tests.
8. Add bank isolation and method-level authorization tests.
9. Add database repository tests only against isolated test schemas.
10. Add state-machine and calculation fixture tests.
11. Configure JaCoCo with meaningful exclusions only where unavoidable.

## Phase 3 additions

Seven entity tests were added for defaults, scalar references, and financial precision. They are
unit tests only and do not verify PostgreSQL schema mapping or repository SQL.

## Phase 4 additions

Eight response-contract test classes verify the ten-field envelope, success/error semantics,
validation errors, UTC timestamps, trace IDs, JSON field names, and gateway error serialization.

Final Phase 4 result: 2,254 tests passed, 0 failures/errors/skips; aggregate JaCoCo coverage is
19.04% lines and 13.10% branches.

## Phase 5 additions

Added tests for safe exception envelopes, DTO constraints, pagination/sort validation, security
error responses, Feign error decoding, and file validation. Coverage will be reported from the
final clean verify.

## Phase 6 additions

Added servlet and reactive correlation-filter tests covering valid IDs, missing IDs, invalid IDs,
MDC cleanup, response headers, and Reactor Context propagation.

## Phase 7 additions

Added Eureka server security tests for public health probes, unauthorized registry access, and
authenticated dashboard access. Standalone startup and HTTP behavior were verified separately.

## Phase 9 additions

Added tests for permission authorization, targeted signing, session-backed trusted-header
generation, JWT removal, and current authorization context. Live reactive/Identity integration
remains blocked.

No test modifies a shared database in the current baseline; tests use mocks and static contracts.

## Phase 18 additions

- Added direct-domain tests for reconciliation, calculation, reporting, ingestion and notification implementations.
- Added Identity audit-outbox dispatch tests.
- Corrected reconciliation approval-state dispatch discovered by testing.
- Exact aggregate counters: 8,885 instructions covered of 44,567; 1,238 lines covered of 4,143; 577 branches covered of 3,088.
- 95% line and 90% branch targets remain unmet.
