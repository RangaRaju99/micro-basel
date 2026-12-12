# Internal Authentication Contract

Protected Identity Service requests require the signed trusted headers documented in
`HeaderConstants`. The HMAC secret is separate from `JWT_SECRET`. Signatures bind method, path,
target, caller, timestamp, nonce, identity claims, and correlation ID.

The internal session endpoint is `POST /internal/auth/sessions/validate` and accepts
`sessionId` and `userId`. It returns a boolean validity result and is excluded from public
Gateway routing.

Phase 9 extends the response with `userId`, `username`, `sessionId`, `role`, `permissions`,
and `bankIds`. The gateway uses this current authorization context rather than stale JWT
authorities.
