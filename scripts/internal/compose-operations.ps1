<#
.SYNOPSIS
    Runs scoped status, logs, restart, and cleanup operations.
.DESCRIPTION
    Operates only on the selected Local or Stage Compose project and never
    removes volumes, images, database data, or unrelated containers.
.MODULE
    Application Infrastructure
#>
[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [ValidateSet("Status", "Logs", "Restart", "Stop", "Cleanup")]
    [string]$Operation,
    [ValidateSet("Local", "Stage")]
    [string]$Environment = "Local",
    [string]$EnvFilePath,
    [ValidateSet(
        "eureka-server", "api-gateway", "identity-service", "configuration-service",
        "ingestion-service", "calculation-service", "reconciliation-service",
        "reporting-service", "notification-service"
    )]
    [string]$Service
)

$ErrorActionPreference = "Stop"
. (Join-Path $PSScriptRoot "compose-common.ps1")
$context = Initialize-BaselTrackComposeContext `
    -Environment $Environment -EnvFilePath $EnvFilePath -SkipSecretValidation
Assert-BaselTrackPodmanCompose
Set-BaselTrackPlaceholderImageTags

if ($Operation -eq "Restart") {
    $arguments = @("restart")
    if ($Service) { $arguments += $Service }
    Invoke-BaselTrackCompose -Context $context -Arguments $arguments
    return
}

if ($Operation -in @("Stop", "Cleanup")) {
    Write-Host "Stopping only the $($context.ProjectName) Compose project. Volumes and images are preserved."
    Invoke-BaselTrackCompose -Context $context -Arguments @("down", "--remove-orphans")
    return
}

if ($Operation -eq "Status") {
    Invoke-BaselTrackCompose -Context $context -Arguments @("ps", "-a")
    return
}

$logArguments = @("logs", "--no-color", "--tail", "200")
if ($Service) { $logArguments += $Service }
$lines = & podman compose --env-file $context.EnvironmentFile `
    -f $context.ComposeFile -p $context.ProjectName @logArguments 2>&1
if ($LASTEXITCODE -ne 0) {
    throw "Unable to retrieve logs for the selected Compose project."
}

$secretValues = @($context.Values.GetEnumerator() |
    Where-Object { $_.Key -match '(?i)(PASSWORD|SECRET|TOKEN|CREDENTIAL|API_KEY)' } |
    ForEach-Object { [string]$_.Value } |
    Where-Object { $_.Length -ge 4 })
foreach ($line in $lines) {
    $text = [string]$line
    if ($text -match '(?i)(authorization|bearer|password|secret|access.?token|refresh.?token|cookie|credential|api.?key|private.?key|request.?body|response.?body)') {
        Write-Host "[REDACTED] Sensitive log line omitted."
        continue
    }
    foreach ($secret in $secretValues) {
        $text = $text.Replace($secret, "[REDACTED]")
    }
    $text = [regex]::Replace(
        $text,
        '\beyJ[A-Za-z0-9_-]{10,}\.[A-Za-z0-9_-]{10,}\.[A-Za-z0-9_-]{10,}\b',
        "[JWT REDACTED]"
    )
    Write-Output $text
}
