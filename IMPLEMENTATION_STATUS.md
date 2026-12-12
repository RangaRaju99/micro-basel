# Implementation Status

## Phase 1

Status: complete.

## Phase 3

Status: complete with database runtime verification blocked.

## Phase 4

Status: complete.

## Phase 5

Status: complete with domain business validation deferred to later phases.

## Phase 6

Status: complete with runtime verification pending.

## Phase 7

Status: complete with client registration runtime verification pending.

## Phase 8

Status: complete with runtime and external provisioning blockers.

## Phase 9

Status: complete with live distributed-security verification blocked.

## Phase 10

Status: domain implementation substantially complete; live PostgreSQL verification remains blocked.

- Configuration Service exposes separate code-master, module, configuration, audit, lookup, export, and internal-audit controllers.
- Added domain services for code masters, modules, configurations, configuration history, dashboards, health checks, lookups, audit trails, and idempotent internal audit receipt.
- Preserved fail-closed behavior for code-master and configuration deletion until reference usage can be verified.
- CSV code-master upload validates size/type and neutralizes formula-injection prefixes.
- Gateway-signed trusted headers remain mandatory for non-public requests; no JWT validation is repeated in the service.

## Phase 2

Status: complete.

## Phase 11

Status: domain implementation substantially complete; live source connectors, malware scanning and PostgreSQL runtime verification remain blocked.

- All 35 Ingestion Service routes are represented by separate source-system, feed, schedule, submission, and run/statistics controllers.
- Added repository-backed source, feed, schedule, run, submission, and submission-error operations.
- Added local secure file storage, SHA-256 checksums, CSV parsing, size/type/path validation, lifecycle transitions, retry/reprocess/archival, dashboards, and statistics.
- External source-data acquisition and malware scanning are not simulated; these operations remain blocked or unverified.

## Phase 12

Status: domain implementation substantially complete; live Ingestion integration, PostgreSQL integration, matching policies and regulatory readiness criteria remain blocked.

- All 38 Reconciliation Service routes remain present and are now mapped once through seven typed domain controllers; the generic dispatcher has been removed.
- Safe expression-based validation rule evaluation uses no scripts or external rule engine.
- Repository-backed DQ, reconciliation, variance, exception, investigation, approval and dashboard paths are implemented with typed service contracts and bank-scoped access where applicable.
- Reconciliation execution records `BLOCKED` until approved datasets, matching rules, and tolerances are available. Variance classification uses exact zero only; regulatory thresholds are not invented.
- Maker-checker approval decisions reject self-approval; workflow transitions use trusted actors and audit records.
- DQ file and validated-risk-input operations remain guarded from claiming unapproved regulatory readiness. PostgreSQL runtime and the prepared uniqueness/optimistic-locking migrations remain unverified.

## Phase 13

Status: typed implementation complete for all 31 routes; regulatory execution and runtime eligibility remain blocked.

- Fourteen domain controllers, typed request/response contracts, repository-backed services, strict mappings, and bank-scoped queries replace the generic dispatcher.
- Financial calculations and batch execution persist `BLOCKED` until approved validated inputs, policy versions, and financial provenance are available.
- Calculation calls approved Reconciliation API 4.18 using `CALCULATION_TO_RECONCILIATION_SIGNING_KEY`, separate from the inbound Gateway key; the provider currently returns `BLOCKED`.
- Ingestion eligibility and approved policy/version providers remain unavailable because their contracts are not approved.
- Summaries require both locked state and an approved decision; input validation distinguishes missing evidence from active blockers.
- Calculation targeted tests: 308 passed, 0 failures, 0 errors, 0 skipped.
- PostgreSQL scripts remain prepared but unapplied; live Eureka/Feign/Swagger verification was not performed.

## Phase 14

Status: domain implementation partial; report templates, approved calculation lineage, external submission and malware verification remain blocked.

- All 41 Reporting Service route positions are represented by separate report request/template, lifecycle, document, and workflow controllers.
- Report requests, template versions, reports, supporting-document metadata, workflows, assignments and approval history use persisted entities.
- CSV export metadata is generated locally; PDF, Excel, external filing and binary report downloads remain blocked.
- Supporting documents remain `UNVERIFIED` until an approved malware and storage mechanism is available.
- Report generation is fail-safe and cannot claim successful generation from blocked calculation results.

## Phase 15

Status: domain implementation partial; approved SLA, escalation, attachment security and reporting/identity integrations remain blocked.

- All 32 Notification Service route positions are represented in a dedicated query controller.
- Query state transitions, assignment history, responses, clarifications, local attachments, notifications and aging metrics use persisted entities.
- External notification delivery, malware scanning and attachment downloads remain unverified and fail closed.
- A database-backed due-date reminder scheduler persists in-application notifications; no external delivery is claimed.

## Phase 16

Status: integration infrastructure partial; live service communication and distributed outbox delivery remain blocked.

- Removed generic dummy Configuration Feign clients.
- Added a real Identity-to-Configuration audit event client and receiver idempotency foundation.
- Added audit-outbox delivery state, retry scheduling and migration script.
- Tightened target-specific internal caller authorization.
- Existing Gateway session verification remains reactive through WebClient.
- Calculation-to-Reconciliation API 4.18 now uses a typed Feign client and its dedicated caller-target key.
- Remaining caller-to-target keys and live provider contracts require approved runtime values.

## Phase 17

Status: centralized Swagger configuration complete; live generated OpenAPI runtime verification remains blocked.

- All seven business services have bearer-capable OpenAPI configurations with Gateway-relative servers.
- The Gateway exposes seven service definition routes and centralized Swagger resources.
- Public Identity auth operations no longer inherit a global mandatory bearer requirement.
- Internal session-validation and audit-receiver endpoints are hidden.
- The Notification Gateway route includes `/api/notifications/**`.
- Swagger UI and OpenAPI JSON can be disabled through `SWAGGER_ENABLED`.

## Phase 18

Status: TESTING INCOMPLETE.

- Phase 17 baseline: 2,303 tests.
- Phase 18 final: 2,335 tests.
- Failures/errors/skips: 0/0/0.
- Maven clean verify: passed.
- Line coverage: 29.88%, missing 65.12 percentage points from the 95% target.
- Branch coverage: 18.69%, missing 71.31 percentage points from the 90% target.
- A reconciliation approval-route dispatch defect was found and corrected.
- Live database, distributed integration, runtime, file-security and external filing verification remain blocked.

## Phase 19

Status: deployment-preparation complete; container execution and deployment remain disabled.

- Nine complete Java 17 multi-stage Dockerfiles are prepared.
- Nine service `.dockerignore` and `.gitignore` files are present.
- Root `.env` is preserved; secrets are excluded and `.env.example` is tracked.
- Root Compose uses external PostgreSQL configuration and no PostgreSQL container.
- Windows Jenkins pipeline is prepared with Maven verify, aggregate JaCoCo gate and disabled container stages.
- Docker, Podman, Compose, Jenkins, registry and deployment commands were not executed.

## Phase 20

Status: PARTIALLY COMPLETE / NOT END-TO-END VERIFIED.

- Maven clean verify: passed.
- 2,335 tests pass; line coverage 29.88%; branch coverage 18.69%.
- Database readiness: BLOCKED; `DB_URL` and complete approved service credentials are absent.
- `psql` is unavailable; no read-only or mutating database connection was attempted.
- Eureka launch was unconfirmed; no business application was started.
- Live Feign, outbox, Swagger-provider, file-security and external-submission runtime verification remain blocked.
- Deployment configuration is prepared; container execution and deployment remain disabled.

## Phase 21

Status: Phase 21R2 Calculation implementation complete; full-reactor verification remains blocked by Reconciliation generated-mapper classes containing unresolved-compilation stubs while the Red Hat Java Language Server is active. Later batches are deferred.

- Calculation: all 31 routes now use 14 typed controllers and domain services. The generic controller/dispatcher was removed.
- Calculation integration: Reconciliation API 4.18 is called through a typed Feign client with target-specific signing, trusted identity propagation, bank-scope narrowing, retries, and a circuit breaker. The provider's `BLOCKED` result is preserved.
- Calculation security and workflow: bank scopes and trusted actors are enforced; approval, summary, locking, snapshots, export, and input eligibility remain fail-closed without required evidence.
- Calculation clean targeted tests: 308 passed; Reconciliation clean targeted tests: 372 passed; no failures, errors, or skips in either command.
- Two full `mvn clean verify` attempts failed at Reconciliation with 20 test errors because generated mapper classes in `target/classes` contained unresolved-compilation stubs while the Red Hat Java Language Server was active. The Reconciliation clean targeted run passes. Full-reactor verification and fresh aggregate coverage are therefore unconfirmed.

- Root Maven compiler annotation processing and Identity MapStruct mappings are implemented.
- Identity audit-outbox delivery now has bounded transient-failure retry and circuit-breaker handling.
- Identity email delivery is optional, uses Gmail SMTP configuration, and is covered with mocked sender tests.
- Password recovery uses a configured URL, hashed single-use tokens, generic account responses, and no token disclosure in response or logs.
- Identity Service tests: 363 passed; 0 failures, 0 errors, 0 skipped.
- Configuration Service tests: 283 passed; Ingestion Service tests: 338 passed; no failures, errors, or skips.
- Reconciliation: all 38 routes use typed domain controllers/services and no generic dispatcher; the latest isolated clean run passed 372 tests.
- Previous successful `mvn clean verify` before Phase 21R2: 2,370 tests passed; 0 failures, 0 errors, 0 skipped. This is historical and does not include Phase 21R2.
- Previous successful full-build aggregate JaCoCo counters: 40.03% line (2,344/5,856) and 20.76% branch (693/3,338); required 95% / 90% targets remain unmet. Fresh counters are unavailable because the current full-reactor attempts failed.
- The prior 2,357-test / 37.61%-line / 19.88%-branch result predates the 2,370-test successful baseline.
- Configuration now uses five MapStruct mappers, three status enums, and typed audit dashboard summaries.
- Ingestion now uses six MapStruct mappers, nine observed-state/file-format enums, and typed dashboard/bulk-upload responses. Storage references remain excluded from responses.
- All 38 Reconciliation routes (4.1–4.38) now use typed contracts and seven dedicated domain controllers/services. The generic dispatcher and its unused generic operation service/request were removed. DQ access is bank-scoped; state changes use trusted actors and audit records; approval enforces maker-checker.
- Reconciliation and DQ execution deliberately remain `BLOCKED` where approved source data, file contents, matching rules, tolerances, or regulatory criteria are unavailable. Variance analysis uses the existing explicit amount and exact-zero classification; it does not invent a threshold.
- Investigation assignment is restricted to the authenticated user because no approved identity-directory/employee-eligibility contract exists. SQL scripts for approval uniqueness and investigation optimistic locking are prepared but not executed; existing duplicates must be resolved before applying the unique index.
- Reporting and Notification still require typed domain workflow refactors; Calculation's 31 routes have been refactored.
- All seven business services still need a consolidated review of exception usage, resilience, API schema, and architecture boundaries. Remaining Identity work is outstanding.
- Full Phase 21 domain mapping, remaining generic-response cleanup in Reporting/Notification, exception/resilience review, architecture checks, and coverage targets remain outstanding.
- SMTP delivery, PostgreSQL runtime/schema verification, and a dedicated aggregate JaCoCo report remain outstanding. Reconciliation route details are in `docs/RECONCILIATION_SERVICE_API_MATRIX.md`.
- See `docs/PHASE_21_IMPLEMENTATION_REPORT.md` for verified scope and remaining work.

## Baseline facts

- Nine expected services are present.
- 242 business routes are present.
- 402 main Java files and 41 test Java files exist.
- All nine applications use `com.baseltrack`.
- The root POM aggregates all nine modules.
- Maven Compiler, Surefire, Failsafe, and JaCoCo are configured.
- Seven service-owned schema scripts and domain persistence foundations are implemented.
- All 242 business controller methods use the standardized response envelope.
- Gateway-generated errors use the same response contract.
- Seven global exception handlers and security error handlers are implemented.
- Controller path and request validation infrastructure is implemented.
- Nine Logback configurations and trace-aware request logging are implemented.
- Eureka Server has registry security and standalone runtime verification.
- Eight clients have explicit registration, discovery, and instance-ID configuration.
- Identity Service has 35 dedicated business endpoints, HS256 issuance, sessions, refresh rotation,
  password lifecycle, RBAC, and bank access.
- API Gateway validates JWTs, current sessions, permissions, and signs receiver-specific trusted headers.
- Actuator health, info, metrics, probes, and protected detailed health are configured.
- Hibernate uses `validate` and no automatic SQL initialization.
- API Gateway contains only reactive infrastructure packages.
- `mvn compile` passed.
- `mvn test` passed with 2,273 tests, 0 failures, 0 errors, 0 skipped.
- JaCoCo reports exist for all nine modules.
- Current aggregate coverage: 22.36% line, 15.36% branch.
- No approved database connection or runtime schema verification was performed.
- No Docker/Podman commands or database-changing commands were executed.

## API status

| Service | Expected | Complete | Partial | Missing | Incorrect | Blocked |
|---|---:|---:|---:|---:|---:|---:|
| identity-service | 35 | 0 | 28 | 0 | 7 | 0 |
| configuration-service | 30 | 0 | 30 | 0 | 0 | 0 |
| ingestion-service | 35 | 0 | 35 | 0 | 0 | 0 |
| reconciliation-service | 38 | 0 | 38 | 0 | 0 | 0 |
| calculation-service | 31 | 0 | 31 | 0 | 0 | 0 |
| reporting-service | 41 | 0 | 41 | 0 | 0 | 0 |
| notification-service | 32 | 0 | 32 | 0 | 0 | 0 |
| **Total** | **242** | **0** | **235** | **0** | **7** | **0** |

## Verification

- `mvn validate`: passed.
- `mvn dependency:tree`: passed.
- `mvn help:effective-pom`: passed.
- `mvn clean compile`: passed.
- `mvn test`: 2,230 passed, 0 failed, 0 errors, 0 skipped.
- Phase 3 entity tests: 14 added; 2,244 total passed.
- Phase 4 response tests: 10 added; 2,254 total passed.
- Phase 5 validation/exception tests: 15 added; 2,269 total passed.
- Phase 6 trace/logging tests: 4 added; 2,273 total passed.
- Phase 7 Eureka tests: 2 added; 2,275 total passed.
- Phase 8 Identity tests: 7 added; 350 Identity tests passed.
- Full backend: 2,288 tests passed, 0 failures, 0 errors, 0 skipped.
- API Gateway: 19 tests, 63.42% line coverage, 48.98% branch coverage.
- Aggregate coverage: 26.35% line, 20.75% branch.
- `mvn clean verify`: passed.

## Critical blockers

- The latest full-reactor `mvn clean verify` attempts fail in Reconciliation tests because generated mapper implementation classes contain unresolved-compilation stubs; the isolated clean Reconciliation suite passes. Diagnose/resolve this shared build-output conflict before claiming a full pass.
- No fresh aggregate JaCoCo counters were produced by the failed full-reactor runs. The latest previously passing aggregate was 40.03% line and 20.76% branch, below 95% / 90% targets.
- PostgreSQL schema migrations, repository startup queries, and database behavior remain unverified; no SQL was executed.
- Live Eureka discovery, Feign calls, Swagger runtime, and distributed authorization have not been verified.
- Calculation remains fail-closed until approved financial input provenance, module policies/versions, and an ingestion eligibility contract are provided. Reconciliation API 4.18 itself currently reports `BLOCKED`.
- Reporting and Notification domain workflows, remaining cross-service reviews, and external provider integrations remain incomplete.
- SMTP provisioning, initial administrator/bank/role data, and production credentials require approved private configuration.

## Next phase

Stop for user review before any later Phase 21 batch. Do not start Reporting Batch 21R3 or Phase 22 as part of this work.
