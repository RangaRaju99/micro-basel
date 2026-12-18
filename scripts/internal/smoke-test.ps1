<#
.SYNOPSIS
    Runs BaselTrack health, database, discovery, and gateway-routing checks.
.DESCRIPTION
    Retries all required endpoints until healthy or the timeout expires. It
    never prints request bodies, credentials, or returned tokens.
.MODULE
    Application Infrastructure
#>
[CmdletBinding()]
param(
    [ValidateSet("Local", "Stage")]
    [string]$Environment = "Local",
    [string]$EnvFilePath,
    [string]$BaseUrl = "http://127.0.0.1",
    [ValidateRange(30, 600)]
    [int]$TimeoutSeconds = 240
)

$ErrorActionPreference = "Stop"
. (Join-Path $PSScriptRoot "compose-common.ps1")
$context = Initialize-BaselTrackComposeContext -Environment $Environment -EnvFilePath $EnvFilePath
$baseUri = $null
if (-not [Uri]::TryCreate($BaseUrl, [UriKind]::Absolute, [ref]$baseUri) -or
    $baseUri.Scheme -notin @("http", "https") -or
    -not [string]::IsNullOrWhiteSpace($baseUri.UserInfo) -or
    $baseUri.AbsolutePath -ne "/" -or $baseUri.Query -or $baseUri.Fragment) {
    throw "BaseUrl must be an HTTP(S) origin without credentials, path, query, or fragment."
}
$base = $BaseUrl.TrimEnd("/")

function Get-HttpStatusCode {
    param($ErrorRecord)
    try { [int]$ErrorRecord.Exception.Response.StatusCode }
    catch { 0 }
}

function Invoke-SmokeGet {
    param([string]$Url, [hashtable]$Headers = @{})
    try {
        $response = Invoke-WebRequest -Uri $Url -Method Get -Headers $Headers `
            -UseBasicParsing -TimeoutSec 5 -ErrorAction Stop
        $body = $null
        if ($response.Content) {
            try { $body = $response.Content | ConvertFrom-Json -ErrorAction Stop }
            catch { $body = $null }
        }
        [pscustomobject]@{ StatusCode = [int]$response.StatusCode; Body = $body }
    }
    catch {
        [pscustomobject]@{ StatusCode = (Get-HttpStatusCode $_); Body = $null }
    }
}

function Invoke-SmokePost {
    param([string]$Url, [string]$Body, [hashtable]$Headers)
    try {
        $response = Invoke-WebRequest -Uri $Url -Method Post -Headers $Headers `
            -ContentType "application/json" -Body $Body -UseBasicParsing `
            -TimeoutSec 10 -ErrorAction Stop
        [pscustomobject]@{ StatusCode = [int]$response.StatusCode }
    }
    catch {
        [pscustomobject]@{ StatusCode = (Get-HttpStatusCode $_) }
    }
}

$checks = New-Object System.Collections.Generic.List[object]
foreach ($service in $context.Ports) {
    $checks.Add([pscustomobject]@{
        Name = "$($service.Name) health"
        Url = "$base`:$($service.Port)/actuator/health"
    })
    $checks.Add([pscustomobject]@{
        Name = "$($service.Name) readiness"
        Url = "$base`:$($service.Port)/actuator/health/readiness"
    })
    if ($service.Database) {
        $checks.Add([pscustomobject]@{
            Name = "$($service.Name) database"
            Url = "$base`:$($service.Port)/actuator/health/db"
        })
    }
}

$pending = @($checks)
$deadline = [DateTime]::UtcNow.AddSeconds($TimeoutSeconds)
do {
    foreach ($check in @($pending)) {
        $result = Invoke-SmokeGet -Url $check.Url
        if ($result.StatusCode -eq 200 -and
            $null -ne $result.Body -and [string]$result.Body.status -eq "UP") {
            Write-Host "[PASS] $($check.Name)"
            $pending = @($pending | Where-Object { $_.Name -ne $check.Name })
        }
    }
    if ($pending.Count -gt 0) {
        Start-Sleep -Seconds 3
    }
} while ($pending.Count -gt 0 -and [DateTime]::UtcNow -lt $deadline)
if ($pending.Count -gt 0) {
    throw "Health or database checks did not report UP: $(@($pending.Name) -join ', ')."
}

$eurekaHeaders = @{ Accept = "application/json" }
if ([string]$context.Values["EUREKA_SECURITY_ENABLED"] -match '^(?i:true|1|yes)$') {
    $credentialBytes = [Text.Encoding]::UTF8.GetBytes(
        "$([string]$context.Values['EUREKA_USERNAME']):$([string]$context.Values['EUREKA_PASSWORD'])"
    )
    try {
        $eurekaHeaders.Authorization = "Basic " + [Convert]::ToBase64String($credentialBytes)
    }
    finally {
        [Array]::Clear($credentialBytes, 0, $credentialBytes.Length)
    }
}

$expectedApps = @(
    "API-GATEWAY", "IDENTITY-SERVICE", "CONFIGURATION-SERVICE",
    "INGESTION-SERVICE", "CALCULATION-SERVICE", "RECONCILIATION-SERVICE",
    "REPORTING-SERVICE", "NOTIFICATION-SERVICE"
)
$missingApps = $expectedApps
$deadline = [DateTime]::UtcNow.AddSeconds($TimeoutSeconds)
do {
    $registry = Invoke-SmokeGet -Url "$base`:8021/eureka/apps" -Headers $eurekaHeaders
    if ($registry.StatusCode -eq 200 -and $null -ne $registry.Body) {
        $applications = @($registry.Body.applications.application | Where-Object { $null -ne $_ })
        $registeredNames = @(
            $applications |
                Where-Object {
                    @($_.instance | Where-Object { $_.status -eq "UP" }).Count -gt 0
                } |
                ForEach-Object { [string]$_.name }
        )
        $missingApps = @($expectedApps | Where-Object { $registeredNames -notcontains $_ })
    }
    if ($missingApps.Count -gt 0) {
        Start-Sleep -Seconds 3
    }
} while ($missingApps.Count -gt 0 -and [DateTime]::UtcNow -lt $deadline)
if ($missingApps.Count -gt 0) {
    throw "Eureka is missing UP registrations: $($missingApps -join ', ')."
}
Write-Host "[PASS] Eureka reports all eight application services as UP."

$correlationId = "smoke-$($Environment.ToLowerInvariant())-$([Guid]::NewGuid().ToString('N'))"
$headers = @{ "X-Correlation-Id" = $correlationId }
$response = Invoke-SmokePost -Url "$base`:8020/api/auth/login/password" `
    -Body '{"username":"","password":""}' -Headers $headers
if ($response.StatusCode -ne 400) {
    throw "Gateway-to-Identity routing expected HTTP 400 but received HTTP $($response.StatusCode)."
}
Write-Host "[PASS] API Gateway routed a safe validation request to Identity."
Write-Host "Smoke tests passed for $Environment."
