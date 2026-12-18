<#
.SYNOPSIS
    Builds and restarts BaselTrack services.
.DESCRIPTION
    Rebuilds one selected Maven service or the complete reactor, replaces the
    matching application process, and waits for configured health state.
.MODULE
    Application Infrastructure
.NOTES
    This helper preserves environment configuration and does not recreate
    PostgreSQL or application volumes.
#>
param(
    [ValidateSet(
        "eureka-server", "api-gateway", "identity-service", "configuration-service",
        "ingestion-service", "calculation-service", "reconciliation-service",
        "reporting-service", "notification-service"
    )]
    [string]$Service,
    [string]$EnvFile = ".env",
    [ValidateRange(30, 600)]
    [int]$HealthTimeoutSeconds = 180,
    [ValidateRange(10, 180)]
    [int]$RegistrationTimeoutSeconds = 60
)

$ErrorActionPreference = "Stop"
$root = (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path
$maven = Get-Command "mvn" -ErrorAction SilentlyContinue
if ($null -eq $maven) {
    throw "Maven executable was not found"
}

Push-Location $root
try {
    if ([string]::IsNullOrWhiteSpace($Service)) {
        Write-Host "Building all nine applications before restarting them."
        & $maven.Source -B clean package
    }
    else {
        Write-Host "Building $Service and required Maven modules before restarting it."
        & $maven.Source -B -pl $Service -am clean package
    }
    if ($LASTEXITCODE -ne 0) {
        throw "Maven build failed with exit code $LASTEXITCODE; no service restart was requested"
    }

    $runner = Join-Path $PSScriptRoot "start-baseltrack.ps1"
    $arguments = @{
        EnvFile = $EnvFile
        HealthTimeoutSeconds = $HealthTimeoutSeconds
        RegistrationTimeoutSeconds = $RegistrationTimeoutSeconds
        Restart = $true
    }
    if (-not [string]::IsNullOrWhiteSpace($Service)) {
        $arguments.Service = $Service
    }
    & $runner @arguments
}
finally {
    Pop-Location
}
