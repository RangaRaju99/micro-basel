param(
    [Parameter(Mandatory=$true)][string]$EnvFilePath
)
$ErrorActionPreference = "Stop"
$root = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$composeFile = Join-Path $root "deployment\stage\compose.yaml"
if (!(Test-Path -LiteralPath $EnvFilePath)) { throw "Jenkins Secret File path not found." }
if (!(Test-Path -LiteralPath $composeFile -PathType Leaf)) { throw "Stage Compose file is missing." }

try {
    # Pass Jenkins Secret File directly to Compose; do not copy it into workspace.
    Write-Host "Using Jenkins-managed Stage Secret File for Compose interpolation."

    if (!$env:REGISTRY_HOST -or !$env:IMAGE_TAG) {
        throw "REGISTRY_HOST or IMAGE_TAG is not set in Jenkins."
    }

    Write-Host "Validating that all nine immutable images are present locally..."
    $services = @(
      "eureka-server", "api-gateway", "identity-service", "configuration-service",
      "ingestion-service", "calculation-service", "reconciliation-service",
      "reporting-service", "notification-service"
    )
    foreach ($service in $services) {
        $image = "$($env:REGISTRY_HOST)/baseltrack/$($service):$($env:IMAGE_TAG)"
        podman image exists $image
        if ($LASTEXITCODE -ne 0) { throw "Required pulled image is missing: $image" }
    }

    Write-Host "Checking whether a previous BaselTrack Stage deployment exists..."
    $existing = @(podman ps -a --format "{{.Names}}")
    if ($LASTEXITCODE -ne 0) { throw "Could not inspect existing Podman containers." }
    $knownNames = @(
      "baseltrack-stage-eureka-server", "baseltrack-stage-api-gateway",
      "baseltrack-stage-identity-service", "baseltrack-stage-configuration-service",
      "baseltrack-stage-ingestion-service", "baseltrack-stage-calculation-service",
      "baseltrack-stage-reconciliation-service", "baseltrack-stage-reporting-service",
      "baseltrack-stage-notification-service"
    )
    if (@($existing | Where-Object { $knownNames -contains $_ }).Count -gt 0) {
        Write-Host "Stopping and removing the previous Stage Compose containers..."
        podman-compose --env-file "$EnvFilePath" -f "$composeFile" -p baseltrack-stage down
        if ($LASTEXITCODE -ne 0) { throw "Compose down failed. Review the existing deployment before continuing." }
    } else {
        Write-Host "No previous BaselTrack Stage containers found; first deployment will proceed without compose down."
    }

    Write-Host "Starting the nine separate Stage containers..."
    podman-compose --env-file "$EnvFilePath" -f "$composeFile" -p baseltrack-stage up -d
    if ($LASTEXITCODE -ne 0) { throw "Compose up failed." }

    Write-Host "Compose deployment command completed. Current containers:"
    podman ps -a --format "table {{.Names}} {{.Image}} {{.Status}} {{.Ports}}"
    if ($LASTEXITCODE -ne 0) { throw "Could not list containers after deployment." }
}
finally {
    # Jenkins removes its temporary Secret File after withCredentials completes.
}
