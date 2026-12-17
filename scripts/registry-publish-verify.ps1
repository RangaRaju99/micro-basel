$ErrorActionPreference = "Stop"
$services = @(
  "eureka-server", "api-gateway", "identity-service", "configuration-service",
  "ingestion-service", "calculation-service", "reconciliation-service",
  "reporting-service", "notification-service"
)
if (!$env:REGISTRY_USER -or !$env:REGISTRY_PASSWORD) { throw "Registry Jenkins credentials are missing." }
$verifyTls = $env:REGISTRY_TLS_VERIFY -ne "false"

Write-Host "Logging in to private registry $env:REGISTRY_HOST"
$env:REGISTRY_PASSWORD | podman login $env:REGISTRY_HOST --username $env:REGISTRY_USER --password-stdin --tls-verify=$verifyTls
if ($LASTEXITCODE -ne 0) { throw "Podman registry login failed." }

foreach ($service in $services) {
    $image = "$($env:REGISTRY_HOST)/baseltrack/$($service):$($env:IMAGE_TAG)"
    Write-Host "`n========== PUSH: $image =========="
    podman push $image --tls-verify=$verifyTls
    if ($LASTEXITCODE -ne 0) { throw "Push failed: $image" }

    Write-Host "`n========== PULL BACK REGISTRY COPY: $image =========="
    podman pull $image --tls-verify=$verifyTls
    if ($LASTEXITCODE -ne 0) { throw "Pull-back verification failed: $image" }

    podman image inspect $image
    if ($LASTEXITCODE -ne 0) { throw "Image inspect failed: $image" }
}
Write-Host "`nRegistry proof: all nine tagged images were pushed and pulled successfully."
