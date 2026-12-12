# Internal Request Signing

Each active caller-to-target relationship receives a distinct HMAC-SHA256 key derived from
`BASELTRACK_SECRET` using an HKDF context containing the exact environment-variable name. The
master secret is never exported to an application process. The gateway signs method, path, query string,
target, caller, timestamp, nonce, user ID, username, roles, permissions, banks, session ID, and
correlation ID. Receiver verification uses constant-time comparison, timestamp freshness, target
binding, and nonce replay protection.

Internal signing keys are never `JWT_SECRET`. The PowerShell loader injects only keys required by
the selected service; values must not be committed or logged.
