# BaselTrack operations command

Use the public PowerShell entry point `baseltrack.ps1` for container
operations. Local actions use the private root `.env`; Stage actions require the
Jenkins Secret File path. Avoid invoking internal helpers directly.

## Podman Compose operations

```powershell
# Local build and deployment
mvn -B clean package
.\baseltrack.ps1 -Action Build -Environment Local
.\baseltrack.ps1 -Action Deploy -Environment Local
.\baseltrack.ps1 -Action SmokeTest -Environment Local
.\baseltrack.ps1 -Action Verify -Environment Local

# Local status, logs, restart, and safe cleanup
.\baseltrack.ps1 -Action Status -Environment Local
.\baseltrack.ps1 -Action Logs -Environment Local -Service identity-service
.\baseltrack.ps1 -Action Restart -Environment Local -Service identity-service
.\baseltrack.ps1 -Action Cleanup -Environment Local

# Stage examples use the existing Jenkins Secret File path
$stageEnvFile = 'C:\approved\secrets\baseltrack-stage.env'
.\baseltrack.ps1 -Action Status -Environment Stage -EnvFilePath $stageEnvFile
.\baseltrack.ps1 -Action SmokeTest -Environment Stage -EnvFilePath $stageEnvFile
.\baseltrack.ps1 -Action Verify -Environment Stage -EnvFilePath $stageEnvFile
.\baseltrack.ps1 -Action Logs -Environment Stage -EnvFilePath $stageEnvFile
.\baseltrack.ps1 -Action Restart -Environment Stage -EnvFilePath $stageEnvFile -Service identity-service
.\baseltrack.ps1 -Action Cleanup -Environment Stage -EnvFilePath $stageEnvFile
.\baseltrack.ps1 -Action Diagnostics -Environment Stage -EnvFilePath $stageEnvFile
```

`Cleanup` and Stage redeployment are scoped to one Compose project. They remove
that project's containers and network only; they do not delete volumes, images,
external PostgreSQL data, or unrelated containers. Never use global Podman
prune commands as routine cleanup.

Images are reused only when their JAR, Dockerfile, and `.dockerignore` match the
source-derived tag. Jenkins publishes only missing images to the existing
registry. The Stage Jenkins pipeline is the remote deployment mechanism; the
Stage commands above are for its approved host and operations.

## Database and development actions

Flyway applies versioned schema and reference-data migrations automatically
when each data service starts. Existing pre-Flyway databases require the
documented one-deployment baseline adoption; see the
[database runbook](../runbooks/DEVELOPMENT_DATABASE_AND_STARTUP.md).

```powershell
# Read-only PostgreSQL catalog inspection
.\baseltrack.ps1 -Action CheckDatabase -ReadOnly

# Inspect or apply approved development-only employee fixtures
.\baseltrack.ps1 -Action InitializeDevelopmentAccess -AllowLocalTarget
.\baseltrack.ps1 -Action InitializeDevelopmentAccess -AllowLocalTarget -Apply
```

The Jenkins pipeline uses the same public entry point for Maven coverage,
JAR verification, image build/reuse, registry publication, Stage deployment,
smoke testing, verification, and failure diagnostics. It binds the existing
`baseltrack-stage-env` Secret File only for the required steps and uses the
separate `container_registry` credential.
