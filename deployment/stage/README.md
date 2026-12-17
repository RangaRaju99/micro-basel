# BaselTrack Stage deployment

This deployment uses the repository's nine service Dockerfiles and the Compose
file in this directory. The Jenkins pipeline validates and tests the project by
default; image building, registry publishing, and Stage deployment are separate
opt-in actions.

## Before running

- Confirm the Stage registry address, registry TLS setup, Jenkins agent, database
  connectivity, and `podman-compose` compatibility with your infrastructure
  owner. The Jenkinsfile's registry host is an example value.
- Configure Jenkins credentials `container_registry` (Username/Password) and
  `baseltrack-stage-env` (Secret file). Use
  [jenkins-stage-env.example](./jenkins-stage-env.example) as a key template,
  never as a real credential file.
- Generate independent Base64 secrets containing at least 32 random bytes,
  for example with `openssl rand -base64 32`. `JWT_SECRET` is shared only by
  Identity Service and API Gateway. `SERVICE_SIGNING_SECRET` is shared by the
  Gateway and all business services for internal HMAC signing. Never reuse
  either secret for the other purpose.
- The common internal key means a compromised business service could forge
  signatures for another allowed internal caller. Keep the service network
  private and tightly restrict access to the Jenkins Secret File.
- All service instances must receive the same `SERVICE_SIGNING_SECRET`.
  Deploy/restart the Gateway and business services as a coordinated release;
  mixed instances using the former per-target keys cannot verify each other's
  signatures.
- Keep actual environment files out of Git. The Jenkins Secret File is passed
  directly to Compose and is not copied into the workspace. Do not print secret
  files, tokens, or container environment values in logs.
- Set `GATEWAY_BIND_ADDRESS` deliberately. Its safe default is `127.0.0.1`;
  use an approved Stage interface address only with appropriate network
  controls. `GATEWAY_HOST_PORT` defaults to `9020`.

## Ports and network exposure

The applications listen inside the Compose network on ports 9020-9028:

| Service | Container port |
|---|---:|
| API Gateway | 9020 |
| Eureka Server | 9021 |
| Identity Service | 9022 |
| Configuration Service | 9023 |
| Ingestion Service | 9024 |
| Calculation Service | 9025 |
| Reconciliation Service | 9026 |
| Reporting Service | 9027 |
| Notification Service | 9028 |

Only the Gateway is published on the host. The other services and Eureka are
reachable through Compose service DNS on the private network. Port 9029 is
unused.

## Jenkins pipeline behavior

The three boolean parameters default to `false`:

- `ENABLE_CONTAINER_BUILD` builds the nine images.
- `ENABLE_IMAGE_PUSH` publishes images and requires container building.
- `ENABLE_STAGE_DEPLOY` deploys and requires both earlier actions, followed by
  a manual Jenkins approval prompt.

The pipeline uses immutable tags such as `stage-123`. The Stage deployment
replaces the existing Stage stack, so only enable it for an approved deployment.
The verification stage requires all nine containers to be running and the
Gateway's `/actuator/health` endpoint to report `UP`; a failed health check fails
the pipeline.

The JaCoCo gate retains its configured 95% line / 90% branch thresholds. The
current recorded repository coverage is below those thresholds, so the gate
will block image creation until coverage meets policy; thresholds are not
silently lowered here.

## Jenkins credentials and webhook

- `container_registry`: Username/Password credential for the image registry.
- `baseltrack-stage-env`: Secret File containing Stage application settings.
- Follow [GITEA-WEBHOOK.md](./GITEA-WEBHOOK.md) to configure a Gitea push
  trigger. Keep webhook secrets in Jenkins/Gitea configuration, not source.

See [MAVEN-LIFECYCLE.md](./MAVEN-LIFECYCLE.md) for what each Maven stage does.
