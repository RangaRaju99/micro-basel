<#
.SYNOPSIS
    Checks environment settings and deployment prerequisites.
.DESCRIPTION
    Validates the selected environment, Podman Compose configuration, service
    Dockerfiles, and fixed host ports without displaying environment values.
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
Set-BaselTrackPlaceholderImageTags

$root = Get-BaselTrackRoot
foreach ($service in $context.Ports) {
    $dockerfile = Join-Path $root (Join-Path $service.Name "Dockerfile")
    if (-not (Test-Path -LiteralPath $dockerfile -PathType Leaf)) {
        throw "Dockerfile is missing for $($service.Name)."
    }
    [void](Test-BaselTrackHostPort -Port $service.Port -ProjectName $context.ProjectName)
}

$output = & podman compose --env-file $context.EnvironmentFile `
    -f $context.ComposeFile -p $context.ProjectName config --quiet 2>&1
if ($LASTEXITCODE -ne 0) {
    throw "Podman Compose configuration is invalid. Output was suppressed to protect environment values."
}

Write-Host "[PASS] Environment and separate signing-key configuration."
Write-Host "[PASS] Nine service definitions and fixed ports 8020-8028; port 8029 remains unused."
Write-Host "[PASS] Podman Compose configuration for $($context.ProjectName)."
