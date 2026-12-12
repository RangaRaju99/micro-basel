# Phase 21 Implementation Report

## Status

**Phase 21R2 Calculation implementation is complete. At the Phase 21 checkpoint, full-reactor verification was blocked by Reconciliation mapper classes in `target/classes` containing unresolved-compilation stubs while a Red Hat Java Language Server was active; the isolated Reconciliation clean test passed. Phase 22 later isolated Maven output under `target/maven-build`; full-reactor verification after that change is pending. Later Phase 21 batches remain deferred.**

No public routes were intentionally changed. The existing Identity → Configuration audit route remains idempotent through its event ID.

## Phase 21R2 — Calculation Service

- Replaced the generic Calculation dispatcher with 14 typed controllers covering all 31 original method/path pairs.
- Added typed domain request/response records, 19 service interfaces, 21 service implementation/support classes, 13 repositories, eight MapStruct mappers, three enums, and bank-scoped query paths.
- Added separate calculation-batch persistence and audit status/correlation columns. Migration scripts `03-calculation-batches.sql` and `04-calculation-history-audit-columns.sql` are prepared but were not executed.
- Financial calculation and full-batch execution persist `BLOCKED` outcomes rather than calculate using unapproved financial inputs or policies.
- Lifecycle, approval, rejection, locking, summary, snapshot, export, and audit paths enforce trusted actor/bank scope and evidence requirements; summaries now require approved decision records as well as locked status.
- Input validation reports missing evidence separately from provider blockers. Liquidity scenario type is preserved as unverified audit context.
- Calculation now consumes Reconciliation API 4.18 through `ReconciliationRiskInputClient`. Inbound Gateway signing and outbound Reconciliation signing use distinct HMAC keys. The Feign interceptor replaces untrusted identity headers, validates and narrows a requested bank scope, and propagates the user's original roles and permissions without elevation.
- Resilience is bounded: 3 attempts for transport/5xx/408/429 errors, 300 ms delay, a 15-second open-circuit period, and 3-second connect / 10-second read timeouts. Non-transient client errors are not retried.
- Reconciliation API 4.18 currently reports `BLOCKED`; Calculation surfaces that result. No financial result is produced. Ingestion eligibility and approved policy/version providers remain unavailable without approved contracts.
- Calculation targeted verification: **308 tests passed; 0 failures, 0 errors, 0 skipped.**
- Reconciliation targeted verification after the full-reactor failure: **372 tests passed; 0 failures, 0 errors, 0 skipped.**
- Full `mvn clean verify` was attempted twice and failed at Reconciliation with 20 test errors from generated MapStruct implementation class files in `target/classes` containing unresolved-compilation stubs while the Red Hat Java Language Server was active. The same module passes when run alone. This indicates a shared-build output conflict; full verification and fresh aggregate coverage remain unconfirmed.
- No PostgreSQL scripts, service launches, live Feign calls, or Swagger runtime checks were performed.

## Phase 21R1 implementation

- Added MapStruct 1.6.3 annotation processing to the Maven compiler configuration.
- Converted Identity's user, bank, session, and password-policy response mappings to a Spring-managed MapStruct mapper.
- Injected the mapper into the Identity services that use those mappings.
- Added focused generated-mapper tests, including a check that user password hashes are not included in the response DTO.
- Added Resilience4j circuit-breaker and retry dependencies for Identity's existing idempotent audit Feign operation. Only retryable transport failures, HTTP 408/429, and server errors are retried; business responses are not retried.
- Removed the dispatcher-wide transaction so an audit delivery call does not hold that transaction open. Provider failures remain recorded for later outbox processing; no success fallback is returned.
- Added optional Gmail SMTP integration in Identity with STARTTLS, bounded connection timeouts, disabled-by-default behavior, credential validation, input/header validation, safe logging, a circuit breaker, and provider exception translation.
- Connected the email sender to password recovery through a configured reset URL. Reset tokens remain hashed in storage, are generated from 256 random bits, and are not returned or logged. Disabled email fails with a generic service-unavailable response before account lookup; enabled requests use the account's stored email address and generic response data.
- Corrected password-history persistence during password reset so the same encoded password is stored as both the current credential and history entry.
- Added safe mail placeholders to `.env.example`; no actual credentials or emails were used.
- Added five strict MapStruct mappers to Configuration Service and replaced its manual code-master, module, configuration, history, and audit mappings. Added status enums without changing persisted status column types, and replaced generic audit dashboard map entries with typed records.
- Added six strict MapStruct mappers to Ingestion Service for source systems, feeds, schedules, schedule runs, submissions, and submission errors. Source/feed request mapping protects immutable identity and parent fields; schedule fields unavailable from persisted data remain null as before.
- Added Ingestion enums for observed file formats and lifecycle states. Database columns and API status fields remain strings; no schema migration was introduced.
- Replaced Ingestion's generic dashboard and bulk-upload response maps with typed response records while preserving the existing dashboard `values` wrapper and field names. Bulk upload now includes per-file failure index, safe filename, and exception class code and logs a safe warning rather than silently reporting only a failure count.
- Kept internal submission storage references out of response DTOs and did not add or remove any of the 242 business routes.
- At the 21R1 checkpoint, added one strict MapStruct mapper to each of Reconciliation, Calculation, Reporting, and Notification for its legacy record API. Phase 21R2 subsequently added Calculation's domain mappers and typed workflows; Reporting and Notification still need the wider refactor.
- Refactored all 38 Reconciliation operations (4.1–4.38) to typed requests/responses and seven domain controllers/services; removed the generic dispatcher and its unused generic operation service/request.
- Added bank-scoped persistence queries, trusted actor extraction, audit records for state changes, maker-checker enforcement, investigation assignment/state protections, typed MapStruct mappings, and focused workflow/route-contract tests.
- Reconciliation execution, DQ validation, and risk-input eligibility fail closed where approved data sources or policies are unavailable. These report `BLOCKED` instead of claiming regulatory completion.
- No routes were added or removed. All 38 existing method/path pairs are contract-tested; live database execution and schema migration were not performed.

## Verification

Identity module command:

```text
mvn -pl identity-service -am test
```

Result: **363 Identity tests passed; 0 failures, 0 errors, 0 skipped.**

Focused tests include generated MapStruct behavior, Identity session behavior, audit outbox delivery behavior, password-reset request behavior, and mocked `JavaMailSender` behavior.

Configuration module command:

```text
mvn -pl configuration-service -am clean test
```

Result: **283 Configuration tests passed; 0 failures, 0 errors, 0 skipped.**

Ingestion module command:

```text
mvn -pl ingestion-service -am clean test
```

Result: **338 Ingestion tests passed; 0 failures, 0 errors, 0 skipped.**

Reconciliation module command:

```text
mvn -pl reconciliation-service -am clean test
```

Earlier baseline: **359 Reconciliation tests passed; 0 failures, 0 errors, 0 skipped.**

Latest targeted run after the typed DQ refactor:

```text
mvn -pl reconciliation-service -am clean test
```

Earlier targeted result: **361 Reconciliation tests passed; 0 failures, 0 errors, 0 skipped.** The current isolated clean Reconciliation run passed 372 tests; full-reactor verification remains blocked as described above.

Calculation module command:

```text
mvn -pl calculation-service -am clean test
```

Previous result: **297 Calculation tests passed; 0 failures, 0 errors, 0 skipped.** Superseded by the 308-test Phase 21R2 run above.

Reporting and Notification command:

```text
mvn -pl reporting-service,notification-service -am clean test
```

Results: **386 Reporting tests and 306 Notification tests passed; 0 failures, 0 errors, 0 skipped in either module.**

Previous successful full-reactor verification after the Reconciliation refactor, before Phase 21R2:

```text
mvn clean verify
```

Result at that time: **2,370 tests passed; 0 failures, 0 errors, 0 skipped.** This is a historical baseline, not a verification of Phase 21R2.

Earlier full multi-module verification command, before the Configuration and Ingestion changes:

```text
mvn clean verify
```

Earlier result: **2,345 tests passed; 0 failures, 0 errors, 0 skipped.** This is a pre-Configuration/Ingestion baseline and is not verification of the current full reactor.

Previous successful full-build aggregate JaCoCo counters, summed from the nine module XML reports:

- Line coverage: **40.03%** (2,344 / 5,856 lines covered).
- Branch coverage: **20.76%** (693 / 3,338 branches covered).
- Required targets (95% line / 90% branch) are not met.

These are historical baseline counters. The two latest Phase 21R2 full-reactor attempts failed before a fresh aggregate report could be generated.

Earlier baseline coverage, before the Configuration and Ingestion changes:

- Line coverage: **31.63%** (1,364 / 4,313 lines covered).
- Branch coverage: **19.19%** (604 / 3,148 branches covered).
- Required targets (95% line / 90% branch) are not met.

No live database connection, Gmail connection, or email delivery was attempted. Coverage figures are an aggregate calculation from module reports; a dedicated aggregate JaCoCo report was not generated.

## Current source inventory

Counts are present Java source files in each business service's corresponding package. Custom exception counts include `*Exception.java` files and do not imply that every existing exception has been reviewed for use.

| Application | Controllers | Services | ServiceImpls | Repositories | Request DTOs | Response DTOs | Mappers | Enums | Exception files |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Identity | 10 | 31 | 16 | 16 | 17 | 17 | 1 | 0 | 20 |
| Configuration | 6 | 12 | 6 | 7 | 10 | 11 | 5 | 3 | 7 |
| Ingestion | 5 | 4 | 2 | 8 | 12 | 12 | 6 | 9 | 9 |
| Calculation | 14 | 19 | 21 | 13 | 1 | 2 | 8 | 3 | 10 |
| Reconciliation | 7 | 11 | 11 | 16 | 3 | 4 | 13 | 12 | 27 |
| Reporting | 4 | 4 | 2 | 11 | 2 | 2 | 1 | 0 | 11 |
| Notification | 1 | 4 | 2 | 9 | 2 | 2 | 1 | 0 | 10 |

## Remaining work

- Complete domain workflows across the remaining services with typed requests/responses, mappings, authorization, error handling, and regression tests.
- Continue the remaining Identity, Reporting, and Notification mapping review. Calculation now has eight domain mappers and typed domain DTOs.
- Service-wise review and correction of vague response types, generic maps, and any entity exposure while preserving the 242 existing API contracts.
- The remaining controller/service/repository responsibility separation requested by Phase 21.
- Approved domain enums and safe persistence conversion review across the remaining services; Configuration and Ingestion status columns remain unchanged.
- Domain-specific exception review and consistent exception responses across all business services.
- Resilience4j review for genuine remote operations in services other than the now-configured Calculation-to-Reconciliation risk-input call; no speculative Feign calls were added.
- Email integration review for Notification Service, and approved notification recipient/policy integration.
- Root and service-level Git/Docker ignore audit and tracked-secret review.
- OpenAPI response/request schema review across all 242 operations.
- Further enum conversion and persistence compatibility tests in the remaining services.
- Replace remaining generic map-based operation bodies and direct entity responses in Reporting and Notification with typed contracts while preserving the existing routes and required JSON fields.
- Service-wise architecture and exception usage review.
- Dedicated aggregate JaCoCo report.

## Operational blockers

- Gmail credentials and an approved reset-page URL must be supplied privately before live delivery can be verified.
- PostgreSQL credentials and a running local database are still required for database/runtime verification.
- No SMTP, database, Docker, Podman, or deployment activity was performed.
