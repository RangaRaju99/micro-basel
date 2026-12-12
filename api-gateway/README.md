# API Gateway

The gateway validates HS256 access tokens, verifies current sessions with Identity Service, applies
permission-based authorization, removes client identity headers, signs trusted downstream headers,
and routes through Eureka/LoadBalancer.

Only login, refresh, forgot-password, reset-token validation, and reset-password are public.
