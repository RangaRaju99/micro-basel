# Eureka Server Configuration

Eureka Server is a standalone infrastructure application on port 8761. It does not register with
itself, fetch peer registry data, or require PostgreSQL.

## Security

Local development defaults to `EUREKA_SECURITY_ENABLED=false`, so no Eureka username or password
is required. The registry should remain bound to a trusted local network.

For a restricted deployment that explicitly enables registry security, set
`EUREKA_SECURITY_ENABLED=true` and provide `EUREKA_USERNAME` and `EUREKA_PASSWORD` through a
private environment source. The dashboard and registry endpoints then require HTTP Basic
authentication. Health liveness/readiness probes remain public; info and metrics require the
`REGISTRY` role. HTTP Basic requires TLS outside local development.

## Runtime settings

- `eureka.server.enable-self-preservation=true`
- Configurable host, port, and defaultZone
- Explicit standalone registration/fetch settings
- Actuator health, info, metrics, liveness, and readiness

## Verified runtime

The current local configuration is covered by a test asserting that the registry endpoint is
available without credentials. Live Eureka startup has not been verified in this phase.
