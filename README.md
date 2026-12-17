# BaselTrack backend
Complete multi-module baseline using Java 21, Spring Boot 4, Spring Cloud Gateway, Eureka, OpenFeign, PostgreSQL schemas, Swagger/OpenAPI, Actuator, logging, HS256 JWT validation at the gateway and signed trusted-header authentication downstream.

## Start
1. Preserve `.env`; copy `.env.example` only when `.env` does not exist. Keep credentials and the Base64 `BASELTRACK_SECRET` private.
2. The current local database is already initialized. **Do not rerun the baseline database initializer.** For a new local or remote database, follow the [runbook index](docs/runbooks/README.md).
3. Run `mvn clean verify` for a fresh build and test.
4. For normal local startup, run `.\scripts\local\04-start-services.ps1`. For an approved remote development database, configure the ignored `.env.remote` and run `.\scripts\remote\02-start-services.ps1`.
5. Eureka: `http://localhost:8761`; gateway Swagger: `http://localhost:8080/swagger-ui/index.html`.

The actual `.env` is ignored by Git and must never be committed. The loader derives `JWT_SECRET` from `BASELTRACK_SECRET` and loads one separate `SERVICE_SIGNING_SECRET` for the Gateway and all business services. It does not pass the JWT master key to Java or database credentials to Gateway/Eureka. All seven business services use the one configured local database account across seven schemas. The user confirmed the `postgres` superuser for local use; this remains a significant risk and must not be used in production. Local Eureka security is disabled by default; keep the registry on a trusted network.

## Deployment preparation

Nine Dockerfiles, one external-database-only `docker-compose.yml`, one Windows Jenkinsfile and source coverage scripts are prepared under the repository. Container build, image push and deployment stages are disabled by default. Do not execute Docker, Podman or Jenkins for local development unless explicitly approved.

The separate Stage CI/CD workflow, its opt-in deployment controls, ports, credentials and prerequisites are documented in [deployment/stage/README.md](deployment/stage/README.md).

## Security configuration

- A Base64-encoded `BASELTRACK_SECRET` has at least 256 bits of entropy. HKDF-SHA256 derives `JWT_SECRET`, shared only by `identity-service` and `api-gateway`. A separate Base64 `SERVICE_SIGNING_SECRET` of at least 256 bits is shared by the Gateway and all business services for internal HMAC signatures.
- Access tokens use HS256 and require issuer, audience, expiration, subject, `type`, `userId`, `sessionId`, `roles`, `permissions`, and `bankIds`.
- The gateway is the only external JWT validation point. It removes client-supplied identity headers and forwards signed trusted headers.
- Internal signatures bind method, path, target, caller, timestamp, nonce, correlation ID, and identity claims. Requests expire after five minutes and nonces are replay-protected.
- Because every business service has the shared signing key, a compromised service can forge signatures identifying another allowed internal caller. Caller allowlists and network controls remain important, but the key no longer provides cryptographic service-to-service isolation.
- Business services do not validate JWTs. They verify internal signatures, construct `Authentication`, and apply URL and method authorization.
- The gateway is the only supported client entry point. Business-service ports should stay private; the container deployment publishes only the gateway port. Local health endpoints remain available for developer and process checks.
- Service Swagger UIs are disabled. The gateway aggregates the seven OpenAPI documents and signs those internal documentation requests; direct service OpenAPI and Swagger requests require a valid gateway signature. Keep `SWAGGER_ENABLED=false` outside environments where API documentation is approved.
- Eureka is a control-plane registry, not a public API and must not be routed through the gateway. Local Eureka security is disabled for development convenience; keep it on a trusted local network. Enable `EUREKA_SECURITY_ENABLED=true` with unique registry credentials and authenticated client `EUREKA_URL` values in shared/non-local environments.
- Never log or expose either secret or any access/refresh token.

## Administrator-issued OTPs

Administrators can generate 1-100 purpose-specific one-time codes per employee using `POST /api/auth/admin/otp/generate`. Login codes and password-reset codes are separate. The authorized response displays plaintext codes once for secure manual distribution; Identity stores only BCrypt hashes. OTPs expire according to `LOGIN_OTP_EXPIRATION_MS` or `PASSWORD_RESET_OTP_EXPIRATION_MS`. Expired unused rows are removed by a scheduled cleanup job (hourly by default); used and revoked lifecycle metadata is retained. `ACCESS_CODE_CLEANUP_INTERVAL_MS` controls the cleanup interval. Login with an OTP uses `POST /api/auth/login/otp`; password reset uses the separate `PASSWORD_RESET` purpose and `/api/auth/forgot-password/verify`. No automatic email/SMS delivery is configured.

## Application logging

All nine applications use the same safe console log format with correlation, trusted identity, and scheduled-job context. Console output is the production default; see [the centralized logging guide](docs/CENTRALIZED_LOGGING.md) for correlation IDs, Feign logging, MDC cleanup, and optional rolling files.

## Readiness and validation

The repository's [implementation status](IMPLEMENTATION_STATUS.md) is a dated
historical checkpoint, not a live health or production-readiness guarantee.
Use the local or remote runbook for the selected database and verify the
running services in that environment. The detailed Swagger guide contains a
historical API snapshot; live Gateway Swagger is authoritative. Production
readiness and external integrations require separate approval and validation.

Prepared scripts:

- Local and remote setup, run order, and Swagger API inputs: [runbook index](docs/runbooks/README.md).
- Current Swagger login/OTP/reset request examples: [authentication and OTP guide](docs/api/AUTHENTICATION_AND_OTP.md).
