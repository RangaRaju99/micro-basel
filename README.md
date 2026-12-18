# BaselTrack backend

BaselTrack is a Java 17, Spring Boot 4 multi-module system with nine services,
external PostgreSQL schemas, Eureka, Swagger/OpenAPI, Actuator, and HS256
authentication at the API Gateway.

## Local setup

1. Copy [`.env.example`](.env.example) to `.env` if needed. Keep the actual file
   private; Git ignores it. Generate independent `JWT_SECRET` and
   `SERVICE_SIGNING_SECRET` values with `openssl rand -base64 32`.
2. Set the external database connection values in `.env`. PostgreSQL is not
   started by Compose. See the [database and startup runbook](docs/runbooks/DEVELOPMENT_DATABASE_AND_STARTUP.md)
   before first use or schema migration.
3. Build and deploy with Podman:

   ```powershell
   mvn -B clean package
   .\baseltrack.ps1 -Action Build -Environment Local
   .\baseltrack.ps1 -Action Deploy -Environment Local
   .\baseltrack.ps1 -Action SmokeTest -Environment Local
   .\baseltrack.ps1 -Action Verify -Environment Local
   ```

4. Manage the containers with `Status`, `Logs`, `Restart -Service identity-service`,
   `Cleanup`, or `Diagnostics` actions on the same entry point.
5. Eureka is at `http://localhost:8021`; Gateway Swagger is at
   `http://localhost:8020/swagger-ui/index.html`.

## Local and Stage deployment

Local and Stage share the root [Compose file](docker-compose.yaml) and nine
service definitions, using separate Compose projects. Port mappings are fixed:
Gateway 8020, Eureka 8021, Identity 8022, Configuration 8023, Ingestion 8024,
Calculation 8025, Reconciliation 8026, Reporting 8027, and Notification 8028.
Port 8029 is reserved. Restrict published ports with host firewall rules.

Compose reads `.env` (or Jenkins' `baseltrack-stage-env` Secret File) for
variable interpolation. This does not pass every value to every container:
`docker-compose.yaml` explicitly forwards only each service's required values.
`JWT_SECRET` reaches only Identity and Gateway; `SERVICE_SIGNING_SECRET` is
shared by all nine services. The registry credential is separate from the
environment file.

The [Jenkinsfile](Jenkinsfile) uses the existing `stage-environment` agent,
`container_registry` registry credential, and `baseltrack-stage-env` Secret
File. Stage deployment runs only after approval. Images are tagged from their
JAR, Dockerfile, and `.dockerignore`; matching images are reused and only
missing registry images are pushed. Stage redeployment removes only the
`baseltrack-stage` Compose project, without deleting volumes, images, or
database data. The [Stage deployment guide](docs/deployment/stage/STAGE_CI_CD_AND_DEPLOYMENT.md)
covers setup and troubleshooting.

Use the same variable names as [`.env.example`](.env.example) in Jenkins, with
Stage-specific values including `SPRING_PROFILES_ACTIVE=stage` and
`JPA_DDL_AUTO=validate`. Do not copy the Stage Secret File into the workspace
or repository.

The seven persistence services run schema-specific Flyway migrations at
startup. Local Hibernate `update` is a development convenience; Stage uses
`validate`. Existing databases created before Flyway require the documented
one-time, backup-first baseline adoption.

## Security configuration

- `JWT_SECRET` is a Base64-encoded key with at least 256 bits of entropy and is shared only by `identity-service` and `api-gateway`. A separate Base64 `SERVICE_SIGNING_SECRET` of at least 256 bits is shared by all nine application containers for internal HMAC signatures.
- Access tokens use HS256 and require issuer, audience, expiration, subject, `type`, `userId`, `sessionId`, `roles`, `permissions`, and `bankIds`.
- The gateway is the only external JWT validation point. It removes client-supplied identity headers and forwards signed trusted headers.
- Internal signatures bind method, path, target, caller, timestamp, nonce, correlation ID, and identity claims. Requests expire after five minutes and nonces are replay-protected.
- Because every business service has the shared signing key, a compromised service can forge signatures identifying another allowed internal caller. Caller allowlists and network controls remain important, but the key no longer provides cryptographic service-to-service isolation.
- Business services do not validate JWTs. They verify internal signatures, construct `Authentication`, and apply URL and method authorization.
- The gateway is the intended client entry point. Stage publishes all application ports, including Eureka, as explicitly requested; restrict access to those host ports with firewall/network ACL rules and do not route Eureka publicly. Local health endpoints remain available for developer and process checks.
- Service Swagger UIs are disabled. The gateway aggregates the seven OpenAPI documents and signs those internal documentation requests; direct service OpenAPI and Swagger requests require a valid gateway signature. Keep `SWAGGER_ENABLED=false` outside environments where API documentation is approved.
- Eureka is a control-plane registry, not a public API and must not be routed through the gateway. Local Eureka security is disabled for development convenience; keep it on a trusted local network. Enable `EUREKA_SECURITY_ENABLED=true` with unique registry credentials and authenticated client `EUREKA_URL` values in shared/non-local environments.
- Never log or expose either secret or any access/refresh token.

## Administrator-issued OTPs

Administrators can generate 1-100 purpose-specific one-time codes per employee using `POST /api/auth/admin/otp/generate`. Login codes and password-reset codes are separate. The authorized response displays plaintext codes once for secure manual distribution; Identity stores only BCrypt hashes. OTPs expire according to `LOGIN_OTP_EXPIRATION_MS` or `PASSWORD_RESET_OTP_EXPIRATION_MS`. Expired unused rows are removed by a scheduled cleanup job (hourly by default); used and revoked lifecycle metadata is retained. `ACCESS_CODE_CLEANUP_INTERVAL_MS` controls the cleanup interval. Login with an OTP uses `POST /api/auth/login/otp`; password reset uses the separate `PASSWORD_RESET` purpose and `/api/auth/forgot-password/verify`. No automatic email/SMS delivery is configured.

## Application logging

All nine applications use the same safe console format and write one
`stdout.log` per application, replaced on each start. The container copy is
under its configured `LOG_DIR`; local direct-JVM runs use `logs/<service>/`.
Use the `Logs` or `Diagnostics` action to read redacted Podman output. See the
[logging guide](docs/operations/LOGGING_AND_DIAGNOSTICS.md).

## Documentation

Detailed guides are grouped under [`docs/`](docs/): API guides, database
instructions, deployment, operations, runbooks, service overviews, and project
status. This root README remains the repository landing page.

## Readiness and validation

The repository's [implementation status](docs/project/IMPLEMENTATION_STATUS.md) is a dated
historical checkpoint, not a live health or production-readiness guarantee.
Use the development runbook for the selected database and verify the running
services in that environment. The detailed Swagger guide contains a
historical API snapshot; live Gateway Swagger is authoritative. Production
readiness and external integrations require separate approval and validation.
The current boundaries between API-level checks and the blocked regulatory
business workflow are documented in
[Workflow and E2E status](docs/api/WORKFLOW_AND_E2E_STATUS.md). Health and
routing smoke tests do not establish end-to-end business processing.

Prepared scripts:

- First-time and repeat setup, local/remote target switching, and one-service restart: [development runbook](docs/runbooks/DEVELOPMENT_DATABASE_AND_STARTUP.md).
- Current Swagger login/OTP/reset request examples: [authentication and OTP guide](docs/api/AUTHENTICATION_AND_OTP.md).
- Full API execution sequence: [Swagger API execution guide](docs/api/SWAGGER_API_EXECUTION_GUIDE.md).
- Current workflow integrations and E2E test limits: [workflow and E2E status](docs/api/WORKFLOW_AND_E2E_STATUS.md).
