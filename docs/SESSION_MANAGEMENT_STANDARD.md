# Session Management Standard

Sessions use UUID identifiers, expiration, status, logout/revocation timestamps, and refresh-token
hash references. Refresh tokens are rotated atomically with a pessimistic token lock and replay
family revocation. Session validation is available through the signed internal endpoint
`POST /internal/auth/sessions/validate`.
