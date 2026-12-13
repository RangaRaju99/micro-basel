# 03 — RBAC and security

## Current local identities

Eleven active development users and two active demo banks are already provisioned in the verified
local database. The values below identify test personas, not passwords:

| Employee ID | Role | Bank scope |
|---|---|---|
| `EMP1001` | Super Admin | `DEMO001`, `DEMO002` |
| `EMP1002` | Regulatory Admin | `DEMO001`, `DEMO002` |
| `EMP1003` | Data Operations Analyst | `DEMO001` |
| `EMP1004` | Data Quality Analyst | `DEMO001` |
| `EMP1005` | Regulatory Reporting Analyst | `DEMO001` |
| `EMP1006` | Risk Analyst | `DEMO001` |
| `EMP1007` | Finance Approver | `DEMO001` |
| `EMP1008` | Compliance Officer | `DEMO001` |
| `EMP1009` | Senior Manager | `DEMO001` |
| `EMP1010` | Auditor | `DEMO001`, `DEMO002` |
| `EMP1011` | Regulatory Reviewer | `DEMO001` |

IDs in another environment may differ. Obtain bank IDs from a permitted API response; do not
assume local numeric IDs. An authorized permission is not a substitute for bank access.

## Authorization behavior

- Gateway applies method/path authorization and returns `403` for missing permission, unmapped
  routes, or an unauthorized bank scope.
- Downstream services verify the signed internal request and apply their own method-level rules.
- `ROLE_ADMIN` is not a bypass for report workflow stages, maker-checker, or independent review.
  `Super Admin` is a development role name and must not be assumed equivalent to `ROLE_ADMIN`.
- `GET /api/roles` includes role permissions when the caller has `ROLE_READ`. There is no public
  permission-catalog or authorization-context API. Internal session-validation routes are not
  Swagger business APIs.
- Use [the Gateway matrix](../GATEWAY_AUTHORIZATION_MATRIX.md) and
  [the RBAC catalog](../RBAC_PERMISSION_MATRIX.md) for exact permission mappings.

## Trusted identity and JWT handling

- Algorithm: HS256 (HMAC-SHA256), symmetric key of at least 256 bits, represented as Base64.
- `JWT_SECRET`, expiration, issuer and audience are configured privately for Identity and Gateway.
- Never send the raw JWT to individual business services; Gateway validates it and forwards signed
  trusted identity context.
- Gateway removes untrusted identity/internal-signing headers before creating trusted headers.
  Never supply `X-User-Id`, `X-Roles`, `X-Permissions`, `X-Bank-Ids`, or internal signature
  headers in Swagger.
- Internal request signing uses a separate secret, not `JWT_SECRET`. Do not distribute either
  secret to business-service API callers.
- Do not log or publish passwords, access/refresh tokens, JWT secrets, signing secrets, or
  personally identifiable employee data.

## Safe negative tests

Use an account that legitimately lacks the permission to call a read-only endpoint and verify
`403`. Use a valid token with a bank outside that user's authorized scope only when the test
endpoint and data already exist. Never change identity headers to simulate another user.

