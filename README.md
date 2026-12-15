# BaselTrack backend
Complete multi-module baseline using Java 21, Spring Boot 4, Spring Cloud Gateway, Eureka, OpenFeign, PostgreSQL schemas, Swagger/OpenAPI, Actuator, logging, HS256 JWT validation at the gateway and signed trusted-header authentication downstream.

## Start
1. Preserve the existing private `.env`; copy `.env.example` only when `.env` does not exist.
2. Keep credentials and the Base64 `BASELTRACK_SECRET` private. Rotate any credentials disclosed in supplied reference material before use.
3. Read [the database readiness report](docs/DATABASE_READINESS_REPORT.md). The approved initialization has created seven schemas and 80 tables; no employees or banks have been seeded.
4. Do not rerun `.\scripts\initialize-baseltrack.ps1 -Approved` unless a further database change is explicitly approved.
5. Run `mvn clean verify` for a fresh build and test.
6. Eureka is healthy and ready on port 8761 (PID 2996); all eight clients are registered `UP`. Reuse it; do not restart it while healthy. `.\scripts\start-eureka.ps1` verifies/reuses the existing instance. `.\scripts\start-business-services.ps1` starts services sequentially, captures Java PIDs and persistent logs, waits for health/readiness and Eureka registration, and starts Gateway last. Employee seeding remains disabled and is not exposed by these launch scripts.
7. Eureka: `http://localhost:8761`; gateway Swagger: `http://localhost:8080/swagger-ui/index.html`. All seven service OpenAPI JSON documents were verified through Gateway.

The actual `.env` is ignored by Git and must never be committed. The loader derives separate JWT and caller-target keys from `BASELTRACK_SECRET`; it does not pass the master key to Java or database credentials to Gateway/Eureka. All seven business services use the one configured local database account across seven schemas. The user confirmed the `postgres` superuser for local use; this remains a significant risk and must not be used in production. Local Eureka security is disabled by default; keep the registry on a trusted network.

## Deployment preparation

Nine Dockerfiles, one external-database-only `docker-compose.yml`, one Windows Jenkinsfile and source coverage scripts are prepared under the repository. Container build, image push and deployment stages are disabled by default. Do not execute Docker, Podman or Jenkins for local development unless explicitly approved.

## Security configuration

- A Base64-encoded `BASELTRACK_SECRET` has at least 256 bits of entropy. HKDF-SHA256 derives `JWT_SECRET`, shared only by `identity-service` and `api-gateway`, and unique keys for active caller-target relationships.
- Access tokens use HS256 and require issuer, audience, expiration, subject, `type`, `userId`, `sessionId`, `roles`, `permissions`, and `bankIds`.
- The gateway is the only external JWT validation point. It removes client-supplied identity headers and forwards signed trusted headers.
- Internal HMAC-SHA256 signing keys are domain-separated from the JWT key and delivered only to the caller/receiver processes that require them.
- Internal signatures bind method, path, target, caller, timestamp, nonce, correlation ID, and all identity claims. Requests expire after five minutes and nonces are replay-protected.
- Business services do not validate JWTs. They verify internal signatures, construct `Authentication`, and apply URL and method authorization.
- The gateway is the only supported client entry point. Business-service ports should stay private; the container deployment publishes only the gateway port. Local health endpoints remain available for developer and process checks.
- Service Swagger UIs are disabled. The gateway aggregates the seven OpenAPI documents and signs those internal documentation requests; direct service OpenAPI and Swagger requests require a valid gateway signature. Keep `SWAGGER_ENABLED=false` outside environments where API documentation is approved.
- Eureka is a control-plane registry, not a public API and must not be routed through the gateway. Local Eureka security is disabled for development convenience; keep it on a trusted local network. Enable `EUREKA_SECURITY_ENABLED=true` with unique registry credentials and authenticated client `EUREKA_URL` values in shared/non-local environments.
- Never log or expose either secret or any access/refresh token.

## Application logging

All nine applications use the same safe console log format with correlation, trusted identity, and scheduled-job context. Console output is the production default; see [the centralized logging guide](docs/CENTRALIZED_LOGGING.md) for correlation IDs, Feign logging, MDC cleanup, and optional rolling files.

## Security lifecycle limitation
PostgreSQL connectivity, schema initialization, and the approved action-specific permission migration are verified. The development-access proposal authorizes its declared fixture only for the local `baseltrack` database; it was not applied in this code-only task. All eight applications are healthy/ready and registered with Eureka; Gateway Swagger and all seven OpenAPI definitions respond. Login and authorized business workflows remain unverified until the local fixture is provisioned and checked. Production and other database targets are excluded. Review [the RBAC matrix](docs/RBAC_PERMISSION_MATRIX.md) before provisioning. Mail/outbox remain disabled. No production readiness claim is made.


## Basel IV API implementation

All 242 specified routes are mapped and configured with OpenAPI. Domain-specialized Basel formulas, malware scanning, regulatory filing adapters, SMTP/SMS providers and document rendering remain blocked until institution-approved rules and integrations are provided.

## Current readiness

- Full reactor tests passed after the runtime/security fixes; see the Phase 22 report for the current count.
- Mandatory 95% line and 90% branch coverage gates are not met.
- The approved database initialization and live Hibernate schema validation are complete. Eureka registration and Swagger are verified; authenticated workflows and business-data-dependent Feign calls remain pending approved access data.
- Docker, Podman, Compose, Jenkins, registry and deployment execution remain disabled.

Prepared scripts:

- `scripts/check-db-readiness.ps1`
- `scripts/initialize-baseltrack.ps1` (requires explicit `-Approved`)
- `scripts/start-eureka.ps1`
- `scripts/start-business-services.ps1`
- `scripts/start-service.ps1`
