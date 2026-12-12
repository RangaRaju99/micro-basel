# Gateway JWT Validation

The gateway uses the shared `JWT_SECRET` only for HS256 validation. It requires issuer, audience,
expiration, subject, `type=access`, `userId`, `sessionId`, `roles`, `permissions`, and `bankIds`.
Algorithm confusion and malformed claims are rejected. The original Authorization header is removed
before downstream forwarding.
