# Security Analysis

> **Historical findings warning:** This document's gap lists and critical vulnerabilities were
> written before the subsequent identity, Gateway, and Phase 22 security changes. Do not treat
> those historical claims as a current source assessment. Current implemented configuration and
> verification boundaries are recorded in `docs/PHASE_22_IMPLEMENTATION_REPORT.md`,
> `docs/GATEWAY_AUTHORIZATION_MATRIX.md`, `docs/RBAC_PERMISSION_MATRIX.md`, and
> `docs/INTERNAL_AUTHENTICATION_CONTRACT.md`. Live database and end-to-end Swagger authorization
> remain unverified.

## JWT implementation

The gateway uses JJWT to validate HS256 tokens with a Base64-decoded secret. It checks signature, expiration, issuer, audience, token type, subject, and required lists/claims. Identity Service has a dedicated HS256 token issuer with the same claims. This is a positive implementation and no RSA/RS256 configuration was found.

### Gaps

- No active-session lookup occurs in the gateway.
- Disabled, locked, or revoked users are not checked against persisted identity state.
- Refresh tokens are not persisted or rotated.
- Logout does not revoke a session or refresh token.
- The identity-service login flow does not authenticate credentials.
- JWT secret placeholders are not startup-validated beyond minimum decoded length.
- The gateway's JWT filter is also applied to public routes and emits signed headers with empty identity values.

## Gateway security

The gateway uses a reactive `SecurityWebFilterChain`, removes Authorization and identity headers, and signs trusted downstream headers. It has:

- Reactive Spring Security.
- URL-level RBAC patterns.
- HS256 validation.
- Signed trusted headers.
- Correlation ID propagation.
- Correct removal of original JWT before forwarding.

### Critical gaps

- Public authentication routes are permitted by the gateway but the downstream identity filter rejects requests lacking identity headers.
- RBAC mappings are broad and do not match all 242 endpoint-specific roles and permissions.
- No authentication entry point or access-denied handler returns the standard API response.
- No gateway-side session-state check exists.
- CORS configuration is not fully verified.
- Downstream failure handling is not standardized.

## Distributed security

Business services verify HMAC-SHA256 signatures, timestamps, targets, callers, and nonces. They construct `Authentication` and populate `SecurityContextHolder`.

### Gaps

- Replay caching is process-local and disappears on restart or across replicas.
- Caller authorization is not target-specific; every known service name is accepted by each receiver.
- The filter currently allows public paths to bypass signature verification.
- Method-level authorization is largely absent because generic controllers use only `isAuthenticated()`.
- Bank access is propagated but not enforced in services or repositories.
- Permission authorities are added, but no permission-based authorization is present.
- No direct-service network isolation is enforced by application configuration.

## Identity/session management

`UserSession` and `PasswordResetToken` contain only an ID. `Login`, `PasswordPolicy`, and `Role` are placeholders. No password hashes, failed attempts, lockout timestamps, refresh-token hashes, expiration, revocation, or reset-token hashes exist.

## Critical vulnerabilities

1. Authentication routes cannot complete end-to-end.
2. Revoked sessions remain usable until access-token expiry because gateway session state is not checked.
3. Refresh-token rotation and logout revocation are absent.
4. Generic `isAuthenticated()` authorization does not enforce documented roles or permissions.
5. Bank IDs are forwarded but not enforced.
6. Direct service calls require signatures, but there is no distributed replay store or per-caller credential separation.

## Required remediation order

1. Implement identity persistence and authentication.
2. Implement sessions and refresh-token rotation.
3. Add gateway session verification.
4. Split public and protected downstream security flows.
5. Add exact endpoint RBAC and method-level authorization.
6. Add bank-level repository/service checks.
7. Add distributed replay protection and caller-specific credentials.

## Phase 9 gateway security

The gateway validates HS256 JWTs and current session state, applies permission-based
authorization, removes client identity headers, and signs receiver-specific trusted headers.
External JWTs are not forwarded. Live distributed authorization remains blocked by unavailable
database-backed services.

## Phase 7 registry security

Eureka registry access is protected by environment-configured HTTP Basic credentials and the
`REGISTRY` role. Health probes are public; info, metrics, dashboard, and registry APIs require
authentication. CSRF is ignored only for `/eureka/**`. Registry credentials are not reused for JWT,
internal signing, or business authentication.

## Phase 8 identity security

Identity Service issues HS256 access tokens, hashes refresh/reset tokens, uses BCrypt passwords,
maintains sessions and refresh families, rejects forged trusted headers, constructs authenticated
principals, and applies permission/bank checks. Secure password delivery and initial administrator
provisioning remain blocked.
