# Phase-Wise Implementation Plan

## Phase 1 — Analysis

Status: complete. Deliverables are in `docs/` and `IMPLEMENTATION_STATUS.md`.

## Phase 2 — Structure and Maven

Status: complete.

- Root `pom.xml` configures compiler, Surefire, Failsafe, and JaCoCo.
- All nine modules and `com.baseltrack` packages are preserved.
- Empty gateway package-info-only packages were removed.
- Service-level POMs retain only required dependencies and add Spring Security Test.
- API Gateway includes LoadBalancer and Reactor Test.
- Java 17 compilation, dependency resolution, and clean verification pass.

## Phase 3 — Database

- Create schema-specific SQL files and explicit execution order.
- Replace generic entities and migrations with domain entities.
- Add constraints, indexes, relationships, and seed data.
- Change `ddl-auto=update` to migration-controlled `validate`.
- Add service-specific database credentials and permissions.

## Phase 4 — ApiResponse

- Create one `com.baseltrack.response.ApiResponse<T>` in every service or a deliberately duplicated independent module? No shared module is allowed; each service must own its contract.
- Remove `dto/response/ApiResponse` and `ApiErrorResponse` duplicates.
- Add consistent success/error builders.
- Preserve native formats for downloads, 204, Swagger, Actuator, and Eureka.

## Phase 5 — Exceptions and validation

- Implement custom exceptions and complete handlers.
- Add operation-specific request DTOs and validation.
- Add cross-field, pagination, file, and financial validation.
- Map security errors through gateway/service handlers.

## Phase 6 — Logging and Actuator

- Add `logback-spring.xml` to all services.
- Standardize MDC and trace propagation.
- Restrict management endpoints and expose database health.
- Add structured security and Feign logs without secrets.

## Phase 7 — Eureka

- Add Eureka security where required.
- Verify registration and health.
- Add service-level startup and runtime tests.

## Phase 8 — Identity

- Implement 35 APIs with dedicated controllers/services/entities.
- Add user, role, permission, bank, bank access, password history, refresh token, and session persistence.
- Implement BCrypt, account lockout, password recovery, refresh rotation, logout, and session revocation.
- Implement only the access-token issuer; gateway remains the JWT validator.

## Phase 9 — Gateway and distributed security

- Split public and protected downstream flows.
- Add exact endpoint RBAC and gateway session verification.
- Add reactive error handlers.
- Verify trusted-header signing and original-JWT removal.
- Add service-specific caller policies and distributed replay protection.

## Phase 10 — Configuration

- Implement 30 APIs and audit functionality.
- Add code/module/configuration/history/audit entities and repositories.
- Implement upload/export and audit delivery.

## Phase 11 — Ingestion

- Implement 35 APIs, file safety, scheduling, submissions, retry, reprocessing and downloads.
- Add a real malware-verification policy or explicit quarantine state.

## Phase 12 — Reconciliation

- Implement 38 APIs, validation, reconciliation, variance, issues, investigations and approvals.
- Add reporting-readiness and validated risk-input contracts.

## Phase 13 — Calculation

- Implement 31 APIs and approved Basel formulas.
- Add reproducible calculations, audit, approval, locking, snapshots and dependency verification.
- Block calculations when required formulas or inputs are unavailable.

## Phase 14 — Reporting

- Implement 41 APIs, report generation, templates, workflows, documents, approval and export.
- Integrate approved calculation and readiness data.

## Phase 15 — Notification and queries

- Implement 32 APIs, query lifecycle, assignments, attachments, notifications and aging reports.
- Add database-backed notifications and scheduler checks.

## Phase 16 — Feign

- Define real service contracts.
- Add error decoders, timeout/retry/circuit-breaker policy and idempotency.
- Remove unnecessary clients and avoid circular dependencies.

## Phase 17 — Swagger

- Add complete OpenAPI metadata and bearer security scheme.
- Add module tags and schemas.
- Verify gateway aggregation and protected Swagger calls.

## Phase 18 — Tests and coverage

- Add meaningful behavioral tests to the target distribution.
- Add security, validation, database, state transition, file, calculation and Feign tests.
- Configure JaCoCo and meet meaningful coverage targets.

## Phase 19 — Environment and CI

- Audit `.env`, Git ignore, Docker and Jenkins.
- Keep Docker inactive.
- Add Maven-only Jenkins stages and credentials handling.

## Phase 20 — End-to-end verification

- Start services in dependency order.
- Verify PostgreSQL, Eureka, gateway, Swagger, workflows, logout/revocation and health.
- Record actual results without fabrication.

## Phase 22 — Employee-based regulatory workflows

Status: in progress. Preserve Reconciliation 21R1 and Calculation 21R2; remaining Phase 21 work
stays deferred. Phase 22 work is limited to behavior supported by approved contracts and data.
Financial policy, employee emails/bank assignments, role-permission mappings, and ambiguous
workflow ownership must be supplied or remain blocked.

Completed groundwork and blockers are tracked in `docs/PHASE_22_IMPLEMENTATION_REPORT.md`.
