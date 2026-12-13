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
    [switch]$DisableDevelopmentSeed
)

$ErrorActionPreference = "Stop"
$root = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$modulePath = Join-Path $root $Service
$modulePom = Join-Path $modulePath "pom.xml"
$loader = Join-Path $PSScriptRoot "load-env.ps1"

$serviceSettings = @{
    "eureka-server" = @{
        PortVariable = "EUREKA_PORT"; DefaultPort = 8761; Required = @()
        SensitiveAllowed = @()
    }
    "api-gateway" = @{
        PortVariable = "GATEWAY_PORT"; DefaultPort = 8080
        Required = @(
            "JWT_SECRET", "JWT_ISSUER", "JWT_AUDIENCE",
            "GATEWAY_TO_IDENTITY_SIGNING_KEY", "GATEWAY_TO_CONFIGURATION_SIGNING_KEY",
            "GATEWAY_TO_INGESTION_SIGNING_KEY", "GATEWAY_TO_CALCULATION_SIGNING_KEY",
            "GATEWAY_TO_RECONCILIATION_SIGNING_KEY", "GATEWAY_TO_REPORTING_SIGNING_KEY",
            "GATEWAY_TO_NOTIFICATION_SIGNING_KEY"
        ); SensitiveAllowed = @(
            "JWT_SECRET", "GATEWAY_TO_IDENTITY_SIGNING_KEY",
            "GATEWAY_TO_CONFIGURATION_SIGNING_KEY", "GATEWAY_TO_INGESTION_SIGNING_KEY",
            "GATEWAY_TO_CALCULATION_SIGNING_KEY", "GATEWAY_TO_RECONCILIATION_SIGNING_KEY",
            "GATEWAY_TO_REPORTING_SIGNING_KEY", "GATEWAY_TO_NOTIFICATION_SIGNING_KEY"
        )
    }
    "identity-service" = @{
        PortVariable = "IDENTITY_SERVICE_PORT"; DefaultPort = 8081
        Required = @(
            "DB_URL", "DB_USERNAME", "DB_PASSWORD", "JWT_SECRET", "JWT_ISSUER",
            "JWT_AUDIENCE", "GATEWAY_TO_IDENTITY_SIGNING_KEY",
            "IDENTITY_TO_CONFIGURATION_SIGNING_KEY"
        ); SensitiveAllowed = @(
            "JWT_SECRET", "GATEWAY_TO_IDENTITY_SIGNING_KEY",
            "IDENTITY_TO_CONFIGURATION_SIGNING_KEY"
        )
    }
    "configuration-service" = @{
        PortVariable = "CONFIGURATION_SERVICE_PORT"; DefaultPort = 8082
        Required = @(
            "DB_URL", "DB_USERNAME", "DB_PASSWORD", "GATEWAY_TO_CONFIGURATION_SIGNING_KEY",
            "IDENTITY_TO_CONFIGURATION_SIGNING_KEY"
        ); SensitiveAllowed = @(
            "GATEWAY_TO_CONFIGURATION_SIGNING_KEY", "IDENTITY_TO_CONFIGURATION_SIGNING_KEY"
        )
    }
    "ingestion-service" = @{
        PortVariable = "INGESTION_SERVICE_PORT"; DefaultPort = 8083
        Required = @("DB_URL", "DB_USERNAME", "DB_PASSWORD", "GATEWAY_TO_INGESTION_SIGNING_KEY")
        SensitiveAllowed = @("GATEWAY_TO_INGESTION_SIGNING_KEY")
    }
    "reconciliation-service" = @{
        PortVariable = "RECONCILIATION_SERVICE_PORT"; DefaultPort = 8085
        Required = @(
            "DB_URL", "DB_USERNAME", "DB_PASSWORD", "GATEWAY_TO_RECONCILIATION_SIGNING_KEY",
            "CALCULATION_TO_RECONCILIATION_SIGNING_KEY"
        ); SensitiveAllowed = @(
            "GATEWAY_TO_RECONCILIATION_SIGNING_KEY", "CALCULATION_TO_RECONCILIATION_SIGNING_KEY"
        )
    }
    "calculation-service" = @{
        PortVariable = "CALCULATION_SERVICE_PORT"; DefaultPort = 8084
        Required = @(
            "DB_URL", "DB_USERNAME", "DB_PASSWORD", "GATEWAY_TO_CALCULATION_SIGNING_KEY",
            "CALCULATION_TO_RECONCILIATION_SIGNING_KEY"
        ); SensitiveAllowed = @(
            "GATEWAY_TO_CALCULATION_SIGNING_KEY", "CALCULATION_TO_RECONCILIATION_SIGNING_KEY"
        )
    }
    "reporting-service" = @{
        PortVariable = "REPORTING_SERVICE_PORT"; DefaultPort = 8086
        Required = @("DB_URL", "DB_USERNAME", "DB_PASSWORD", "GATEWAY_TO_REPORTING_SIGNING_KEY")
        SensitiveAllowed = @("GATEWAY_TO_REPORTING_SIGNING_KEY")
    }
    "notification-service" = @{
        PortVariable = "NOTIFICATION_SERVICE_PORT"; DefaultPort = 8087
        Required = @("DB_URL", "DB_USERNAME", "DB_PASSWORD", "GATEWAY_TO_NOTIFICATION_SIGNING_KEY")
        SensitiveAllowed = @("GATEWAY_TO_NOTIFICATION_SIGNING_KEY")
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

function Save-StartupEvidence {
    param(
        [string]$Status,
        [int]$Port,
        [Nullable[int]]$ProcessId,
        [string]$JarPath,
        [string]$JavaVersion,
        [string]$StartedAt,
        [string]$HealthStatus,
        [string]$ReadinessStatus,
        [string]$StdoutLog,
        [string]$StderrLog,
        [string]$ErrorMessage
    )

    $evidencePath = Join-Path $runtimeDirectory "process.json"
    $evidence = [ordered]@{
        application = $Service
        status = $Status
        processId = $ProcessId
        port = $Port
        profile = "local"
        javaVersion = $JavaVersion
        jarPath = $JarPath
        startedAtUtc = $StartedAt
        health = $HealthStatus
        readiness = $ReadinessStatus
        stdoutLog = $StdoutLog
        stderrLog = $StderrLog
        error = $ErrorMessage
        checkedAtUtc = [DateTimeOffset]::UtcNow.ToString("o")
    }
    $evidence | ConvertTo-Json -Depth 4 |
        Set-Content -LiteralPath $evidencePath -Encoding UTF8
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
        throw "Local startup requires SPRING_PROFILES_ACTIVE to include local"
    }
    if ($env:EUREKA_SECURITY_ENABLED -notmatch '^(false|0|no)$') {
        throw "Local startup requires EUREKA_SECURITY_ENABLED=false"
    }

    foreach ($name in @("MAIL_ENABLED", "OUTBOX_ENABLED")) {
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

    $allManagedSecrets = @(
        "BASELTRACK_SECRET", "JWT_SECRET",
        "GATEWAY_TO_IDENTITY_SIGNING_KEY", "GATEWAY_TO_CONFIGURATION_SIGNING_KEY",
        "GATEWAY_TO_INGESTION_SIGNING_KEY", "GATEWAY_TO_CALCULATION_SIGNING_KEY",
        "GATEWAY_TO_RECONCILIATION_SIGNING_KEY", "GATEWAY_TO_REPORTING_SIGNING_KEY",
        "GATEWAY_TO_NOTIFICATION_SIGNING_KEY", "IDENTITY_TO_CONFIGURATION_SIGNING_KEY",
        "CALCULATION_TO_RECONCILIATION_SIGNING_KEY"
    )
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
            throw "Eureka URL override is valid only for a local Eureka client"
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

    $healthUrl = "http://127.0.0.1:$port/actuator/health"
    $readinessUrl = "http://127.0.0.1:$port/actuator/health/readiness"
    $listeners = @(Get-ListeningProcessIds -Port $port)
    if ($listeners.Count -gt 0) {
        $healthStatus = Get-EndpointStatus -Url $healthUrl
        $readinessStatus = Get-EndpointStatus -Url $readinessUrl
        if ($healthStatus -ne "UP" -or $readinessStatus -ne "UP") {
            throw "Port $port is already owned by PID(s) $($listeners -join ',') but the expected health/readiness endpoints are not UP; no process was terminated"
        }
        if ($listeners.Count -ne 1) {
            throw "Port $port has multiple listener processes; refusing duplicate startup"
        }
        $commandLine = Get-ProcessCommandLine -ProcessId ([int]$listeners[0])
        if ($commandLine -notmatch [regex]::Escape($Service) -or
            $commandLine -notmatch '\.jar|EurekaServerApplication') {
            throw "Port $port is healthy but its owner is not identifiable as $Service; no duplicate was started"
        }

        $runtimeDirectory = Join-Path $root ("logs\runtime\" + $Service)
        New-Item -ItemType Directory -Path $runtimeDirectory -Force | Out-Null
        Save-StartupEvidence -Status "reused" -Port $port -ProcessId ([int]$listeners[0]) `
            -JarPath "" -JavaVersion "" -StartedAt "" -HealthStatus $healthStatus `
            -ReadinessStatus $readinessStatus -StdoutLog "" -StderrLog "" -ErrorMessage ""
        Write-Host "$Service is already healthy and owned by PID $($listeners[0]); reusing it."
        return [pscustomobject]@{
            Service = $Service
            ProcessId = [int]$listeners[0]
            Port = $port
            Health = $healthStatus
            Readiness = $readinessStatus
            Status = "reused"
            StdoutLog = ""
            StderrLog = ""
        }
    }

    $runtimeDirectory = Join-Path $root ("logs\runtime\" + $Service)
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
        $buildLog = Join-Path $runtimeDirectory ("build-" + (Get-Date -Format "yyyyMMdd-HHmmssfff") + ".log")
        Push-Location $root
        try {
            $buildOutput = & $maven.Source -pl $Service -am -DskipTests package 2>&1
            $buildExitCode = $LASTEXITCODE
            $buildOutput | Out-File -LiteralPath $buildLog -Encoding UTF8
        }
        finally {
            Pop-Location
        }
        if ($buildExitCode -ne 0) {
            throw "$Service Maven package failed with exit code $buildExitCode; see $buildLog"
        }
        $jarCandidates = @(
            Get-ChildItem -LiteralPath $targetDirectory -Filter "$Service-*.jar" -File -ErrorAction SilentlyContinue |
                Where-Object { $_.Name -notmatch '(-sources|-javadoc|-tests|^original-)' }
        )
        if ($jarCandidates.Count -eq 0) {
            throw "Maven completed but no executable JAR was produced for $Service; see $buildLog"
        }
        $jar = $jarCandidates | Sort-Object LastWriteTimeUtc -Descending | Select-Object -First 1
    }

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
    if (-not $versionMatch.Success -or [int]$versionMatch.Groups[1].Value -lt 17) {
        throw "Java 17 or newer is required; detected runtime version could not be validated"
    }

    $timestamp = Get-Date -Format "yyyyMMdd-HHmmssfff"
    $stdoutLog = Join-Path $runtimeDirectory ("stdout-" + $timestamp + ".log")
    $stderrLog = Join-Path $runtimeDirectory ("stderr-" + $timestamp + ".log")
    $startedAt = [DateTimeOffset]::UtcNow.ToString("o")
    $jarPath = [System.IO.Path]::GetFullPath($jar.FullName)
    $arguments = @(
        "-jar",
        ('"' + $jarPath + '"'),
        "--server.address=127.0.0.1",
        "--spring.output.ansi.enabled=never"
    )
    $process = Start-Process -FilePath $javaExecutable -ArgumentList $arguments `
        -WorkingDirectory $root -RedirectStandardOutput $stdoutLog `
        -RedirectStandardError $stderrLog -PassThru
    Save-StartupEvidence -Status "starting" -Port $port -ProcessId $process.Id `
        -JarPath $jarPath -JavaVersion $versionLine -StartedAt $startedAt `
        -HealthStatus "STARTING" -ReadinessStatus "STARTING" `
        -StdoutLog $stdoutLog -StderrLog $stderrLog -ErrorMessage ""
    Write-Host "$Service launched as Java PID $($process.Id) using $($jar.Name); waiting for health and readiness."

    $deadline = (Get-Date).AddSeconds($HealthTimeoutSeconds)
    $healthStatus = $null
    $readinessStatus = $null
    while ((Get-Date) -lt $deadline) {
        $process.Refresh()
        if ($process.HasExited) {
            $exitCode = $process.ExitCode
            Save-StartupEvidence -Status "failed" -Port $port -ProcessId $process.Id `
                -JarPath $jarPath -JavaVersion $versionLine -StartedAt $startedAt `
                -HealthStatus "DOWN" -ReadinessStatus "DOWN" `
                -StdoutLog $stdoutLog -StderrLog $stderrLog `
                -ErrorMessage "Java process exited with code $exitCode"
            throw "$Service exited with code $exitCode. Logs: $stdoutLog and $stderrLog"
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
            Save-StartupEvidence -Status "healthy" -Port $port -ProcessId $process.Id `
                -JarPath $jarPath -JavaVersion $versionLine -StartedAt $startedAt `
                -HealthStatus $healthStatus -ReadinessStatus $readinessStatus `
                -StdoutLog $stdoutLog -StderrLog $stderrLog -ErrorMessage ""
            Write-Host "$Service is healthy and ready; PID $($process.Id), port $port."
            return [pscustomobject]@{
                Service = $Service
                ProcessId = $process.Id
                Port = $port
                Health = $healthStatus
                Readiness = $readinessStatus
                Status = "healthy"
                StdoutLog = $stdoutLog
                StderrLog = $stderrLog
            }
        }
        Start-Sleep -Seconds 1
    }

    Save-StartupEvidence -Status "unready" -Port $port -ProcessId $process.Id `
        -JarPath $jarPath -JavaVersion $versionLine -StartedAt $startedAt `
        -HealthStatus ([string]$healthStatus) -ReadinessStatus ([string]$readinessStatus) `
        -StdoutLog $stdoutLog -StderrLog $stderrLog `
        -ErrorMessage "Health/readiness did not report UP within $HealthTimeoutSeconds seconds"
    throw "$Service did not become healthy and ready within $HealthTimeoutSeconds seconds. Process $($process.Id) remains running if still active; logs: $stdoutLog and $stderrLog"
}
finally {
    Restore-ProcessEnvironment -Snapshot $previousEnvironment
}
