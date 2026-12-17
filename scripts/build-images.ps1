$ErrorActionPreference = "Stop"
$services = @(
  "eureka-server", "api-gateway", "identity-service", "configuration-service",
  "ingestion-service", "calculation-service", "reconciliation-service",
  "reporting-service", "notification-service"
)
if ([string]::IsNullOrWhiteSpace($env:REGISTRY_HOST)) { throw "REGISTRY_HOST is not set." }
if ([string]::IsNullOrWhiteSpace($env:IMAGE_TAG)) { throw "IMAGE_TAG is not set." }

foreach ($service in $services) {
    $dockerfile = Join-Path $service "Dockerfile"
    $jar = Join-Path (Join-Path $service "target") "$service-1.0.0.jar"
    if (!(Test-Path $dockerfile)) { throw "Dockerfile missing: $dockerfile" }
    if (!(Test-Path $jar)) { throw "Expected explicit Maven JAR missing: $jar" }

    $image = "$($env:REGISTRY_HOST)/baseltrack/$($service):$($env:IMAGE_TAG)"
    Write-Host "`n========== BUILD IMAGE: $image =========="
    podman build --pull=always -f $dockerfile -t $image .
    if ($LASTEXITCODE -ne 0) { throw "podman build failed for $service" }
    podman image exists $image
    if ($LASTEXITCODE -ne 0) { throw "Image not found after build: $image" }
}
Write-Host "`nAll nine BaselTrack images built and verified locally."
