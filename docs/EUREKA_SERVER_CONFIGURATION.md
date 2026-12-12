# Eureka Server Configuration

Eureka Server is a standalone infrastructure application on port 8761. It does not register with
itself, fetch peer registry data, or require PostgreSQL.

## Security

`EUREKA_USERNAME` and `EUREKA_PASSWORD` are required. The dashboard and registry endpoints require
HTTP Basic authentication. Health liveness/readiness probes remain public; info and metrics require
the `REGISTRY` role. CSRF is disabled only for `/eureka/**` because machine clients do not use browser
tokens.

HTTP Basic over plain HTTP does not encrypt credentials and is suitable only for restricted local
development. Deployments outside a trusted network require TLS and network restrictions.

## Runtime settings

- `eureka.server.enable-self-preservation=true`
- Configurable host, port, and defaultZone
- Explicit standalone registration/fetch settings
- Actuator health, info, metrics, liveness, and readiness

## Verified runtime

Standalone startup was verified with temporary environment-only credentials:

- Health: UP
- Dashboard: HTTP 200
- Unauthorized registry request: HTTP 401
- Authenticated registry request: HTTP 200
