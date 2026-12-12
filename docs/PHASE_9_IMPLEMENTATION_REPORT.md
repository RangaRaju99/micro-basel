# Phase 9 Implementation Report

## Implemented

- Reactive JWT authentication and current session verification.
- Current role, permission, and bank context from Identity Service.
- Permission-based deny-by-default Gateway authorization.
- Exact public authentication endpoints.
- Target-specific HMAC-SHA256 internal signing keys.
- Query-bound trusted request signatures.
- Client header removal and original JWT removal.
- Reactive session verification with timeout and fail-closed behavior.
- CORS configuration and discovery-based routing.
- Downstream security context and signed-header verification.
- Gateway security tests for JWT, session, authorization, and trusted headers.

## Blocked or unverified

- Live Identity Service session verification requires PostgreSQL and a running service.
- Actual Gateway registration and end-to-end routing require running Eureka and downstream services.
- Database-backed distributed replay storage remains deferred.
- Complete service-to-service caller-specific key rotation remains Phase 16.

## Verification

`mvn clean verify` passed.

- Full backend: 2,288 tests passed, 0 failures, 0 errors, 0 skipped.
- Aggregate line coverage: 26.35%.
- Aggregate branch coverage: 20.75%.
- API Gateway tests: 19.
- API Gateway line coverage: 63.42%.
- API Gateway branch coverage: 48.98%.

Live Gateway startup and live downstream session verification remain blocked by unavailable
database-backed Identity Service and downstream runtime. No database-changing SQL, Docker, or
Podman commands were executed.
