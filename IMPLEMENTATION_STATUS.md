# Implementation Status

## Backend completion update — 2026-12-13

- Fresh `mvn test` baseline: 2,449 tests, 0 failures, 0 errors, 0 skips.
- Fresh weighted coverage: 46.18% lines, 29.20% branches, 36.57% instructions.
- Added internal typed employee eligibility provider in Identity.
- Added target-caller HMAC support for Reporting and Notification calls to Identity.
- Added typed Reporting-to-Calculation snapshot provider and hidden Calculation snapshot contract.
- Added hidden typed Notification event receiver with duplicate event protection.
- Public Notification send remains denied; external delivery remains not configured.
- Database test database authorization, actual financial policies and external providers remain blockers.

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

Status: IN PROGRESS / DEFERRED. Phase 21R2 is implemented; Phase 21R3/R4 remain deferred while Phase 22 proceeds. Maven output is isolated from Eclipse/JDT output, and a fresh full-reactor verification now passes.

- Calculation: all 31 routes now use 14 typed controllers and domain services. The generic controller/dispatcher was removed.
- Calculation integration: Reconciliation API 4.18 is called through a typed Feign client with target-specific signing, trusted identity propagation, bank-scope narrowing, retries, and a circuit breaker. The provider's `BLOCKED` result is preserved.
- Calculation security and workflow: bank scopes and trusted actors are enforced; approval, summary, locking, snapshots, export, and input eligibility remain fail-closed without required evidence.
- Calculation clean targeted tests: 308 passed; Reconciliation clean targeted tests: 372 passed; no failures, errors, or skips in either command.
- Two earlier full `mvn clean verify` attempts failed at Reconciliation with 20 test errors because generated mapper classes in `target/classes` contained unresolved-compilation stubs while the Red Hat Java Language Server was active. Maven now writes compiled classes and generated annotations under each module's `target/maven-build`, separate from JDT's `target/classes`; the subsequent full reactor verification passes.

- Root Maven compiler annotation processing and Identity MapStruct mappings are implemented.
- Identity audit-outbox delivery now has bounded transient-failure retry and circuit-breaker handling.
- Identity email delivery is optional, uses Gmail SMTP configuration, and is covered with mocked sender tests.
- Password recovery uses a configured URL, hashed single-use tokens, generic account responses, and no token disclosure in response or logs.
- Identity Service tests: 363 passed; 0 failures, 0 errors, 0 skipped.
- Configuration Service tests: 283 passed; Ingestion Service tests: 338 passed; no failures, errors, or skips.
- Reconciliation: all 38 routes use typed domain controllers/services and no generic dispatcher; the latest isolated clean run passed 372 tests.
- Previous successful `mvn clean verify` before Phase 21R2: 2,370 tests passed; 0 failures, 0 errors, 0 skipped. This is historical and does not include Phase 21R2.
- Previous successful full-build aggregate counters were 40.03% line (2,344/5,856) and 20.76% branch (693/3,338). These are superseded by the latest Phase 22 counters below.
- The prior 2,357-test / 37.61%-line / 19.88%-branch result predates the 2,370-test successful baseline.
- Configuration now uses five MapStruct mappers, three status enums, and typed audit dashboard summaries.
- Ingestion now uses six MapStruct mappers, nine observed-state/file-format enums, and typed dashboard/bulk-upload responses. Storage references remain excluded from responses.
- All 38 Reconciliation routes (4.1–4.38) now use typed contracts and seven dedicated domain controllers/services. The generic dispatcher and its unused generic operation service/request were removed. DQ access is bank-scoped; state changes use trusted actors and audit records; approval enforces maker-checker.
- Reconciliation and DQ execution deliberately remain `BLOCKED` where approved source data, file contents, matching rules, tolerances, or regulatory criteria are unavailable. Variance analysis uses the existing explicit amount and exact-zero classification; it does not invent a threshold.
- Investigation assignment is restricted to the authenticated user because no approved identity-directory/employee-eligibility contract exists. SQL scripts for approval uniqueness and investigation optimistic locking are prepared but not executed; existing duplicates must be resolved before applying the unique index.
- Reporting and Notification still require typed domain workflow refactors; Calculation's 31 routes have been refactored.
- All seven business services still need a consolidated review of exception usage, resilience, API schema, and architecture boundaries. Remaining Identity work is outstanding.
- Full Phase 21 domain mapping, remaining generic-response cleanup in Reporting/Notification, exception/resilience review, architecture checks, and coverage targets remain outstanding.
- SMTP delivery remains outstanding; PostgreSQL runtime/schema verification is documented as complete in Phase 22. Current coverage counters are in `docs/JACOCO_AGGREGATE_COVERAGE_REPORT.md`; a generated aggregate HTML report is not configured. Reconciliation route details are in `docs/RECONCILIATION_SERVICE_API_MATRIX.md`.
- See `docs/PHASE_21_IMPLEMENTATION_REPORT.md` for verified scope and remaining work.

## Phase 22

Status: IN PROGRESS / PARTIAL. PostgreSQL connectivity, Hibernate validation, Eureka registration, service health/readiness, Gateway Swagger, and all seven provider OpenAPI documents were verified in an earlier runtime revision. The current source was not deployed to that runtime. Login and authenticated workflows remain unverified; the current database still has 80 tables and no development users/banks/role grants.

- Added HKDF-SHA256 derivation from private `BASELTRACK_SECRET`. The master is not exported to Java. Derived JWT material is restricted to Identity and API Gateway; internal keys are target-specific and delivered only to the caller/receiver that needs them.
- Corrected Identity-to-Configuration and Calculation-to-Reconciliation verification so each receiver validates the caller-target key instead of incorrectly using its Gateway key.
- Standardized local application database credentials to one `DB_USERNAME`/`DB_PASSWORD` across seven schemas. The user confirmed the configured `postgres` superuser for local startup; this is a substantial local-only privilege risk. The shared-account grant script was not used.
- Read-only PostgreSQL checks succeeded before and after initialization. The approved transaction created seven schemas and 80 tables; the initial catalog held five reference roles and 93 permissions before the later approved migration increased it to 103 (101 active). One password-policy row and seven Configuration modules are present. No employees, banks, or role grants were created.
- Added the missing 14 entity tables; the earlier static comparison found 80 JPA mappings to 80 tables. The current Reporting source adds three workflow tables; the unapplied migration targets 83.
- Added and ran the initial 23-script transactional initializer after explicit approval; the current entrypoint contains 24 scripts. The RBAC migration was separately approved, applied transactionally, and verified.
- Startup scripts now reuse healthy Eureka, launch services as tracked Java processes with persistent logs, wait for health/readiness and Eureka registration, and start business services sequentially with Calculation after Reconciliation and Gateway last. Final verification: Eureka PID 2996 is healthy; all eight expected registrations are UP; all eight health/readiness probes are UP; Gateway Swagger and all seven provider OpenAPI documents return HTTP 200.
- Runtime discovery exposed and fixed public health/docs path handling in the Gateway, and a missing Actuator mail-health setting for the disabled SMTP integration. Both changes were tested and rebuilt before the final runtime check.
- Environment-loader verification confirms API Gateway and Eureka do not receive database credentials, including inherited DB variables.
- Local Eureka credentials are no longer required. Business-service security remains enabled.
- Added an opt-in, local-profile employee initializer for EMP1001–EMP1011. It BCrypt-encodes credentials, validates the configured password policy, resolves only approved active bank codes, uses approved email/permission mappings, and does not change existing users or roles.
- Separated Maven classes and generated annotations under `target/maven-build` while retaining normal JAR, test-report, and coverage locations.
- The repository contains no frontend sources or package manifest; frontend permission filtering cannot be implemented here.
- Employee emails/bank-code assignments and non-Super-Admin role-permission mappings are not present. The seed remains disabled and requires those values privately. See `docs/RBAC_PERMISSION_MATRIX.md` and `docs/SWAGGER_RUNTIME_CREDENTIAL_CHECKLIST.md`.
- Added distinct calculation-approval, report-lifecycle, report-request-cancel, and workflow-stage permissions at Gateway and Reporting service boundaries. The Identity catalog now has 103 rows (101 active); the approved migration marked broad `REPORT_UPDATE` and `WORKFLOW_UPDATE` inactive and was verified. Exact new report/workflow role grants remain unapproved.
- The pasted default employee password does not meet the currently seeded 12-character minimum. Supply a new local password that meets the database policy; do not reuse exposed credentials.
- Workflow ownership/timing conflicts and unapproved financial/regulatory data remain blocked rather than being guessed.
- Fresh full-reactor `mvn verify -Dspring-boot.repackage.skip=true` passed 2,412 tests with zero failures, errors, or skips. Repackaging was skipped because the healthy Gateway process was using its existing JAR; no services were stopped or restarted. JaCoCo is 43.89% line and 27.92% branch, below targets. See `docs/JACOCO_AGGREGATE_COVERAGE_REPORT.md`.
- Focused post-RBAC-change tests passed before the latest full-reactor run: Gateway 21, Identity 368, Calculation 309, and Reporting 390.
- See `docs/PHASE_22_IMPLEMENTATION_REPORT.md`.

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
- Current aggregate coverage: 43.89% line, 27.92% branch; the 95% / 90% targets are not met.
- Read-only local database connectivity, the approved 7-schema/80-table initialization, and runtime schema validation for all seven services are verified.
- No Docker/Podman, Compose, Jenkins, registry, or deployment commands were executed.

## API status

> Historical route-position classifications from an earlier baseline; they are not current
> implementation or runtime verification. The count of 242 represents route positions, not
> generated OpenAPI operations. See `docs/API_TRACEABILITY_MATRIX.md` for the status boundary.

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

- Latest full-reactor `mvn verify -Dspring-boot.repackage.skip=true` passed across all nine applications: 2,412 tests, zero failures/errors/skips. Current line/branch coverage is 43.89% / 27.92%, below the required 95% / 90%. See `docs/JACOCO_AGGREGATE_COVERAGE_REPORT.md`.
- The approved PostgreSQL initializer committed; read-only checks confirm seven schemas, 80 tables, 103 permission rows (101 active), and expected reference rows. Hibernate validation passed on startup for all seven services.
- Eureka and all eight applications are currently healthy/registered; Swagger/OpenAPI is verified. Authenticated business workflows and data-dependent Feign calls remain unverified pending approved account/bank/role data.
- Calculation remains fail-closed until approved financial input provenance, module policies/versions, and an ingestion eligibility contract are provided. Reconciliation API 4.18 itself currently reports `BLOCKED`.
- Reporting workflow controls are implemented in source, but generation, export, employee assignment, query delegation, and live workflows remain blocked by missing approved upstream contracts, renderer, schema migration, and provisioning. Notification and external provider integrations remain incomplete.
- SMTP provisioning, initial administrator/bank/role data, and production credentials require approved private configuration.

## Next phase

Keep the historical healthy runtime undisturbed. Obtain separate database/provisioning authorization and approve the Reporting-to-Calculation and Reporting-to-Identity contracts before authenticated end-to-end verification. Do not start Phase 21R3/R4 or claim Phase 22 end-to-end completion before these blockers and coverage targets are complete.
