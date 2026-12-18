<#
.SYNOPSIS
    Builds or reuses the nine BaselTrack service images.
.DESCRIPTION
    Image tags are derived from each executable JAR, Dockerfile, and
    .dockerignore. Matching local or Stage-registry images are reused.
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

if ($Environment -eq "Stage") {
    if ([string]::IsNullOrWhiteSpace($env:REGISTRY_USER) -or
        [string]::IsNullOrWhiteSpace($env:REGISTRY_PASSWORD)) {
        throw "Jenkins registry credentials are required to build or reuse Stage images."
    }
    $env:REGISTRY_PASSWORD | & podman login $context.RegistryHost `
        --username $env:REGISTRY_USER --password-stdin `
        "--tls-verify=$($context.RegistryTlsVerify)" *> $null
    if ($LASTEXITCODE -ne 0) {
        throw "Podman registry authentication failed."
    }
    $env:REGISTRY_PASSWORD = $null
    $env:REGISTRY_USER = $null
}

& (Join-Path $PSScriptRoot "verify-jars.ps1")
if ($LASTEXITCODE -ne 0) {
    throw "Executable JAR verification failed."
}

$root = Get-BaselTrackRoot
Set-BaselTrackImageTags -Root $root
foreach ($service in $context.Ports) {
    $fingerprint = Get-BaselTrackServiceFingerprint -Root $root -ServiceName $service.Name
    $image = Get-BaselTrackImageReference -Context $context -ServiceName $service.Name
    $dockerfile = Join-Path $root (Join-Path $service.Name "Dockerfile")
    $localFingerprint = Get-BaselTrackImageFingerprint -Image $image

    if ($localFingerprint -eq $fingerprint) {
        Write-Host "[REUSED LOCAL] $($service.Name)"
        continue
    }

    if ($Environment -eq "Stage" -and (Test-RegistryImage -Image $image)) {
        & podman pull $image "--tls-verify=$($context.RegistryTlsVerify)" *> $null
        if ($LASTEXITCODE -ne 0) {
            throw "A matching Stage registry image could not be pulled for $($service.Name)."
        }
        if ((Get-BaselTrackImageFingerprint -Image $image) -ne $fingerprint) {
            throw "The Stage registry image fingerprint does not match $($service.Name)."
        }
        Write-Host "[REUSED REGISTRY] $($service.Name)"
        continue
    }

    Write-Host "[BUILD] $($service.Name)"
    & podman build --pull=missing -f $dockerfile -t $image `
        --label "io.baseltrack.source-fingerprint=$fingerprint" $root
    if ($LASTEXITCODE -ne 0) {
        throw "Podman image build failed for $($service.Name)."
    }
    if ((Get-BaselTrackImageFingerprint -Image $image) -ne $fingerprint) {
        throw "Built image verification failed for $($service.Name)."
    }
}

Write-Host "Image build/reuse completed for all nine services."
