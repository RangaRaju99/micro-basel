# Environment Configuration Guide

Keep an existing `.env` intact. Copy `.env.example` only when no `.env` exists. Spring Boot does not automatically load root `.env`; use the PowerShell startup scripts, which load values for the target process.

Required categories:

- PostgreSQL URL and one local application username/password shared by all seven service schemas.
- `BASELTRACK_SECRET`, JWT issuer, audience, and expiration.
- Eureka URL; local Eureka credentials are disabled by default.
- Active caller-to-target signing keys are derived in memory from the master secret.
- CORS origins.
- Feign timeout and outbox settings.
- Swagger enablement.
- Optional Identity Gmail delivery: `MAIL_ENABLED=false` by default, `MAIL_USERNAME`, `MAIL_PASSWORD`
  (Google App Password only), and `PASSWORD_RESET_URL` when email is enabled.

`BASELTRACK_SECRET` is never exported to Java or to a container. Only the derived JWT key reaches
Identity and API Gateway; each other service receives only its active internal signing keys.
Keep secrets in `.env` or environment-specific Jenkins credentials and never commit the actual
`.env`. The Podman preparation script creates short-lived, ACL-restricted per-service env files;
the JWT key is never placed in the other services' runtime environment.

Podman's non-secret settings belong in `deployment/podman/dev.env` and
`deployment/podman/stage.env`, copied from their examples. Set `CONTAINER_DB_HOST` to a host
reachable from the Podman network. The database is external and is not initialized by the
deployment files. Configure an approved registry before building or pushing images. DEV and STAGE
use separate Compose project names; their default loopback Gateway ports are 8080 and 8180.

Gmail settings are Identity-only and do not trigger a connection at startup. `MAIL_ENABLED` must
be explicitly enabled and `MAIL_USERNAME`/`MAIL_PASSWORD` must be configured privately; use a
Google App Password. A TCP reachability check does not validate SMTP credentials or delivery.
