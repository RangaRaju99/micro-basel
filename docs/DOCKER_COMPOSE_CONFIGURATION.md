# Docker Compose Configuration

The root `docker-compose.yml` prepares nine application services with external PostgreSQL configuration. PostgreSQL containers and PostgreSQL volumes are intentionally absent.

Compose remains source configuration only and was not executed. If separately authorized, load the
derived Compose environment in the same PowerShell process with
`& .\scripts\load-env.ps1 -Service compose` before invoking Compose. The master key is not passed
into any container; Compose receives derived keys and forwards only each service's required values.
