# Gateway Filter Chain

1. Correlation ID filter validates/generates `X-Correlation-Id`.
2. Spring Security extracts a bearer token.
3. `JwtAuthenticationFilter` validates HS256 claims.
4. Protected requests call Identity Service session verification.
5. Current roles, permissions, and banks are installed in reactive SecurityContext.
6. `GatewayAuthorizationManager` applies deny-by-default permission rules.
7. Reserved client identity headers are removed.
8. Targeted HMAC-SHA256 trusted headers are generated.
9. Gateway routes through Eureka/LoadBalancer.

Public authentication endpoints skip session verification but still receive signed internal provenance.
