<#
.SYNOPSIS
    Starts or restarts BaselTrack services.
.DESCRIPTION
    Loads the selected environment file, starts Eureka, and starts the requested
    business services or the complete application set.
.MODULE
    Application Infrastructure
.NOTES
    This helper is normally invoked through baseltrack.ps1.
#>
param(
    [string]$EnvFile = ".env",
    [ValidateSet(
        "eureka-server", "api-gateway", "identity-service", "configuration-service",
        "ingestion-service", "calculation-service", "reconciliation-service",
        "reporting-service", "notification-service"
    )]
    [string]$Service,
    [ValidateRange(30, 600)]
    [int]$HealthTimeoutSeconds = 180,
    [ValidateRange(10, 180)]
    [int]$RegistrationTimeoutSeconds = 60,
    [switch]$Restart
)

$ErrorActionPreference = "Stop"
$root = (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path
if ([System.IO.Path]::IsPathRooted($EnvFile)) {
    $resolvedEnvFile = $EnvFile
}
else {
    $resolvedEnvFile = Join-Path $root $EnvFile
}
if (-not (Test-Path -LiteralPath $resolvedEnvFile -PathType Leaf)) {
    throw "Private environment file was not found"
}

$eurekaRunner = Join-Path $PSScriptRoot "start-eureka.ps1"
$businessRunner = Join-Path $PSScriptRoot "start-business-services.ps1"

if ($Service -eq "eureka-server") {
    & $eurekaRunner -EnvFile $resolvedEnvFile `
        -HealthTimeoutSeconds $HealthTimeoutSeconds -Restart:$Restart
    return
}

$restartEureka = $Restart -and [string]::IsNullOrWhiteSpace($Service)
& $eurekaRunner -EnvFile $resolvedEnvFile `
    -HealthTimeoutSeconds $HealthTimeoutSeconds -Restart:$restartEureka

$businessArguments = @{
    EnvFile = $resolvedEnvFile
    HealthTimeoutSeconds = $HealthTimeoutSeconds
    RegistrationTimeoutSeconds = $RegistrationTimeoutSeconds
    Restart = $Restart
}
if (-not [string]::IsNullOrWhiteSpace($Service)) {
    $businessArguments.Services = @($Service)
}
& $businessRunner @businessArguments
