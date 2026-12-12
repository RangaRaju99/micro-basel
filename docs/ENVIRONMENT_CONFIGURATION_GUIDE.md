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

`BASELTRACK_SECRET` is never exported to Java. Only the derived JWT key reaches Identity and API
Gateway; each service receives only its active internal signing keys. Keep secrets in `.env` or
Jenkins credentials and never commit `.env`. Gmail settings are Identity-only and do not trigger a
connection at startup. Live SMTP delivery has not been tested.
