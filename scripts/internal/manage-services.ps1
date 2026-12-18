<#
.SYNOPSIS
    Stops, inspects, or displays logs for BaselTrack services.
.DESCRIPTION
    Identifies applications by their listening port and Java command line before
    managing them. It supports service-scoped operations and system status.
.MODULE
    Application Infrastructure
.NOTES
    Process management helper for direct local JVM runs.
#>
param(
    [Parameter(Mandatory=$true)]
    [ValidateSet("Stop", "Status", "Logs")]
    [string]$Operation,
    [ValidateSet(
        "eureka-server", "api-gateway", "identity-service", "configuration-service",
        "ingestion-service", "calculation-service", "reconciliation-service",
        "reporting-service", "notification-service"
    )]
    [string]$Service,
    [switch]$Follow
)

$ErrorActionPreference = "Stop"
$root = (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path
$startupOrder = @(
    "eureka-server", "identity-service", "configuration-service", "ingestion-service",
    "reconciliation-service", "calculation-service", "reporting-service",
    "notification-service", "api-gateway"
)
$stopOrder = @(
    "api-gateway", "notification-service", "reporting-service", "calculation-service",
    "reconciliation-service", "ingestion-service", "configuration-service",
    "identity-service", "eureka-server"
)
$defaultPorts = @{
    "api-gateway" = 8020; "eureka-server" = 8021; "identity-service" = 8022
    "configuration-service" = 8023; "ingestion-service" = 8024
    "calculation-service" = 8025; "reconciliation-service" = 8026
    "reporting-service" = 8027; "notification-service" = 8028
}

function Get-ProcessCommandLine {
    param([int]$ProcessId)

    $processInfo = Get-CimInstance Win32_Process -Filter "ProcessId=$ProcessId" -ErrorAction SilentlyContinue
    if ($null -eq $processInfo) {
        return $null
    }
    return [string]$processInfo.CommandLine
}

function Get-Listeners {
    param([int]$Port)

    return @(
        Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue |
            Select-Object -ExpandProperty OwningProcess -Unique
    )
}

function Test-ManagedProcess {
    param([string]$Name, [int]$ProcessId)

    $modulePath = Join-Path $root $Name
    $commandLine = Get-ProcessCommandLine -ProcessId $ProcessId
    return -not [string]::IsNullOrWhiteSpace($commandLine) -and
        $commandLine -match [regex]::Escape($modulePath) -and
        $commandLine -match '\.jar|EurekaServerApplication'
}

function Stop-ManagedService {
    param([string]$Name)

    $port = [int]$defaultPorts[$Name]
    $listeners = @(Get-Listeners -Port $port)
    if ($listeners.Count -eq 0) {
        Write-Host "$Name is already stopped."
        return
    }
    if ($listeners.Count -ne 1) {
        throw "$Name has multiple listeners on port $port; none were stopped"
    }
    $processId = [int]$listeners[0]
    $process = Get-Process -Id $processId -ErrorAction SilentlyContinue
    if ($null -eq $process) {
        throw "The process listening on $Name port $port could not be verified; it was not stopped"
    }
    if (-not (Test-ManagedProcess -Name $Name -ProcessId $processId)) {
        throw "PID $processId no longer matches the verified $Name Java command; it was not stopped"
    }
    if ($listeners.Count -gt 0 -and $listeners -notcontains $processId) {
        throw "Port $port is also owned by another process; refusing to stop $Name"
    }

    Stop-Process -Id $processId -ErrorAction Stop
    $deadline = (Get-Date).AddSeconds(30)
    do {
        Start-Sleep -Milliseconds 500
        $process = Get-Process -Id $processId -ErrorAction SilentlyContinue
        $listeners = @(Get-Listeners -Port $port)
    } while ((Get-Date) -lt $deadline -and
        ($null -ne $process -or $listeners -contains $processId))
    if ($null -ne $process -or $listeners -contains $processId) {
        throw "$Name process PID $processId did not stop within 30 seconds"
    }

    Write-Host "Stopped verified $Name process PID $processId."
}

function Show-ServiceStatus {
    param([string]$Name)

    $port = [int]$defaultPorts[$Name]
    $listeners = @(Get-Listeners -Port $port)
    if ($listeners.Count -gt 1) {
        throw "$Name has multiple listeners on port $port; status is ambiguous"
    }
    $processId = if ($listeners.Count -eq 1) { [int]$listeners[0] } else { 0 }
    $process = if ($processId -gt 0) { Get-Process -Id $processId -ErrorAction SilentlyContinue } else { $null }
    $managed = $null -ne $process -and (Test-ManagedProcess -Name $Name -ProcessId $processId)
    $health = "UNKNOWN"
    if ($managed -or ($listeners.Count -eq 1 -and $listeners[0] -eq $processId)) {
        try {
            $response = Invoke-RestMethod -Uri "http://127.0.0.1:$port/actuator/health" `
                -TimeoutSec 3 -ErrorAction Stop
            $health = [string]$response.status
        }
        catch {
            $health = "DOWN"
        }
    }
    $status = if ($managed) { "MANAGED" } elseif ($listeners.Count -gt 0) { "UNMANAGED" } else { "STOPPED" }
    return [pscustomobject]@{
        Service = $Name
        Status = $status
        ProcessId = if ($managed) { $processId } else { $null }
        Port = $port
        Health = $health
    }
}

if ($Operation -eq "Logs") {
    if ([string]::IsNullOrWhiteSpace($Service)) {
        throw "Logs requires one service name"
    }
    $logPath = Join-Path $root ("logs\" + $Service + "\stdout.log")
    if (-not (Test-Path -LiteralPath $logPath -PathType Leaf)) {
        throw "No stdout.log exists for $Service"
    }
    Write-Host "---- $logPath ----"
    if ($Follow) {
        Get-Content -LiteralPath $logPath -Tail 100 -Wait
    }
    else {
        Get-Content -LiteralPath $logPath -Tail 100
    }
    return
}

$targets = if ([string]::IsNullOrWhiteSpace($Service)) {
    if ($Operation -eq "Stop") { $stopOrder }
    else { $startupOrder }
}
else {
    @($Service)
}

if ($Operation -eq "Status") {
    $results = @($targets | ForEach-Object { Show-ServiceStatus -Name $_ })
    $results | Format-Table -AutoSize | Out-Host
    $unmanaged = @($results | Where-Object { $_.Status -eq "UNMANAGED" })
    if ($unmanaged.Count -gt 0) {
        throw "One or more service ports are held by processes not started by this runner"
    }
    return
}

$failures = New-Object System.Collections.Generic.List[string]
foreach ($name in $targets) {
    try {
        Stop-ManagedService -Name $name
    }
    catch {
        $failures.Add("$name`: $($_.Exception.Message)")
        Write-Warning "$name could not be stopped safely: $($_.Exception.Message)"
    }
}
if ($failures.Count -gt 0) {
    throw "$($failures.Count) service(s) were not stopped: $([string]::Join('; ', $failures))"
}
