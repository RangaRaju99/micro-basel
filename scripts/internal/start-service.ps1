<#
.SYNOPSIS
    Starts one BaselTrack Spring Boot application.
.DESCRIPTION
    Loads service-scoped environment configuration and manages the selected
    process, including port and health checks.
.MODULE
    Application Infrastructure
#>
param(
    [Parameter(Mandatory=$true)]
    [ValidateSet(
        "eureka-server", "api-gateway", "identity-service", "configuration-service",
        "ingestion-service", "calculation-service", "reconciliation-service",
        "reporting-service", "notification-service"
    )]
    [string]$Service,
    [string]$EnvFile = ".env",
    [ValidateRange(30, 600)]
    [int]$HealthTimeoutSeconds = 180,
    [string]$EurekaUrlOverride,
    [switch]$DisableDevelopmentSeed,
    [switch]$Restart
)

$ErrorActionPreference = "Stop"
$root = (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path
$modulePath = Join-Path $root $Service
$modulePom = Join-Path $modulePath "pom.xml"
$loader = Join-Path $PSScriptRoot "load-env.ps1"
$runtimeDirectory = Join-Path $root ("logs\" + $Service)
$stdoutLog = Join-Path $runtimeDirectory "stdout.log"

$serviceSettings = @{
    "eureka-server" = @{
        PortVariable = "EUREKA_PORT"; DefaultPort = 8021
        Required = @("SERVICE_SIGNING_SECRET")
        SensitiveAllowed = @("SERVICE_SIGNING_SECRET")
    }
    "api-gateway" = @{
        PortVariable = "GATEWAY_PORT"; DefaultPort = 8020
        Required = @(
            "JWT_SECRET", "JWT_ISSUER", "JWT_AUDIENCE",
            "SERVICE_SIGNING_SECRET"
        ); SensitiveAllowed = @(
            "JWT_SECRET", "SERVICE_SIGNING_SECRET"
        )
    }
    "identity-service" = @{
        PortVariable = "IDENTITY_SERVICE_PORT"; DefaultPort = 8022
        Required = @(
            "DB_URL", "DB_USERNAME", "DB_PASSWORD", "JWT_SECRET", "JWT_ISSUER",
            "JWT_AUDIENCE", "SERVICE_SIGNING_SECRET"
        ); SensitiveAllowed = @(
            "JWT_SECRET", "SERVICE_SIGNING_SECRET"
        )
    }
    "configuration-service" = @{
        PortVariable = "CONFIGURATION_SERVICE_PORT"; DefaultPort = 8023
        Required = @("DB_URL", "DB_USERNAME", "DB_PASSWORD", "SERVICE_SIGNING_SECRET")
        SensitiveAllowed = @("SERVICE_SIGNING_SECRET")
    }
    "ingestion-service" = @{
        PortVariable = "INGESTION_SERVICE_PORT"; DefaultPort = 8024
        Required = @("DB_URL", "DB_USERNAME", "DB_PASSWORD", "SERVICE_SIGNING_SECRET")
        SensitiveAllowed = @("SERVICE_SIGNING_SECRET")
    }
    "reconciliation-service" = @{
        PortVariable = "RECONCILIATION_SERVICE_PORT"; DefaultPort = 8026
        Required = @("DB_URL", "DB_USERNAME", "DB_PASSWORD", "SERVICE_SIGNING_SECRET")
        SensitiveAllowed = @("SERVICE_SIGNING_SECRET")
    }
    "calculation-service" = @{
        PortVariable = "CALCULATION_SERVICE_PORT"; DefaultPort = 8025
        Required = @("DB_URL", "DB_USERNAME", "DB_PASSWORD", "SERVICE_SIGNING_SECRET")
        SensitiveAllowed = @("SERVICE_SIGNING_SECRET")
    }
    "reporting-service" = @{
        PortVariable = "REPORTING_SERVICE_PORT"; DefaultPort = 8027
        Required = @("DB_URL", "DB_USERNAME", "DB_PASSWORD", "SERVICE_SIGNING_SECRET")
        SensitiveAllowed = @("SERVICE_SIGNING_SECRET")
    }
    "notification-service" = @{
        PortVariable = "NOTIFICATION_SERVICE_PORT"; DefaultPort = 8028
        Required = @("DB_URL", "DB_USERNAME", "DB_PASSWORD", "SERVICE_SIGNING_SECRET")
        SensitiveAllowed = @("SERVICE_SIGNING_SECRET")
    }
}

$previousEnvironment = @{}
foreach ($entry in [Environment]::GetEnvironmentVariables("Process").GetEnumerator()) {
    $previousEnvironment[[string]$entry.Key] = [string]$entry.Value
}

function Restore-ProcessEnvironment {
    param([hashtable]$Snapshot)

    $currentNames = @([Environment]::GetEnvironmentVariables("Process").Keys)
    foreach ($name in $currentNames) {
        if (-not $Snapshot.ContainsKey([string]$name)) {
            [Environment]::SetEnvironmentVariable([string]$name, $null, "Process")
        }
    }
    foreach ($name in $Snapshot.Keys) {
        [Environment]::SetEnvironmentVariable([string]$name, $Snapshot[$name], "Process")
    }
}

function Get-EndpointStatus {
    param([string]$Url)

    try {
        $response = Invoke-RestMethod -Uri $Url -Method Get -TimeoutSec 3 -ErrorAction Stop
        return [string]$response.status
    }
    catch {
        return $null
    }
}

function Get-ListeningProcessIds {
    param([int]$Port)

    return @(
        Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue |
            Select-Object -ExpandProperty OwningProcess -Unique
    )
}

function Get-ProcessCommandLine {
    param([int]$ProcessId)

    $processInfo = Get-CimInstance Win32_Process -Filter "ProcessId=$ProcessId" -ErrorAction SilentlyContinue
    if ($null -eq $processInfo) {
        return $null
    }
    return [string]$processInfo.CommandLine
}

try {
    if (-not (Test-Path -LiteralPath $modulePom -PathType Leaf)) {
        throw "Maven module was not found for service: $Service"
    }

    & $loader -EnvFile $EnvFile -Service $Service
    if ($DisableDevelopmentSeed -and $Service -ne "identity-service") {
        throw "-DisableDevelopmentSeed is valid only for identity-service"
    }

    if ($env:SPRING_PROFILES_ACTIVE -notmatch '(^|,)local(,|$)') {
        throw "The development runner requires SPRING_PROFILES_ACTIVE to include local"
    }
    if ($env:EUREKA_SECURITY_ENABLED -notmatch '^(false|0|no)$') {
        throw "The development runner requires EUREKA_SECURITY_ENABLED=false"
    }

    foreach ($name in @("OUTBOX_ENABLED")) {
        $value = [Environment]::GetEnvironmentVariable($name, "Process")
        if ($value -match '^(true|1|yes)$') {
            throw "$name must be false for local runtime verification"
        }
        [Environment]::SetEnvironmentVariable($name, "false", "Process")
    }
    $seedSetting = [Environment]::GetEnvironmentVariable("DEVELOPMENT_USER_SEED_ENABLED", "Process")
    if ($DisableDevelopmentSeed) {
        [Environment]::SetEnvironmentVariable("DEVELOPMENT_USER_SEED_ENABLED", "false", "Process")
    }
    elseif ($seedSetting -match '^(true|1|yes)$') {
        throw "Development seeding is enabled in the environment; disable it before startup"
    }
    [Environment]::SetEnvironmentVariable("DEVELOPMENT_USER_SEED_ENABLED", "false", "Process")
    foreach ($name in @(
        "DEFAULT_EMPLOYEE_PASSWORD", "DEVELOPMENT_EMPLOYEES_JSON",
        "DEVELOPMENT_ROLE_PERMISSIONS_JSON", "DEVELOPMENT_BANKS_JSON",
        "DEVELOPMENT_USER_SEED_DRY_RUN"
    )) {
        [Environment]::SetEnvironmentVariable($name, $null, "Process")
    }

    $allManagedSecrets = @("BASELTRACK_SECRET", "JWT_SECRET", "SERVICE_SIGNING_SECRET")
    $sensitiveAllowlist = $serviceSettings[$Service].SensitiveAllowed
    foreach ($name in $allManagedSecrets) {
        if ($sensitiveAllowlist -notcontains $name -and
            -not [string]::IsNullOrWhiteSpace(
                [Environment]::GetEnvironmentVariable($name, "Process"))) {
            throw "Sensitive environment isolation failed for $Service variable: $name"
        }
    }
    if ($Service -ne "eureka-server") {
        if ([string]::IsNullOrWhiteSpace($env:EUREKA_URL)) {
            throw "Required runtime variable is missing: EUREKA_URL"
        }
        foreach ($name in $serviceSettings[$Service].Required) {
            if ([string]::IsNullOrWhiteSpace(
                    [Environment]::GetEnvironmentVariable($name, "Process"))) {
                throw "Required runtime variable is missing: $name"
            }
        }
    }

    if (-not [string]::IsNullOrWhiteSpace($EurekaUrlOverride)) {
        if ($Service -eq "eureka-server" -or
            $EurekaUrlOverride -notmatch '^http://(127\.0\.0\.1|localhost):\d+/eureka/?$') {
            throw "Eureka URL override is valid only for a loopback Eureka client"
        }
        [Environment]::SetEnvironmentVariable("EUREKA_URL", $EurekaUrlOverride, "Process")
    }

    $portSetting = $serviceSettings[$Service]
    $portText = [Environment]::GetEnvironmentVariable($portSetting.PortVariable, "Process")
    if ([string]::IsNullOrWhiteSpace($portText)) {
        $port = [int]$portSetting.DefaultPort
    }
    elseif ($portText -match '^\d{1,5}$' -and [int]$portText -ge 1 -and [int]$portText -le 65535) {
        $port = [int]$portText
    }
    else {
        throw "$($portSetting.PortVariable) must be a valid TCP port"
    }

    $serverBindAddress = [Environment]::GetEnvironmentVariable("SERVER_BIND_ADDRESS", "Process")
    if ([string]::IsNullOrWhiteSpace($serverBindAddress)) {
        $serverBindAddress = "127.0.0.1"
    }
    if ($serverBindAddress -eq "localhost") {
        $serverBindAddress = "127.0.0.1"
    }
    $parsedBindAddress = $null
    if (-not [System.Net.IPAddress]::TryParse($serverBindAddress, [ref]$parsedBindAddress) -or
        $parsedBindAddress.AddressFamily -ne [System.Net.Sockets.AddressFamily]::InterNetwork) {
        throw "SERVER_BIND_ADDRESS must be an IPv4 address, 127.0.0.1, or 0.0.0.0"
    }
    if (-not $parsedBindAddress.Equals([System.Net.IPAddress]::Any) -and
        -not [System.Net.IPAddress]::IsLoopback($parsedBindAddress)) {
        $localAddresses = @(
            Get-NetIPAddress -AddressFamily IPv4 -ErrorAction SilentlyContinue |
                Select-Object -ExpandProperty IPAddress
        )
        if ($localAddresses -notcontains $parsedBindAddress.ToString()) {
            throw "SERVER_BIND_ADDRESS must be assigned to this host, or set to 0.0.0.0"
        }
    }
    $serverBindAddress = $parsedBindAddress.ToString()

    $javaExecutable = $null
    if (-not [string]::IsNullOrWhiteSpace($env:JAVA_HOME)) {
        $javaHomeExecutable = Join-Path (Join-Path $env:JAVA_HOME "bin") "java.exe"
        if (Test-Path -LiteralPath $javaHomeExecutable -PathType Leaf) {
            $javaExecutable = $javaHomeExecutable
        }
    }
    if ([string]::IsNullOrWhiteSpace($javaExecutable)) {
        $javaCommand = Get-Command "java.exe" -CommandType Application -ErrorAction SilentlyContinue
        if ($null -eq $javaCommand) {
            $javaCommand = Get-Command "java" -CommandType Application -ErrorAction SilentlyContinue
        }
        if ($null -ne $javaCommand) {
            $javaExecutable = $javaCommand.Source
        }
    }
    if ([string]::IsNullOrWhiteSpace($javaExecutable)) {
        throw "Java executable was not found"
    }
    $priorErrorActionPreference = $ErrorActionPreference
    try {
        $ErrorActionPreference = "Continue"
        $versionOutput = & $javaExecutable -version 2>&1
    }
    finally {
        $ErrorActionPreference = $priorErrorActionPreference
    }
    $versionLine = [string]($versionOutput | Select-Object -First 1)
    $versionMatch = [regex]::Match($versionLine, '(?:version\s+")?(\d+)(?:\.\d+)?')
    if (-not $versionMatch.Success -or [int]$versionMatch.Groups[1].Value -ne 17) {
        throw "Java 17 is required; detected runtime version could not be validated"
    }

    $healthUrl = "http://127.0.0.1:$port/actuator/health"
    $readinessUrl = "http://127.0.0.1:$port/actuator/health/readiness"
    $listeners = @(Get-ListeningProcessIds -Port $port)
    if ($listeners.Count -gt 0) {
        if ($listeners.Count -ne 1) {
            throw "Port $port has multiple listener processes; refusing duplicate startup"
        }
        $listenerProcessId = [int]$listeners[0]
        $commandLine = Get-ProcessCommandLine -ProcessId $listenerProcessId
        if ([string]::IsNullOrWhiteSpace($commandLine) -or
            $commandLine -notmatch [regex]::Escape($modulePath) -or
            $commandLine -notmatch '\.jar|EurekaServerApplication') {
            throw "Port $port is already owned by PID $listenerProcessId, which is not identifiable as $Service; no process was terminated"
        }

        if ($Restart) {
            Stop-Process -Id $listenerProcessId -ErrorAction Stop
            $stopDeadline = (Get-Date).AddSeconds(30)
            do {
                Start-Sleep -Milliseconds 500
                $remainingProcess = Get-Process -Id $listenerProcessId -ErrorAction SilentlyContinue
                $remainingListeners = @(Get-ListeningProcessIds -Port $port)
            } while ((Get-Date) -lt $stopDeadline -and
                ($null -ne $remainingProcess -or $remainingListeners.Count -gt 0))
            if ($null -ne $remainingProcess -or $remainingListeners.Count -gt 0) {
                throw "Could not stop the verified $Service process on port $port"
            }
            Write-Host "Stopped verified $Service process PID $listenerProcessId before restart."
        }
        else {
            $healthStatus = Get-EndpointStatus -Url $healthUrl
            $readinessStatus = Get-EndpointStatus -Url $readinessUrl
            if ($healthStatus -ne "UP" -or $readinessStatus -ne "UP") {
                throw "Port $port is already owned by PID $listenerProcessId but the expected health/readiness endpoints are not UP; no process was terminated"
            }

            New-Item -ItemType Directory -Path $runtimeDirectory -Force | Out-Null
            Write-Host "$Service is already healthy and owned by PID $listenerProcessId; reusing it."
            return [pscustomobject]@{
                Service = $Service
                ProcessId = $listenerProcessId
                Port = $port
                Health = $healthStatus
                Readiness = $readinessStatus
                Status = "reused"
                StdoutLog = $stdoutLog
            }
        }
    }

    New-Item -ItemType Directory -Path $runtimeDirectory -Force | Out-Null

    $targetDirectory = Join-Path $modulePath "target"
    $jarCandidates = @(
        Get-ChildItem -LiteralPath $targetDirectory -Filter "$Service-*.jar" -File -ErrorAction SilentlyContinue |
            Where-Object { $_.Name -notmatch '(-sources|-javadoc|-tests|^original-)' }
    )
    $jar = $null
    if ($jarCandidates.Count -gt 0) {
        $jar = $jarCandidates | Sort-Object LastWriteTimeUtc -Descending | Select-Object -First 1
    }

    $latestSourceTime = (Get-Item -LiteralPath (Join-Path $root "pom.xml")).LastWriteTimeUtc
    foreach ($sourceFile in @(
            Get-ChildItem -LiteralPath $modulePath -File -Recurse -ErrorAction SilentlyContinue |
                Where-Object { $_.Name -eq "pom.xml" -or $_.FullName -match '\\src\\main\\' }
        )) {
        if ($sourceFile.LastWriteTimeUtc -gt $latestSourceTime) {
            $latestSourceTime = $sourceFile.LastWriteTimeUtc
        }
    }
    if ($null -eq $jar -or $latestSourceTime -gt $jar.LastWriteTimeUtc) {
        $maven = Get-Command "mvn" -ErrorAction SilentlyContinue
        if ($null -eq $maven) {
            throw "Maven executable was not found; cannot build the current $Service artifact"
        }
        Push-Location $root
        try {
            & $maven.Source -pl $Service -am -DskipTests package
            $buildExitCode = $LASTEXITCODE
        }
        finally {
            Pop-Location
        }
        if ($buildExitCode -ne 0) {
            throw "$Service Maven package failed with exit code $buildExitCode"
        }
        $jarCandidates = @(
            Get-ChildItem -LiteralPath $targetDirectory -Filter "$Service-*.jar" -File -ErrorAction SilentlyContinue |
                Where-Object { $_.Name -notmatch '(-sources|-javadoc|-tests|^original-)' }
        )
        if ($jarCandidates.Count -eq 0) {
            throw "Maven completed but no executable JAR was produced for $Service"
        }
        $jar = $jarCandidates | Sort-Object LastWriteTimeUtc -Descending | Select-Object -First 1
    }

    if (Test-Path -LiteralPath $stdoutLog -PathType Leaf) {
        Remove-Item -LiteralPath $stdoutLog -Force
    }
    [Environment]::SetEnvironmentVariable("LOG_DIR", $runtimeDirectory, "Process")
    $jarPath = [System.IO.Path]::GetFullPath($jar.FullName)
    $arguments = @(
        "-jar",
        ('"' + $jarPath + '"'),
        "--server.address=$serverBindAddress",
        "--spring.output.ansi.enabled=never"
    )
    $process = Start-Process -FilePath $javaExecutable -ArgumentList $arguments `
        -WorkingDirectory $root -WindowStyle Hidden -PassThru
    Write-Host "$Service launched as Java PID $($process.Id) using $($jar.Name); waiting for health and readiness."

    $deadline = (Get-Date).AddSeconds($HealthTimeoutSeconds)
    $healthStatus = $null
    $readinessStatus = $null
    while ((Get-Date) -lt $deadline) {
        $process.Refresh()
        if ($process.HasExited) {
            $exitCode = $process.ExitCode
            throw "$Service exited with code $exitCode. Log: $stdoutLog"
        }
        $healthStatus = Get-EndpointStatus -Url $healthUrl
        $readinessStatus = Get-EndpointStatus -Url $readinessUrl
        if ($healthStatus -eq "UP" -and $readinessStatus -eq "UP") {
            if ($Service -eq "eureka-server") {
                try {
                    $registry = Invoke-WebRequest -Uri "http://127.0.0.1:$port/eureka/apps" `
                        -Headers @{ Accept = "application/json" } -UseBasicParsing `
                        -TimeoutSec 5 -ErrorAction Stop
                    if ([int]$registry.StatusCode -ne 200) {
                        throw "Registry endpoint returned HTTP $([int]$registry.StatusCode)"
                    }
                }
                catch {
                    $healthStatus = "UP"
                    $readinessStatus = "UP"
                    Start-Sleep -Seconds 1
                    continue
                }
            }
            Write-Host "$Service is healthy and ready; PID $($process.Id), port $port."
            return [pscustomobject]@{
                Service = $Service
                ProcessId = $process.Id
                Port = $port
                Health = $healthStatus
                Readiness = $readinessStatus
                Status = "healthy"
                StdoutLog = $stdoutLog
            }
        }
        Start-Sleep -Seconds 1
    }

    throw "$Service did not become healthy and ready within $HealthTimeoutSeconds seconds. Process $($process.Id) remains running if still active; log: $stdoutLog"
}
finally {
    Restore-ProcessEnvironment -Snapshot $previousEnvironment
}
