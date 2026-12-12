# BaselTrack backend
Complete multi-module baseline using Java 17, Spring Boot 4, Spring Cloud Gateway, Eureka, OpenFeign, PostgreSQL schemas, Swagger/OpenAPI, Actuator, logging, HS256 JWT validation at the gateway and signed trusted-header authentication downstream.

## Start
1. Copy `.env.example` to a private `.env` and replace every placeholder.
2. Generate each secret independently with `openssl rand -base64 32`.
3. Export the variables before running Maven or the packaged JARs.
4. `mvn clean verify`
5. Start Eureka, then the business services, then the API gateway.
6. Eureka: `http://localhost:8761`, gateway Swagger: `http://localhost:8080/swagger-ui.html`, gateway health: `http://localhost:8080/actuator/health`.

The actual `.env` is ignored by Git and must never be committed or used in production. Only expose port 8080 and 8761 as needed; downstream ports are published only for local troubleshooting. Trusted headers are safe only on a private network.

## Deployment preparation

Nine Dockerfiles, one external-database-only `docker-compose.yml`, one Windows Jenkinsfile and source coverage scripts are prepared under the repository. Container build, image push and deployment stages are disabled by default. Do not execute Docker, Podman or Jenkins for local development unless explicitly approved.

## Security configuration

- `JWT_SECRET` is a Base64-encoded 256-bit-or-larger secret shared only by `identity-service` and `api-gateway`.
- Access tokens use HS256 and require issuer, audience, expiration, subject, `type`, `userId`, `sessionId`, `roles`, `permissions`, and `bankIds`.
- The gateway is the only external JWT validation point. It removes client-supplied identity headers and forwards signed trusted headers.
- `INTERNAL_SIGNING_SECRET` is separate from `JWT_SECRET` and is shared by the gateway and business services for HMAC-SHA256 request signatures.
- Internal signatures bind method, path, target, caller, timestamp, nonce, correlation ID, and all identity claims. Requests expire after five minutes and nonces are replay-protected.
- Business services do not validate JWTs. They verify internal signatures, construct `Authentication`, and apply URL and method authorization.
- Never log or expose either secret or any access/refresh token.

## Security lifecycle limitation
Runtime identity-session, password-reset delivery and live distributed authorization remain blocked by unavailable approved database and provisioning data. No production readiness claim is made.


## Basel IV API implementation

All 242 specified routes are mapped and configured with OpenAPI. Domain-specialized Basel formulas, malware scanning, regulatory filing adapters, SMTP/SMS providers and document rendering remain blocked until institution-approved rules and integrations are provided.

## Final readiness

- Maven build and 2,335 tests pass.
- Mandatory 95% line and 90% branch coverage gates are not met.
- PostgreSQL runtime, Eureka live startup, distributed Feign communication and end-to-end workflows remain blocked.
- Docker, Podman, Compose, Jenkins, registry and deployment execution remain disabled.

Prepared scripts:

- `scripts/check-db-readiness.ps1`
- `scripts/start-eureka.ps1`
- `scripts/start-business-services.ps1`
