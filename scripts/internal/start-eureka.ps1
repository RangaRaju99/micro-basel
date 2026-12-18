<#
.SYNOPSIS
    Starts or restarts the Eureka Server.
.DESCRIPTION
    Loads Eureka configuration and manages the verified Eureka process for local
    development or a controlled host.
.MODULE
    Application Infrastructure
#>
param(
    [string]$EnvFile = ".env",
    [ValidateRange(30, 600)]
    [int]$HealthTimeoutSeconds = 180,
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
    throw "Environment credential file was not found"
}

$port = 8021
$portLines = @(Get-Content -LiteralPath $resolvedEnvFile | Where-Object { $_ -match '^\s*EUREKA_PORT\s*=' })
if ($portLines.Count -gt 1) {
    throw "Duplicate EUREKA_PORT setting in environment credential file"
}
if ($portLines.Count -eq 1) {
    $portText = ($portLines[0] -split '=', 2)[1].Trim().Trim('"').Trim("'")
    if ($portText -notmatch '^\d{1,5}$' -or [int]$portText -lt 1 -or [int]$portText -gt 65535) {
        throw "EUREKA_PORT must be a valid TCP port"
    }
    $port = [int]$portText
}

$runner = Join-Path $PSScriptRoot "start-service.ps1"
$result = & $runner -Service "eureka-server" -EnvFile $resolvedEnvFile `
    -HealthTimeoutSeconds $HealthTimeoutSeconds -Restart:$Restart
if ($null -eq $result -or $result.Health -ne "UP" -or $result.Readiness -ne "UP") {
    throw "Eureka did not report both health and readiness as UP"
}

$baseUrl = "http://127.0.0.1:$port"
$rootResponse = Invoke-WebRequest -Uri "$baseUrl/" -Method Get -UseBasicParsing `
    -TimeoutSec 5 -ErrorAction Stop
if ([int]$rootResponse.StatusCode -ne 200) {
    throw "Eureka root endpoint returned HTTP $([int]$rootResponse.StatusCode)"
}
$registryResponse = Invoke-WebRequest -Uri "$baseUrl/eureka/apps" -Method Get `
    -Headers @{ Accept = "application/json" } -UseBasicParsing `
    -TimeoutSec 5 -ErrorAction Stop
if ([int]$registryResponse.StatusCode -ne 200) {
    throw "Eureka registry returned HTTP $([int]$registryResponse.StatusCode)"
}
$registry = ConvertFrom-Json -InputObject $registryResponse.Content
$registeredApps = @($registry.applications.application | Where-Object { $null -ne $_ })
Write-Host "Eureka is healthy and ready on port $port (PID $($result.ProcessId)); root and registry both returned HTTP 200."
Write-Host "Registered applications: $($registeredApps.Count)."
