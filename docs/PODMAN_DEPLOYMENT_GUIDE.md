# Podman Deployment Guide

The parameterized deployment definition is `deployment/podman/compose.yml`. It covers Eureka,
the gateway and all seven business services. PostgreSQL remains external; the file does not create,
seed, migrate, or recreate a database. Compose uses separate `baseltrack-dev` and `baseltrack-stage`
projects. Only the API Gateway host port is published: DEV binds to `127.0.0.1:8080` and STAGE to
`127.0.0.1:8180` by default, keeping service ports private.
The existing root `docker-compose.yml` remains the local-development configuration; do not use it
for DEV/STAGE promotion.

## Preparation

1. Copy `deployment/podman/dev.env.example` to `deployment/podman/dev.env`, or the stage example
   to `deployment/podman/stage.env`. Set an approved image registry and the external database host
   reachable from Podman; do not use `localhost` for a database running on the host. The examples
   use placeholders until those environment-specific values are approved.
2. Keep the actual credentials in the ignored root `.env` or an approved Jenkins secret-file
   credential. Do not copy secrets into the deployment settings file.
3. Package and verify first. The Jenkins quality gate remains 95% line / 90% branch coverage;
   image build and promotion are blocked if it fails.
4. Build images only from the prebuilt executable JARs produced by Maven. Each runtime image is
   Java 17 JRE, non-root, and console-logging only.

`scripts/deploy-podman.ps1 -Environment dev -Action prepare` validates the deployment settings
and creates short-lived, ACL-restricted per-service environment files under the OS temp directory.
It does not run Podman. `-Action up` is an explicit deployment action. The script removes its
temporary files after Compose has consumed them.
Jenkins tags images `<environment>-<build-number>` by default; an explicit tag override is
available for approved promotion workflows.

`scripts/load-env.ps1` derives scoped keys from `BASELTRACK_SECRET`; it never exports that master
secret. `JWT_SECRET` is present only in the API Gateway and Identity Service environment files.
Each service receives only the internal signing keys it needs. Internal signing uses a different
key from JWT signing.

## Readiness and runtime boundaries

- Health checks gate service startup on Eureka and declared inter-service dependencies.
- No PostgreSQL container, data volume, database initialization, or reseeding is defined.
- Public Swagger and OpenAPI remain available through the Gateway when `SWAGGER_ENABLED=true`.
- Business-service host ports and Eureka's host port are not published by this deployment file.
- Set image tags immutably for promotion and retain the prior tag/configuration for rollback.
- The deployment files were prepared, not executed; no image was built or pushed and no service
  was started as part of this work.
