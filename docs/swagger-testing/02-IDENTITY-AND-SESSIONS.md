# 02 — Identity and session checks

Use only a provisioned development account and the private password supplied through the approved
local process. Employee ID is the login username. The current local roles and bank scopes are
listed in [03 — RBAC and security](03-RBAC-AND-SECURITY.md).

## Login

Swagger operation: `POST /api/auth/login` (public).

```json
{
  "username": "EMP1001",
  "password": "REPLACE_WITH_PRIVATE_DEVELOPMENT_PASSWORD"
}
```

The response's `data` contains `accessToken`, `refreshToken`, `userId`, `username`, `role`,
`bankAccess` and `loginTime`. It does **not** contain a `sessionId` or a public permission/context
object. Treat both tokens as secrets. In Swagger **Authorize**, paste only `accessToken`; the
Bearer scheme adds `Bearer`.

## Session-aware tests

Perform these only when authorized to mutate authentication state, and keep the values in the
Swagger UI/private test runner:

1. Call a permitted read such as `GET /api/profile`; record status, not the token.
2. For session inspection, call `GET /api/sessions` if the account has `SESSION_READ`. Use the
   returned session ID for logout; do not invent one from the login response.
3. `POST /api/auth/refresh-token` rotates the refresh-token family. After a successful rotation,
   the old refresh token must not be reused.
4. `POST /api/auth/logout` requires `sessionId` in the request body and `SESSION_TERMINATE`.
   Verify that subsequent protected calls with the revoked session fail authentication.
5. Do not log out shared or production identities. Do not test replay against anyone else's token.

Fixture shapes are in `fixtures/login-request.example.json`,
`fixtures/refresh-token.example.json`, and `fixtures/logout-request.example.json`.

## Expected security outcomes

- Missing, invalid, expired or revoked bearer token on a protected operation: `401`.
- Valid identity but missing required permission or bank scope: `403`.
- Login failure must not disclose whether a password or employee identifier was correct.
- JWTs are HS256 signed and validated at the Gateway. Identity and Gateway alone receive the
  shared `JWT_SECRET`; other services do not validate client JWTs.
- Refresh rotation, expiry, issuer/audience checks, and revocation behavior are covered in the
  [Phase 22 verification report](../PHASE_22_IMPLEMENTATION_REPORT.md).

