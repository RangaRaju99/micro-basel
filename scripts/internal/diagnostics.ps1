<#
.SYNOPSIS
    Collects bounded, project-scoped BaselTrack diagnostics.
.DESCRIPTION
    Reports container state and exit codes, application health, published ports,
    project networking, and redacted recent warning or error logs.
.MODULE
    Application Infrastructure
#>
[CmdletBinding()]
param(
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

$ErrorActionPreference = "Continue"
. (Join-Path $PSScriptRoot "compose-common.ps1")
$context = Initialize-BaselTrackComposeContext `
    -Environment $Environment -EnvFilePath $EnvFilePath -SkipSecretValidation
Set-BaselTrackPlaceholderImageTags

Write-Host "BaselTrack diagnostics: environment=$Environment project=$($context.ProjectName)"
if ($env:BUILD_NUMBER) {
    Write-Host "Jenkins build=$env:BUILD_NUMBER stage=$env:STAGE_NAME"
}

$podman = Get-Command podman -CommandType Application -ErrorAction SilentlyContinue
if (-not $podman) {
    throw "Podman was not found; container diagnostics are unavailable."
}

$composeArgs = @(
    "compose", "--env-file", $context.EnvironmentFile,
    "-f", $context.ComposeFile, "-p", $context.ProjectName
)
$status = & $podman.Source @composeArgs ps -a 2>&1
if ($LASTEXITCODE -eq 0) {
    Write-Host "---- Compose status ----"
    $status | ForEach-Object { Write-Output ([string]$_) }
}
else {
    Write-Error "Compose status is unavailable; continuing with project-scoped container inspection."
}

$targets = if ($Service) { @($context.Ports | Where-Object Name -eq $Service) } else { $context.Ports }
$secretValues = @($context.Values.GetEnumerator() |
    Where-Object { $_.Key -match '(?i)(PASSWORD|SECRET|TOKEN|CREDENTIAL|API_KEY)' } |
    ForEach-Object { [string]$_.Value } |
    Where-Object { $_.Length -ge 4 })

foreach ($item in $targets) {
    $nameFilter = "$($context.ProjectName)-$($item.Name)"
    $containerIds = @(& $podman.Source ps -a --filter "name=$nameFilter" --format "{{.ID}}" 2>$null)
    if ($LASTEXITCODE -ne 0 -or $containerIds.Count -eq 0) {
        Write-Host "[CONTAINER] $($item.Name): not found in this project."
    }

    foreach ($containerId in $containerIds) {
        $rawState = & $podman.Source inspect --format "{{json .State}}" $containerId 2>$null
        $stateExitCode = $LASTEXITCODE
        $image = & $podman.Source inspect --format "{{.Config.Image}}" $containerId 2>$null
        $imageExitCode = $LASTEXITCODE
        $network = & $podman.Source inspect --format "{{json .NetworkSettings.Networks}}" $containerId 2>$null
        $networkExitCode = $LASTEXITCODE
        if ($stateExitCode -eq 0 -and $imageExitCode -eq 0) {
            $state = [string]$rawState | ConvertFrom-Json
            $healthStatus = if ($state.Health) { [string]$state.Health.Status } else { "not configured" }
            Write-Host "[CONTAINER] $($item.Name): status=$($state.Status); exit=$($state.ExitCode); health=$healthStatus; image=$([string]$image)."
            if ($networkExitCode -eq 0) {
                Write-Host "[NETWORK] $($item.Name): $([string]$network)"
            }
        }

        $ports = & $podman.Source port $containerId 2>&1
        if ($LASTEXITCODE -eq 0) {
            Write-Host "[PORTS] $($item.Name): $([string]::Join('; ', @($ports | ForEach-Object { [string]$_ })))"
        }

        $logs = & $podman.Source logs --tail 200 $containerId 2>&1
        if ($LASTEXITCODE -ne 0) {
            Write-Error "Recent logs are unavailable for $($item.Name)."
            continue
        }
        $relevant = @($logs | Where-Object { [string]$_ -match '(?i)\b(ERROR|WARN|Exception|Caused by:)\b' } | Select-Object -Last 20)
        if ($relevant.Count -eq 0) {
            Write-Host "[LOGS] $($item.Name): no recent warnings or errors."
        }
        else {
            Write-Host "---- $($item.Name) recent warning/error lines ----"
            foreach ($line in $relevant) {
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
        }
    }

    $healthPaths = @("")
    if ($item.Database) {
        $healthPaths += "db"
    }
    foreach ($healthPath in $healthPaths) {
        $healthName = if ($healthPath) { $healthPath } else { "health" }
        $healthUrl = "http://127.0.0.1:$($item.Port)/actuator/health"
        if ($healthPath) {
            $healthUrl += "/$healthPath"
        }
        try {
            $response = Invoke-WebRequest -Uri $healthUrl `
                -UseBasicParsing -TimeoutSec 5 -ErrorAction Stop
            $healthBody = $null
            try { $healthBody = $response.Content | ConvertFrom-Json -ErrorAction Stop }
            catch { $healthBody = $null }
            $healthStatus = if ($null -ne $healthBody) { [string]$healthBody.status } else { "unknown" }
            Write-Host "[HEALTH] $($item.Name) $healthName`: HTTP $([int]$response.StatusCode), status=$healthStatus."
        }
        catch {
            Write-Host "[HEALTH] $($item.Name) $healthName`: endpoint unavailable."
        }
    }
}

$networks = & $podman.Source network ls --filter "name=$($context.ProjectName)" --format "{{.Name}} {{.Driver}}" 2>&1
if ($LASTEXITCODE -eq 0) {
    Write-Host "---- Project networks ----"
    $networks | ForEach-Object { Write-Output ([string]$_) }
}
