<#
.SYNOPSIS
    Deploys the selected BaselTrack Compose project.
.DESCRIPTION
    Verifies source-matched images and ports, then recreates only the Stage
    project before starting services. No volume or database data is removed.
.MODULE
    Application Infrastructure
#>
[CmdletBinding()]
param(
    [ValidateSet("Local", "Stage")]
    [string]$Environment = "Local",
    [string]$EnvFilePath
)

$ErrorActionPreference = "Stop"
. (Join-Path $PSScriptRoot "compose-common.ps1")
$context = Initialize-BaselTrackComposeContext -Environment $Environment -EnvFilePath $EnvFilePath
Assert-BaselTrackPodmanCompose

$root = Get-BaselTrackRoot
Set-BaselTrackImageTags -Root $root
foreach ($service in $context.Ports) {
    [void](Test-BaselTrackHostPort -Port $service.Port -ProjectName $context.ProjectName)
    $fingerprint = Get-BaselTrackServiceFingerprint -Root $root -ServiceName $service.Name
    $image = Get-BaselTrackImageReference -Context $context -ServiceName $service.Name
    $localFingerprint = Get-BaselTrackImageFingerprint -Image $image

    if ($Environment -eq "Stage" -and -not (Test-RegistryImage -Image $image)) {
        throw "The Stage registry is missing the required image for $($service.Name)."
    }
    if ($localFingerprint -ne $fingerprint) {
        if ($Environment -ne "Stage") {
            throw "The Local image for $($service.Name) is missing or outdated. Run Build first."
        }
        & podman pull $image "--tls-verify=$($context.RegistryTlsVerify)" *> $null
        if ($LASTEXITCODE -ne 0 -or
            (Get-BaselTrackImageFingerprint -Image $image) -ne $fingerprint) {
            throw "The Stage image could not be pulled or verified for $($service.Name)."
        }
    }
}

$configOutput = & podman compose --env-file $context.EnvironmentFile `
    -f $context.ComposeFile -p $context.ProjectName config --quiet 2>&1
if ($LASTEXITCODE -ne 0) {
    throw "Podman Compose configuration is invalid. Output was suppressed to protect environment values."
}

if ($Environment -eq "Stage") {
    Write-Host "Removing only the existing Stage Compose project; external database data is untouched."
    Invoke-BaselTrackCompose -Context $context -Arguments @("down", "--remove-orphans")
}

Write-Host "Starting $($context.ProjectName) with verified images."
Invoke-BaselTrackCompose -Context $context -Arguments @("up", "-d", "--remove-orphans")
Write-Host "Compose deployment started for $Environment. Run SmokeTest and Verify to validate it."
