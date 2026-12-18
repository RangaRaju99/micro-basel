# BaselTrack STAGE: root-level Jenkins + Compose + nine Dockerfiles

## Use

Copy the files to the root of the existing `Team_03_Backend` repository alongside the real root `pom.xml` and all nine Maven modules. This package does **not** contain application source or POM files. Jenkins Pipeline SCM Script Path must be `Jenkinsfile` and branch `*/Team_03_Backend`.

### Port mapping

| Service | Port |
|---|---:|
| api-gateway | 8020 |
| eureka-server | 8021 |
| identity-service | 8022 |
| configuration-service | 8023 |
| ingestion-service | 8024 |
| calculation-service | 8025 |
| reconciliation-service | 8026 |
| reporting-service | 8027 |
| notification-service | 8028 |

8029 is reserved because there are nine services, not ten.

### First build (CI only)

Build with Parameters: `DEPLOY_CONTAINERS=false`. This executes checkout, Maven package, JAR verification, unit tests and optional JaCoCo report without Podman. Unit-test failures remain blocking. Coverage threshold is not enforced.

### Deployment build

Only after the Windows Jenkins agent can execute `podman info` and `podman compose version` successfully, run `DEPLOY_CONTAINERS=true`. Jenkins uses a **Secret File** credential `baseltrack-stage-env` with a real STAGE environment file. Do not commit that file.

Registry `localhost:5000` must be reachable from the Podman engine and allow anonymous **push and pull**. `localhost` refers to the context of the process/VM: verify network topology with infrastructure staff. `REGISTRY_TLS_VERIFY=false` is for an approved non-TLS test registry only.

### Compatibility prerequisites

- JDK 17, Maven reactor with nine modules, Spring Boot Maven plugin creating executable `<service>-1.0.0.jar` files.
- The master-secret loader must run **inside each service** and derive internal signing keys from `BASELTRACK_SECRET`. `SERVICE_SIGNING_SECRET` is intentionally not injected; inspect Java configuration if it is required independently.
- All services expose unauthenticated (or internally accessible) HTTP 2xx `/actuator/health` endpoints on their assigned ports. Actuator must be configured in the actual application. This script fails rather than ignoring health failures.
- The database must be reachable from inside Podman containers; `localhost` is not a remote PostgreSQL address from inside a container.
- Podman 5.8.5 CLI alone is not enough. Your earlier Jenkins logs showed no Podman machine and an SSH connection timeout. A running engine and Compose provider must be provisioned under the Jenkins execution account.
- YAML `podman compose` provider and `config --quiet` support must be verified on the agent. Some providers differ. Avoid logging rendered Compose config because it contains secrets.
- Existing container deployment is **stop-and-replace**, with best-effort rollback only if nine old images are cached and all old containers have one tag. Not zero downtime; no database rollback.
- All ports 8020-8028 are host-published to preserve access. Restrict backend ports with firewall policies for a hardened STAGE network.

### Security

A database password and a master signing secret were pasted into the conversation. **Rotate both before deployment**, remove them from any tracked files, and store the replacements only in Jenkins Secret File. Do not use the exposed values. Do not use the supplied development employee password in STAGE.

### Files

- `Jenkinsfile`
- `docker-compose.yaml`
- `.dockerignore`
- `stage.env.example` (placeholders only)
- Nine `<service>/Dockerfile` files
- `scripts/common.ps1`, `preflight.ps1`, `container-preflight.ps1`, `verify-jars.ps1`, `build-images.ps1`, `publish-images.ps1`, `deploy-stage.ps1`, `verify-stage.ps1`

This is a deployable configuration template, **not a guarantee of successful execution** without your POMs, secret-loader implementation, health endpoints and Jenkins Podman engine.
