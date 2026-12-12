# Internal Request Signing

The gateway uses a distinct Base64 key for every receiver. It signs method, path, query string,
target, caller, timestamp, nonce, user ID, username, roles, permissions, banks, session ID, and
correlation ID. Receiver verification uses constant-time comparison, timestamp freshness, target
binding, and nonce replay protection.

The signing key is never `JWT_SECRET`. Key values are supplied through environment variables and
must not be committed.
