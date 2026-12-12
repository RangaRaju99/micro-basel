# Environment Configuration Guide

Copy `.env.example` to `.env` only when `.env` does not already exist. Spring Boot does not automatically load root `.env`; Jenkins and local launch scripts must set process environment variables explicitly.

Required categories:

- External PostgreSQL URL and service-specific usernames/passwords.
- JWT issuer, audience, expiration and secret.
- Eureka credentials and URL.
- Gateway-to-service signing keys.
- Caller-to-target signing keys for future Feign relationships.
- CORS origins.
- Feign timeout and outbox settings.
- Swagger enablement.
- Optional Identity Gmail delivery: `MAIL_ENABLED=false` by default, `MAIL_USERNAME`, `MAIL_PASSWORD`
  (Google App Password only), and `PASSWORD_RESET_URL` when email is enabled.

Keep secrets in environment variables or Jenkins credentials. Never commit `.env`.
The Gmail settings do not trigger a connection at startup. Live SMTP delivery has not been tested.
