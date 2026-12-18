<#
.SYNOPSIS
    Verifies BaselTrack containers, images, and published ports.
.DESCRIPTION
    Confirms that all nine selected-project containers are running the expected
    source-matched image and publish their configured host/container port.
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
    $image = Get-BaselTrackImageReference -Context $context -ServiceName $service.Name
    $fingerprint = Get-BaselTrackServiceFingerprint -Root $root -ServiceName $service.Name
    if ((Get-BaselTrackImageFingerprint -Image $image) -ne $fingerprint) {
        throw "The expected image for $($service.Name) is missing or outdated."
    }

    $ids = @(& podman compose --env-file $context.EnvironmentFile `
        -f $context.ComposeFile -p $context.ProjectName ps -q $service.Name 2>$null)
    if ($LASTEXITCODE -ne 0 -or $ids.Count -ne 1) {
        throw "Expected one Compose container for $($service.Name), found $($ids.Count)."
    }
    $raw = & podman inspect --format "{{json .}}" $ids[0] 2>$null
    if ($LASTEXITCODE -ne 0) {
        throw "Unable to inspect the $($service.Name) container."
    }
    $container = [string]$raw | ConvertFrom-Json
    $expectedImageId = & podman image inspect --format "{{.Id}}" $image 2>$null
    if ($LASTEXITCODE -ne 0 -or
        -not $container.State.Running -or
        [string]$container.Config.Image -ne $image -or
        [string]$container.Image -ne ([string]$expectedImageId).Trim()) {
        throw "Container status or image verification failed for $($service.Name)."
    }

    $publishedPorts = & podman port $ids[0] "$($service.Port)/tcp" 2>$null
    $portText = [string]::Join(" ", @($publishedPorts | ForEach-Object { [string]$_ }))
    if ($LASTEXITCODE -ne 0 -or $portText -notmatch ":$($service.Port)(\s|$)") {
        throw "Expected host-to-container port $($service.Port):$($service.Port) is not published for $($service.Name)."
    }
    Write-Host "[PASS] $($service.Name) running with verified image and port $($service.Port):$($service.Port)."
}

Write-Host "Container, image, and port verification passed for $Environment."
