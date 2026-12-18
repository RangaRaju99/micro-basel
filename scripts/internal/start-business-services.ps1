<#
.SYNOPSIS
    Starts or restarts BaselTrack business services.
.DESCRIPTION
    Starts the Gateway and persistence microservices in their registered startup
    order using service-scoped environment configuration.
.MODULE
    Application Infrastructure
#>
param(
    [string]$EnvFile = ".env",
    [string[]]$Services = @(
        "identity-service", "configuration-service", "ingestion-service",
        "reconciliation-service", "calculation-service", "reporting-service",
        "notification-service", "api-gateway"
    ),
    [ValidateRange(30, 600)]
    [int]$HealthTimeoutSeconds = 180,
    [ValidateRange(10, 180)]
    [int]$RegistrationTimeoutSeconds = 60,
    [switch]$Restart
)

$ErrorActionPreference = "Stop"
$validServices = @(
    "api-gateway", "identity-service", "configuration-service", "ingestion-service",
    "calculation-service", "reconciliation-service", "reporting-service", "notification-service"
)
$startupOrder = @(
    "identity-service", "configuration-service", "ingestion-service",
    "reconciliation-service", "calculation-service", "reporting-service",
    "notification-service", "api-gateway"
)
foreach ($service in $Services) {
    if ($validServices -notcontains $service) {
        throw "Unsupported service requested: $service"
    }
}
if ($Services.Count -ne @($Services | Select-Object -Unique).Count) {
    throw "Duplicate service names are not allowed"
}
$orderedServices = @($startupOrder | Where-Object { $Services -contains $_ })
if ($orderedServices.Count -eq 0) {
    throw "Select at least one supported business service"
}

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

function Get-ConfiguredValue {
    param([string]$VariableName, [string]$DefaultValue)

    $settingLines = @(Get-Content -LiteralPath $resolvedEnvFile | Where-Object {
        $_ -match ('^\s*' + [regex]::Escape($VariableName) + '\s*=')
    })
    if ($settingLines.Count -gt 1) {
        throw "Duplicate $VariableName setting in environment credential file"
    }
    if ($settingLines.Count -eq 0) {
        return $DefaultValue
    }
    $settingValue = ($settingLines[0] -split '=', 2)[1].Trim()
    if ($settingValue.Length -ge 2 -and
        (($settingValue[0] -eq '"' -and $settingValue[$settingValue.Length - 1] -eq '"') -or
         ($settingValue[0] -eq "'" -and $settingValue[$settingValue.Length - 1] -eq "'"))) {
        $settingValue = $settingValue.Substring(1, $settingValue.Length - 2)
    }
    return $settingValue
}

function Get-ConfiguredPort {
    param([string]$VariableName, [int]$DefaultValue)

    $portText = Get-ConfiguredValue -VariableName $VariableName -DefaultValue ([string]$DefaultValue)
    if ($portText -notmatch '^\d{1,5}$' -or [int]$portText -lt 1 -or [int]$portText -gt 65535) {
        throw "$VariableName must be a valid TCP port"
    }
    return [int]$portText
}

function Get-EndpointStatus {
    param([string]$Url)

    try {
        $health = Invoke-RestMethod -Uri $Url -Method Get -TimeoutSec 3 -ErrorAction Stop
        return [string]$health.status
    }
    catch {
        return $null
    }
}

function Get-RegisteredService {
    param([string]$RegistryUrl, [string]$ServiceName)

    $response = Invoke-RestMethod -Uri $RegistryUrl -Method Get `
        -Headers @{ Accept = "application/json" } -TimeoutSec 5 -ErrorAction Stop
    $applications = @($response.applications.application | Where-Object { $null -ne $_ })
    foreach ($application in $applications) {
        if ([string]$application.name -eq $ServiceName.ToUpperInvariant()) {
            $instances = @($application.instance | Where-Object { $null -ne $_ })
            $healthyInstances = @($instances | Where-Object { [string]$_.status -eq "UP" })
            if ($healthyInstances.Count -gt 0) {
                return $healthyInstances
            }
        }
    }
    return @()
}

function Wait-ForRegistration {
    param([string]$ServiceName, [string]$RegistryUrl, [int]$TimeoutSeconds)

    $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
    $lastError = "No UP instance appeared in the Eureka registry"
    while ((Get-Date) -lt $deadline) {
        try {
            $instances = @(Get-RegisteredService -RegistryUrl $RegistryUrl -ServiceName $ServiceName)
            if ($instances.Count -gt 0) {
                $instanceDetails = @(
                    $instances | ForEach-Object {
                        $instancePort = $_.port.'$'
                        "$($_.instanceId)@$($_.ipAddr):$instancePort"
                    }
                ) -join ", "
                return $instanceDetails
            }
        }
        catch {
            $lastError = $_.Exception.Message
        }
        Start-Sleep -Seconds 2
    }
    throw "$ServiceName did not register UP in Eureka within $TimeoutSeconds seconds. Last check: $lastError"
}

$eurekaPort = Get-ConfiguredPort -VariableName "EUREKA_PORT" -DefaultValue 8021
$configuredEurekaUrl = Get-ConfiguredValue `
    -VariableName "EUREKA_URL" `
    -DefaultValue "http://localhost:$eurekaPort/eureka/"
if ($configuredEurekaUrl -notmatch '^http://(localhost|127\.0\.0\.1):(\d+)/eureka/?$') {
    throw "Local service startup requires EUREKA_URL to use localhost or 127.0.0.1; the configured value was not displayed"
}
if ([int]$Matches[2] -ne $eurekaPort) {
    throw "EUREKA_URL port must match EUREKA_PORT for local startup"
}
$configuredHost = $Matches[1]
$configuredPort = [int]$Matches[2]
$ipv4HealthUrl = "http://127.0.0.1:$configuredPort/actuator/health"
$ipv4ReadinessUrl = "http://127.0.0.1:$configuredPort/actuator/health/readiness"
$configuredHealthUrl = "http://$configuredHost`:$configuredPort/actuator/health"
$configuredReadinessUrl = "http://$configuredHost`:$configuredPort/actuator/health/readiness"

if ((Get-EndpointStatus -Url $ipv4HealthUrl) -ne "UP" -or
    (Get-EndpointStatus -Url $ipv4ReadinessUrl) -ne "UP") {
    throw "Existing Eureka is not healthy and ready on 127.0.0.1:$configuredPort; start or diagnose Eureka separately"
}
$registryUrl = "http://127.0.0.1:$configuredPort/eureka/apps"
$rootResponse = Invoke-WebRequest -Uri "http://127.0.0.1:$configuredPort/" `
    -Method Get -UseBasicParsing -TimeoutSec 5 -ErrorAction Stop
$registryResponse = Invoke-WebRequest -Uri $registryUrl -Method Get `
    -Headers @{ Accept = "application/json" } -UseBasicParsing `
    -TimeoutSec 5 -ErrorAction Stop
if ([int]$rootResponse.StatusCode -ne 200 -or [int]$registryResponse.StatusCode -ne 200) {
    throw "Eureka root and registry endpoints must both return HTTP 200"
}

$eurekaUrlOverride = ""
if ((Get-EndpointStatus -Url $configuredHealthUrl) -ne "UP" -or
    (Get-EndpointStatus -Url $configuredReadinessUrl) -ne "UP") {
    if ($configuredHost -ne "localhost") {
        throw "Configured Eureka URL failed its health/readiness check"
    }
    $eurekaUrlOverride = "http://127.0.0.1:$configuredPort/eureka/"
    Write-Warning "localhost did not reach healthy Eureka; using the verified 127.0.0.1 endpoint for this launch only."
}

$runner = Join-Path $PSScriptRoot "start-service.ps1"
$results = New-Object System.Collections.Generic.List[object]
foreach ($service in $orderedServices) {
    Write-Host "Starting or reusing $service..."
    try {
        if ([string]::IsNullOrWhiteSpace($eurekaUrlOverride)) {
            $result = & $runner -Service $service -EnvFile $resolvedEnvFile `
                -HealthTimeoutSeconds $HealthTimeoutSeconds -Restart:$Restart
        }
        else {
            $result = & $runner -Service $service -EnvFile $resolvedEnvFile `
                -HealthTimeoutSeconds $HealthTimeoutSeconds `
                -EurekaUrlOverride $eurekaUrlOverride -Restart:$Restart
        }
        if ($null -eq $result -or $result.Health -ne "UP" -or $result.Readiness -ne "UP") {
            throw "$service did not report both health and readiness as UP"
        }
        $registration = Wait-ForRegistration -ServiceName $service `
            -RegistryUrl $registryUrl -TimeoutSeconds $RegistrationTimeoutSeconds
        $results.Add([pscustomobject]@{
            Service = $service
            ProcessId = $result.ProcessId
            Port = $result.Port
            Health = $result.Health
            Readiness = $result.Readiness
            Registration = $registration
            Status = $result.Status
        })
        Write-Host "$service is healthy, ready, and registered in Eureka: $registration"
    }
    catch {
        $results.Add([pscustomobject]@{
            Service = $service
            ProcessId = $null
            Port = $null
            Health = "NOT_VERIFIED"
            Readiness = "NOT_VERIFIED"
            Registration = "NOT_VERIFIED"
            Status = "failed: $($_.Exception.Message)"
        })
        Write-Warning "$service could not be fully verified: $($_.Exception.Message)"
    }
}

$results | Format-Table -AutoSize | Out-Host
$failedResults = @($results | Where-Object { $_.Status -like "failed:*" })
if ($failedResults.Count -gt 0) {
    throw "$($failedResults.Count) service(s) failed startup or Eureka registration checks; see the per-service output above"
}
Write-Host "All $($results.Count) selected business services are healthy, ready, and registered."
