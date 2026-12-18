<#
.SYNOPSIS
    Publishes only missing BaselTrack Stage images.
.DESCRIPTION
    Authenticates with the existing Jenkins registry credential and confirms
    that each source-matched image is available before Stage deployment.
.MODULE
    Application Infrastructure
#>
[CmdletBinding()]
param([Parameter(Mandatory = $true)][string]$EnvFilePath)

$ErrorActionPreference = "Stop"
. (Join-Path $PSScriptRoot "compose-common.ps1")
$context = Initialize-BaselTrackComposeContext -Environment Stage -EnvFilePath $EnvFilePath
Assert-BaselTrackPodmanCompose

if ([string]::IsNullOrWhiteSpace($env:REGISTRY_USER) -or
    [string]::IsNullOrWhiteSpace($env:REGISTRY_PASSWORD)) {
    throw "Jenkins registry credentials are required for Stage image publication."
}
$env:REGISTRY_PASSWORD | & podman login $context.RegistryHost `
    --username $env:REGISTRY_USER --password-stdin `
    "--tls-verify=$($context.RegistryTlsVerify)" *> $null
if ($LASTEXITCODE -ne 0) {
    throw "Podman registry authentication failed."
}
$env:REGISTRY_PASSWORD = $null
$env:REGISTRY_USER = $null

$root = Get-BaselTrackRoot
Set-BaselTrackImageTags -Root $root
foreach ($service in $context.Ports) {
    $fingerprint = Get-BaselTrackServiceFingerprint -Root $root -ServiceName $service.Name
    $image = Get-BaselTrackImageReference -Context $context -ServiceName $service.Name
    if ((Get-BaselTrackImageFingerprint -Image $image) -ne $fingerprint) {
        throw "The local image for $($service.Name) does not match the current build."
    }

    if (-not (Test-RegistryImage -Image $image)) {
        Write-Host "[PUSH] $($service.Name)"
        & podman push $image "--tls-verify=$($context.RegistryTlsVerify)"
        if ($LASTEXITCODE -ne 0) {
            throw "Registry push failed for $($service.Name)."
        }
    }
    if (-not (Test-RegistryImage -Image $image)) {
        throw "The registry does not contain the required image for $($service.Name)."
    }
    Write-Host "[REGISTRY OK] $($service.Name)"
}

Write-Host "All nine source-matched images are available in the Stage registry."
