# API Gateway

The gateway validates HS256 access tokens, verifies current sessions with Identity Service, applies
permission-based authorization, removes client identity headers, signs trusted downstream headers,
and routes through Eureka/LoadBalancer.

Only login, refresh, forgot-password, reset-token validation, and reset-password are public.

**Ownership:** Infrastructure component. The supplied ownership matrix does
not assign an API Gateway owner; see the [ownership matrix](../project/TEAM_OWNERSHIP.md).

**Responsibilities:** Owns the external request boundary, JWT validation,
URL-level authorization, trusted identity forwarding, route selection, and
consistent gateway error responses. Business services continue to enforce
their own method-level authorization.
