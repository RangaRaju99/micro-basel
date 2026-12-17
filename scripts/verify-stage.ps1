$ErrorActionPreference = "Stop"
$expected = @(
 "baseltrack-stage-eureka-server",
 "baseltrack-stage-api-gateway",
 "baseltrack-stage-identity-service",
 "baseltrack-stage-configuration-service",
 "baseltrack-stage-ingestion-service",
 "baseltrack-stage-calculation-service",
 "baseltrack-stage-reconciliation-service",
 "baseltrack-stage-reporting-service",
 "baseltrack-stage-notification-service"
)
$running = @(podman ps --format "{{.Names}}")
if ($LASTEXITCODE -ne 0) { throw "podman ps failed." }

$failed = @()
foreach ($name in $expected) {
    if ($running -contains $name) {
        Write-Host "[RUNNING] $name"
    } else {
        Write-Host "[MISSING/STOPPED] $name"
        $failed += $name
    }
}
if ($failed.Count -gt 0) {
    throw "Stage verification failed for: $($failed -join ', ')"
}

$healthUrl = "http://127.0.0.1:9020/actuator/health"
$healthy = $false
for ($attempt = 1; $attempt -le 30; $attempt++) {
    try {
        $health = Invoke-RestMethod -Uri $healthUrl -TimeoutSec 10
        if ($health.status -eq "UP") {
            $healthy = $true
            break
        }
        Start-Sleep -Seconds 10
    } catch {
        Start-Sleep -Seconds 10
    }
}
if (!$healthy) {
    throw "Gateway health check did not report UP at $healthUrl"
}
Write-Host "`nAll nine expected containers are running and Gateway health is UP."
