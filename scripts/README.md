# BaselTrack scripts

Start with the environment-specific runbook:

- [Local PostgreSQL and service workflow](../docs/runbooks/local/README.md)
- [Remote development PostgreSQL workflow](../docs/runbooks/remote/README.md)
- [Swagger login, OTP, and password reset](../docs/api/AUTHENTICATION_AND_OTP.md)

Use only the numbered entrypoints under `scripts/local/` or `scripts/remote/`
for setup and application startup. The root-level PowerShell files are
implementation helpers, database diagnostics, or CI/Stage scripts; they are
not alternative setup workflows. Do not execute baseline schema setup more
than once per database.
