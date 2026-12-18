# BaselTrack Local and Stage Deployment

Local services run with Podman Compose and the private root `.env`. Stage
deployment is performed by Jenkins using the existing Stage agent and
credentials. Both environments use the same nine services and root
[`docker-compose.yaml`](../../../docker-compose.yaml). PostgreSQL is external;
Compose does not create or remove a database or database volume.

## Prerequisites

### Local

- Java 17, Maven, PowerShell, Podman, and a working Podman Compose provider.
- An external PostgreSQL instance reachable from the host. For container
  connections, Local `DB_HOST=localhost` is translated to
  `host.containers.internal`.
- A private `.env` based on [`.env.example`](../../../.env.example). Replace
  placeholders with valid values before running preflight.

### Stage

- Jenkins agent label `stage-environment`, with Java 17, Maven, Git, PowerShell,
  Podman, and a working Podman Compose provider.
- Existing Jenkins credentials:

  | ID | Type | Use |
  |---|---|---|
  | `baseltrack-stage-env` | Secret File | Stage application environment |
  | `container_registry` | Username/password | Registry authentication |

- External PostgreSQL reachable from the Stage host. Grant the migration role
  the required schema migration privileges and the runtime role least-privilege
  application access.
- Network ACLs for published ports. Do not expose Eureka or Actuator endpoints
  to untrusted networks.

The Stage Secret File must use the variable names in `.env.example`, with
`SPRING_PROFILES_ACTIVE=stage` and `JPA_DDL_AUTO=validate`. Do not use the
obsolete shared `BASELTRACK_SECRET`; configure separate `JWT_SECRET` and
`SERVICE_SIGNING_SECRET` keys. Keep the Secret File out of the workspace and
repository.

## Environment and secret handling

Podman Compose reads the selected file using `--env-file` for variable
interpolation. This alone does not pass all variables into containers.
`docker-compose.yaml` explicitly maps each service's required settings:

- `JWT_SECRET` is passed only to Identity and the API Gateway.
- `SERVICE_SIGNING_SECRET` is a separate key shared by all nine services.
- Database credentials are passed only to the seven persistence services.
- Eureka client URLs use the internal `eureka-server` Compose hostname.

Generate both signing keys independently with a trusted tool such as
`openssl rand -base64 32`. Never print or log secrets, passwords, tokens, or the
contents of either environment file. If the private local file still uses
`BASELTRACK_SECRET`, migrate it to two independent keys before deployment;
rotating the JWT key invalidates existing access tokens.

## Services and ports

| Service | Host:container | Compose service |
|---|---:|---|
| API Gateway | `8020:8020` | `api-gateway` |
| Eureka Server | `8021:8021` | `eureka-server` |
| Identity | `8022:8022` | `identity-service` |
| Configuration | `8023:8023` | `configuration-service` |
| Ingestion | `8024:8024` | `ingestion-service` |
| Calculation | `8025:8025` | `calculation-service` |
| Reconciliation | `8026:8026` | `reconciliation-service` |
| Reporting | `8027:8027` | `reporting-service` |
| Notification | `8028:8028` | `notification-service` |
| Reserved | `8029` | Not mapped |

Compose uses its default project network for internal service-name discovery.
Ports are fixed and identical on the host and in the containers.

## Local operations

Run from the repository root in PowerShell:

```powershell
mvn -B clean package
.\baseltrack.ps1 -Action Build -Environment Local
.\baseltrack.ps1 -Action Deploy -Environment Local
.\baseltrack.ps1 -Action SmokeTest -Environment Local
.\baseltrack.ps1 -Action Verify -Environment Local
```

Each image tag is derived from its executable JAR, Dockerfile, and
`.dockerignore`. A matching local image is reused; only missing or changed
images are built.

## Jenkins Stage pipeline

The pipeline uses the existing Jenkinsfile, `stage-environment` agent, and
credentials. It performs these stages:

1. Checkout source.
2. Maven build and tests.
3. Coverage report and quality validation.
4. Package and verify executable JARs.
5. Bind the Stage Secret File and validate configuration.
6. Build or reuse source-matched images.
7. Push images missing from the registry.
8. Request approval before deployment when `DEPLOY_TO_STAGE` is enabled.
9. Deploy to Stage.
10. Run mandatory health, database, Eureka, and Gateway routing smoke tests.
11. Verify containers, image tags, and port mappings.
12. Print the final summary. Jenkins `post` diagnostics run automatically if
    Stage deployment, smoke testing, or verification fails.

The registry host is the existing Jenkins configuration (`10.23.242.77:5000`);
registry TLS verification is enabled. Replace it only with the approved
infrastructure value.

Before redeployment, Jenkins runs `podman compose down --remove-orphans` scoped
to `baseltrack-stage`, then recreates that project. It does not remove volumes,
images, databases, or unrelated containers. The Compose file defines no
additional volumes or database service.

## Smoke testing and verification

`SmokeTest` retries until the service timeout and fails if any required check
does not pass. It verifies:

- Health and readiness endpoints for all nine services.
- Actuator database health for each persistence service.
- Eight application registrations reported UP by Eureka.
- A safe Gateway-to-Identity validation request.

`Verify` confirms one running container per service, the expected source-matched
image, and each required host/container port mapping. A failed mandatory check
fails the Jenkins build.

## Status, logs, restart, cleanup, and diagnostics

Use the common `baseltrack.ps1` entry point. Local commands use `.env`; Stage
commands require the Jenkins Secret File path:

```powershell
$stageEnvFile = 'C:\approved\secrets\baseltrack-stage.env'
.\baseltrack.ps1 -Action Status -Environment Stage -EnvFilePath $stageEnvFile
.\baseltrack.ps1 -Action SmokeTest -Environment Stage -EnvFilePath $stageEnvFile
.\baseltrack.ps1 -Action Verify -Environment Stage -EnvFilePath $stageEnvFile
.\baseltrack.ps1 -Action Logs -Environment Stage -EnvFilePath $stageEnvFile
.\baseltrack.ps1 -Action Restart -Environment Stage -EnvFilePath $stageEnvFile -Service identity-service
.\baseltrack.ps1 -Action Cleanup -Environment Stage -EnvFilePath $stageEnvFile
.\baseltrack.ps1 -Action Diagnostics -Environment Stage -EnvFilePath $stageEnvFile
```

`Logs` may optionally take `-Service`. Diagnostics are limited to the selected
project and include container state/exit codes, health endpoint results,
published ports, project networking, and recent warning/error lines. Sensitive
log lines and recognizable JWTs are redacted; review output before sharing it.
Cleanup removes only the selected Compose project and never deletes volumes or
images. Do not use `podman compose down -v` or global Podman prune commands.

## Troubleshooting

- **Preflight rejects configuration:** check required keys, Base64 key lengths,
  independent signing secrets, Stage profile, Stage `JPA_DDL_AUTO=validate`,
  external DB host, and fixed ports. Do not print the private environment file.
- **Database health fails:** verify Stage-host connectivity, SSL mode, schema
  permissions, and migration/runtime roles.
- **Registry authentication or missing image:** verify the existing
  `container_registry` credential, registry DNS/TLS, and that the image was
  built from the current JAR and Dockerfile.
- **Port conflict:** identify the process/container first. The scripts refuse
  to replace containers outside the selected Compose project.
- **Service not registered or unhealthy:** run `Diagnostics` for the
  environment, then inspect the reported service and its Actuator/Eureka status.
- **Build or coverage failure:** address the first failing Jenkins stage; do
  not bypass the test or quality gates.

Do not claim Stage deployment validation until the Jenkins Stage pipeline has
completed successfully on the configured agent.
