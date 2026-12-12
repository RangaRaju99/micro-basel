# Password Management Standard

Password policy is database-backed. Passwords are BCrypt encoded and history hashes are never
returned. Reset tokens are generated from cryptographically secure random bytes, hashed at rest,
expiring, single-use, and consumed under a pessimistic lock.

Identity Service can send password-reset messages through Gmail SMTP when `MAIL_ENABLED=true` and
the configured sender, App Password, and `PASSWORD_RESET_URL` are supplied. Email is disabled by
default; the application does not send mail during startup. When disabled, the forgot-password
operation returns a generic `503 SERVICE_UNAVAILABLE` before looking up an account. When enabled,
the request uses the email address stored on the matching account, and the token is not returned
or logged. Provider failures are logged without message content and do not report provider
acceptance to the caller.

SMTP delivery and the configured reset-page route have not been verified. Use only a reset URL
that is actually served by the approved frontend. Initial credential provisioning is not
implemented; created users remain in a non-login-ready state until an approved provisioning
process is available.
