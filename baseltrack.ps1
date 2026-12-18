<#
.SYNOPSIS
    Provides the unified BaselTrack application and deployment operations entry point.

.DESCRIPTION
    Builds and manages the Local or Stage Podman Compose project, runs health
    checks, and exposes database, coverage, and JAR verification operations.

.MODULE
    Application Infrastructure

.NOTES
    Internal operations are delegated to scripts/internal. No credentials or
    environment secrets are stored in this script.

.EXAMPLE
    .\baseltrack.ps1 -Action Build -Environment Local

.EXAMPLE
    .\baseltrack.ps1 -Action Deploy -Environment Local
#>
[CmdletBinding()]
param(
    [ValidateSet(
        "Start", "Restart", "Stop", "Status", "Logs", "Rebuild", "CheckDatabase",
        "InitializeDevelopmentAccess", "CheckCoverage", "VerifyJars", "Preflight",
        "Build", "BuildImages", "PublishImages", "Deploy", "SmokeTest", "Verify",
        "Cleanup", "Diagnostics"
    )]
    [string]$Action = "Start",
    [ValidateSet("Local", "Stage")]
    [string]$Environment = "Local",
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
    [string]$PsqlPath,
    [switch]$ReadOnly,
    [string]$ProposalFile = "docs/proposals/development-access-proposal.json",
    [switch]$Apply,
    [switch]$AllowLocalTarget,
    [double]$MinimumLine = 95,
    [double]$MinimumBranch = 90,
    [string]$EnvFilePath,
    [string]$BaseUrl = "http://127.0.0.1",
    [ValidateRange(30, 600)]
    [int]$DeploymentTimeoutSeconds = 240
)

$ErrorActionPreference = "Stop"
$root = $PSScriptRoot

function Invoke-BaselTrackInternalScript {
    param(
        [Parameter(Mandatory=$true)][string]$Name,
        [hashtable]$Arguments = @{}
    )

    $path = Join-Path (Join-Path $PSScriptRoot "scripts\internal") $Name
    if (-not (Test-Path -LiteralPath $path -PathType Leaf)) {
        throw "Internal BaselTrack operation is unavailable"
    }
    & $path @Arguments
}

$helper = $null
$helperArguments = @{}
switch ($Action) {
    "Start" {
        $helper = "deploy-compose.ps1"
        $helperArguments = @{ Environment = $Environment; EnvFilePath = $EnvFilePath }
    }
    "Restart" {
        $helper = "compose-operations.ps1"
        $helperArguments = @{ Operation = "Restart"; Environment = $Environment; EnvFilePath = $EnvFilePath }
        if ($Service) { $helperArguments.Service = $Service }
    }
    "Stop" {
        $helper = "compose-operations.ps1"
        $helperArguments = @{ Operation = "Stop"; Environment = $Environment; EnvFilePath = $EnvFilePath }
    }
    "Status" {
        $helper = "compose-operations.ps1"
        $helperArguments = @{ Operation = "Status"; Environment = $Environment; EnvFilePath = $EnvFilePath }
    }
    "Logs" {
        $helper = "compose-operations.ps1"
        $helperArguments = @{ Operation = "Logs"; Environment = $Environment; EnvFilePath = $EnvFilePath }
        if ($Service) { $helperArguments.Service = $Service }
    }
    "Rebuild" {
        $helper = "rebuild-services.ps1"
        $helperArguments = @{ EnvFile = $EnvFile; HealthTimeoutSeconds = $HealthTimeoutSeconds; RegistrationTimeoutSeconds = $RegistrationTimeoutSeconds }
        if (-not [string]::IsNullOrWhiteSpace($Service)) { $helperArguments.Service = $Service }
    }
    "CheckDatabase" {
        $helper = "check-db-readiness.ps1"
        $helperArguments = @{ EnvFile = $EnvFile; PsqlPath = $PsqlPath; ReadOnly = [bool]$ReadOnly }
    }
    "InitializeDevelopmentAccess" {
        $helper = "initialize-development-access.ps1"
        $helperArguments = @{
            EnvFile = $EnvFile
            ProposalFile = $ProposalFile
            Apply = [bool]$Apply
            AllowLocalTarget = [bool]$AllowLocalTarget
        }
    }
    "CheckCoverage" {
        $helper = "check-coverage.ps1"
        $helperArguments = @{ MinimumLine = $MinimumLine; MinimumBranch = $MinimumBranch }
    }
    "VerifyJars" { $helper = "verify-jars.ps1" }
    "Preflight" {
        $helper = "preflight.ps1"
        $helperArguments = @{ Environment = $Environment; EnvFilePath = $EnvFilePath }
    }
    { $_ -in @("Build", "BuildImages") } {
        $helper = "build-images.ps1"
        $helperArguments = @{
            Environment = $Environment
            EnvFilePath = $EnvFilePath
        }
    }
    "PublishImages" {
        if ($Environment -ne "Stage" -or [string]::IsNullOrWhiteSpace($EnvFilePath)) {
            throw "PublishImages is Stage-only and requires the Jenkins Stage Secret File via -EnvFilePath"
        }
        $helper = "registry-publish-verify.ps1"
        $helperArguments = @{ EnvFilePath = $EnvFilePath }
    }
    "Deploy" {
        if ($Environment -eq "Stage" -and [string]::IsNullOrWhiteSpace($EnvFilePath)) {
            throw "Stage deployment requires the Jenkins Stage Secret File via -EnvFilePath"
        }
        $helper = "deploy-compose.ps1"
        $helperArguments = @{
            Environment = $Environment
            EnvFilePath = $EnvFilePath
        }
    }
    "SmokeTest" {
        if ($Environment -eq "Stage" -and [string]::IsNullOrWhiteSpace($EnvFilePath)) {
            throw "Stage smoke tests require the Jenkins Stage Secret File via -EnvFilePath"
        }
        $helper = "smoke-test.ps1"
        $helperArguments = @{
            Environment = $Environment
            EnvFilePath = $EnvFilePath
            BaseUrl = $BaseUrl
            TimeoutSeconds = $DeploymentTimeoutSeconds
        }
    }
    "Verify" {
        if ($Environment -eq "Stage" -and [string]::IsNullOrWhiteSpace($EnvFilePath)) {
            throw "Stage verification requires the Jenkins Stage Secret File via -EnvFilePath"
        }
        $helper = "verify-compose.ps1"
        $helperArguments = @{
            Environment = $Environment
            EnvFilePath = $EnvFilePath
        }
    }
    "Cleanup" {
        if ($Environment -eq "Stage" -and [string]::IsNullOrWhiteSpace($EnvFilePath)) {
            throw "Stage cleanup requires the Jenkins Stage Secret File via -EnvFilePath"
        }
        $helper = "compose-operations.ps1"
        $helperArguments = @{ Operation = "Cleanup"; Environment = $Environment; EnvFilePath = $EnvFilePath }
    }
    "Diagnostics" {
        if ($Environment -eq "Stage" -and [string]::IsNullOrWhiteSpace($EnvFilePath)) {
            throw "Stage diagnostics require the Jenkins Stage Secret File via -EnvFilePath"
        }
        $helper = "diagnostics.ps1"
        $helperArguments = @{ Environment = $Environment; EnvFilePath = $EnvFilePath }
        if (-not [string]::IsNullOrWhiteSpace($Service)) { $helperArguments.Service = $Service }
    }
}

Push-Location $root
try {
    Invoke-BaselTrackInternalScript -Name $helper -Arguments $helperArguments
}
finally {
    Pop-Location
}
