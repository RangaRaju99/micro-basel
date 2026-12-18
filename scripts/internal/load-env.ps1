<#
.SYNOPSIS
    Loads and scopes BaselTrack environment variables.
.DESCRIPTION
    Reads the private environment file and exports only the variables needed by
    the selected service or Compose deployment. Secret values are never printed.
.MODULE
    Application Infrastructure
#>
param(
    [string]$EnvFile = ".env",
    [Parameter(Mandatory=$true)]
    [ValidateSet(
        "eureka-server", "api-gateway", "identity-service", "configuration-service",
        "ingestion-service", "calculation-service", "reconciliation-service",
        "reporting-service", "notification-service", "compose"
    )]
    [string]$Service,
    [string]$ExportFile
)

function Set-BaselTrackEnvironment {
    param([string]$InputFile, [string]$TargetService)

    $root = Resolve-Path (Join-Path $PSScriptRoot "..\..")
    if (-not [System.IO.Path]::IsPathRooted($InputFile)) {
        $InputFile = Join-Path $root $InputFile
    }
    if (-not (Test-Path -LiteralPath $InputFile -PathType Leaf)) {
        throw "Environment credential file was not found"
    }

    $managedSecrets = @("JWT_SECRET", "SERVICE_SIGNING_SECRET")
    $obsoleteSecrets = @("BASELTRACK_SECRET")
    $obsoleteSigningVariablePattern = '^[A-Z]+_TO_[A-Z]+_SIGNING_KEY$'
    foreach ($name in ($managedSecrets + $obsoleteSecrets)) {
        [Environment]::SetEnvironmentVariable($name, $null, "Process")
    }
    $targetOnlyVariables = @(
        "EUREKA_USERNAME", "EUREKA_PASSWORD", "DEVELOPMENT_USER_SEED_ENABLED",
        "DEFAULT_EMPLOYEE_PASSWORD", "DEVELOPMENT_EMPLOYEES_JSON",
        "DEVELOPMENT_ROLE_PERMISSIONS_JSON", "DEVELOPMENT_BANKS_JSON",
        "DEVELOPMENT_USER_SEED_DRY_RUN", "PASSWORD_RESET_EXPIRATION",
        "SESSION_ABSOLUTE_LIFETIME", "JWT_REFRESH_EXPIRATION", "OUTBOX_ENABLED",
        "OUTBOX_POLL_INTERVAL_MS", "OUTBOX_BATCH_SIZE"
    )
    foreach ($name in $targetOnlyVariables) {
        [Environment]::SetEnvironmentVariable($name, $null, "Process")
    }
    foreach ($name in [Environment]::GetEnvironmentVariables("Process").Keys) {
        if ($name -match $obsoleteSigningVariablePattern) {
            [Environment]::SetEnvironmentVariable([string]$name, $null, "Process")
            continue
        }
        if ($name -match '^(DB_|IDENTITY_DB_(USERNAME|PASSWORD)$|CONFIGURATION_DB_(USERNAME|PASSWORD)$|INGESTION_DB_(USERNAME|PASSWORD)$|CALCULATION_DB_(USERNAME|PASSWORD)$|RECONCILIATION_DB_(USERNAME|PASSWORD)$|REPORTING_DB_(USERNAME|PASSWORD)$|NOTIFICATION_DB_(USERNAME|PASSWORD)$)') {
            [Environment]::SetEnvironmentVariable([string]$name, $null, "Process")
        }
    }

    $values = @{}
    foreach ($rawLine in Get-Content -LiteralPath $InputFile) {
        $line = $rawLine.Trim()
        if ($line.Length -eq 0 -or $line.StartsWith("#")) {
            continue
        }
        $separator = $line.IndexOf("=")
        if ($separator -lt 1) {
            throw "Invalid environment entry in credential file"
        }
        $name = $line.Substring(0, $separator).Trim()
        $value = $line.Substring($separator + 1).Trim()
        if ($name -notmatch '^[A-Za-z_][A-Za-z0-9_]*$') {
            throw "Invalid environment variable name"
        }
        if ($values.ContainsKey($name)) {
            throw "Duplicate environment variable in credential file: $name"
        }
        if ($name -match $obsoleteSigningVariablePattern) {
            continue
        }
        if ($value.Length -ge 2 -and
            (($value[0] -eq '"' -and $value[$value.Length - 1] -eq '"') -or
             ($value[0] -eq "'" -and $value[$value.Length - 1] -eq "'"))) {
            $value = $value.Substring(1, $value.Length - 2)
        }
        if ($name -in @("DB_MIGRATION_USERNAME", "DB_MIGRATION_PASSWORD") -and
            [string]::IsNullOrWhiteSpace($value)) {
            continue
        }
        $values[$name] = $value
    }
    if ($values.ContainsKey("BASELTRACK_SECRET")) {
        throw "BASELTRACK_SECRET is obsolete; configure JWT_SECRET directly."
    }

    $databaseServices = @(
        "identity-service", "configuration-service", "ingestion-service",
        "calculation-service", "reconciliation-service", "reporting-service",
        "notification-service"
    )
    if ($databaseServices -contains $TargetService) {
        foreach ($name in @("DB_HOST", "DB_PORT", "DB_NAME", "DB_USERNAME", "DB_PASSWORD")) {
            if ([string]::IsNullOrWhiteSpace($values[$name])) {
                throw "$name is required for $TargetService"
            }
        }
        if ($values["DB_HOST"] -match '[:/\\?#\s]' -or
            $values["DB_NAME"] -notmatch '^[A-Za-z0-9_]+$' -or
            $values["DB_PORT"] -notmatch '^\d{1,5}$' -or
            [int]$values["DB_PORT"] -lt 1 -or [int]$values["DB_PORT"] -gt 65535) {
            throw "DB_HOST, DB_PORT, or DB_NAME is invalid"
        }

        $jdbcOptions = ""
        if (-not [string]::IsNullOrWhiteSpace($values["DB_URL"])) {
            $existingUrlMatch = [regex]::Match(
                $values["DB_URL"],
                '^jdbc:postgresql://[^/:,@]+(?::\d+)?/[^/?#]+(?<options>\?.*)?$')
            if (-not $existingUrlMatch.Success) {
                throw "DB_URL must be a PostgreSQL JDBC URL; its host and database are derived from DB_HOST/DB_PORT/DB_NAME"
            }
            $jdbcOptions = $existingUrlMatch.Groups["options"].Value
        }
        $sslMode = [string]$values["DB_SSL_MODE"]
        if (-not [string]::IsNullOrWhiteSpace($sslMode)) {
            if ($sslMode -notin @("disable", "allow", "prefer", "require", "verify-ca", "verify-full")) {
                throw "DB_SSL_MODE must be a PostgreSQL JDBC sslmode value"
            }
            $options = New-Object 'System.Collections.Generic.List[string]'
            foreach ($option in $jdbcOptions.TrimStart("?").Split("&")) {
                if (-not [string]::IsNullOrWhiteSpace($option) -and $option -notmatch '^sslmode=') {
                    $options.Add($option)
                }
            }
            $options.Add("sslmode=$sslMode")
            $jdbcOptions = "?" + [string]::Join("&", $options)
        }
        $values["DB_URL"] = "jdbc:postgresql://{0}:{1}/{2}{3}" -f `
            $values["DB_HOST"], $values["DB_PORT"], $values["DB_NAME"], $jdbcOptions

        if ($values.ContainsKey("JPA_DDL_AUTO")) {
            $ddlMode = [string]$values["JPA_DDL_AUTO"]
            if ([string]::IsNullOrWhiteSpace($ddlMode) -or
                $ddlMode -notin @("update", "validate", "none")) {
                throw "JPA_DDL_AUTO must be update, validate, or none; create/drop modes are refused"
            }
        }
    }

    $jwtBytes = $null
    $jwtSecret = $values["JWT_SECRET"]
    $requiresJwt = $TargetService -in @("api-gateway", "identity-service", "compose")
    if ($requiresJwt) {
        if ([string]::IsNullOrWhiteSpace($jwtSecret)) {
            throw "JWT_SECRET is required in the environment credential file"
        }
        try {
            $jwtBytes = [Convert]::FromBase64String($jwtSecret)
        }
        catch {
            throw "JWT_SECRET must be valid Base64"
        }
        if ($jwtBytes.Length -lt 32) {
            throw "JWT_SECRET must decode to at least 32 bytes"
        }
    }
    $serviceSigningSecret = $null
    $serviceSigningBytes = $null
    $serviceSigningSecret = $values["SERVICE_SIGNING_SECRET"]
    if ([string]::IsNullOrWhiteSpace($serviceSigningSecret)) {
        throw "SERVICE_SIGNING_SECRET is required in the environment credential file"
    }
    try {
        $serviceSigningBytes = [Convert]::FromBase64String($serviceSigningSecret)
    }
    catch {
        throw "SERVICE_SIGNING_SECRET must be valid Base64"
    }
    if ($serviceSigningBytes.Length -lt 32) {
        throw "SERVICE_SIGNING_SECRET must decode to at least 32 bytes"
    }
    if (-not [string]::IsNullOrWhiteSpace($jwtSecret) -and
        $jwtSecret -eq $serviceSigningSecret) {
        throw "JWT_SECRET and SERVICE_SIGNING_SECRET must be different keys"
    }

    $keyAssignments = @{
        "api-gateway" = @("JWT_SECRET", "SERVICE_SIGNING_SECRET")
        "identity-service" = @("JWT_SECRET", "SERVICE_SIGNING_SECRET")
        "configuration-service" = @("SERVICE_SIGNING_SECRET")
        "ingestion-service" = @("SERVICE_SIGNING_SECRET")
        "calculation-service" = @("SERVICE_SIGNING_SECRET")
        "reconciliation-service" = @("SERVICE_SIGNING_SECRET")
        "reporting-service" = @("SERVICE_SIGNING_SECRET")
        "notification-service" = @("SERVICE_SIGNING_SECRET")
        "eureka-server" = @("SERVICE_SIGNING_SECRET")
        "compose" = @("JWT_SECRET", "SERVICE_SIGNING_SECRET")
    }

    foreach ($name in $values.Keys) {
        if ($managedSecrets -contains $name -or
            $name -match $obsoleteSigningVariablePattern -or
            $name -match '^(IDENTITY|CONFIGURATION|INGESTION|CALCULATION|RECONCILIATION|REPORTING|NOTIFICATION)_DB_(USERNAME|PASSWORD)$') {
            continue
        }
        if ($name -match '^DB_' -and $TargetService -in @("api-gateway", "eureka-server")) {
            continue
        }
        if ($name -match '^FLYWAY_' -and $databaseServices -notcontains $TargetService) {
            continue
        }
        if ($name -in @("EUREKA_USERNAME", "EUREKA_PASSWORD") -and $TargetService -ne "eureka-server") {
            continue
        }
        if ($name -match '^(DEVELOPMENT_USER_SEED_ENABLED|DEFAULT_EMPLOYEE_PASSWORD|DEVELOPMENT_EMPLOYEES_JSON|DEVELOPMENT_ROLE_PERMISSIONS_JSON|DEVELOPMENT_BANKS_JSON|DEVELOPMENT_USER_SEED_DRY_RUN)$' -and
            $TargetService -notin @("identity-service", "compose")) {
            continue
        }
        if ($name -match '^OUTBOX_' -and $TargetService -notin @("identity-service", "compose")) {
            continue
        }
        if ($name -match '^JWT_(ISSUER|AUDIENCE|EXPIRATION|REFRESH_EXPIRATION)$' -and
            $TargetService -notin @("api-gateway", "identity-service", "compose")) {
            continue
        }
        if ($name -match '^(PASSWORD_RESET_EXPIRATION|SESSION_ABSOLUTE_LIFETIME)$' -and
            $TargetService -notin @("identity-service", "compose")) {
            continue
        }
        if ($name -eq "CORS_ALLOWED_ORIGINS" -and $TargetService -notin @("api-gateway", "compose")) {
            continue
        }
        [Environment]::SetEnvironmentVariable($name, $values[$name], "Process")
    }

    foreach ($name in $keyAssignments[$TargetService]) {
        if ($name -eq "SERVICE_SIGNING_SECRET") {
            [Environment]::SetEnvironmentVariable($name, $serviceSigningSecret, "Process")
            continue
        }
        if ($name -eq "JWT_SECRET") {
            [Environment]::SetEnvironmentVariable($name, $jwtSecret, "Process")
            continue
        }
    }

    if ($null -ne $jwtBytes) {
        [Array]::Clear($jwtBytes, 0, $jwtBytes.Length)
    }
    if ($null -ne $serviceSigningBytes) {
        [Array]::Clear($serviceSigningBytes, 0, $serviceSigningBytes.Length)
    }
    if (-not [string]::IsNullOrWhiteSpace($ExportFile)) {
        if (-not [System.IO.Path]::IsPathRooted($ExportFile)) {
            $ExportFile = Join-Path $root $ExportFile
        }
        $exportPath = [System.IO.Path]::GetFullPath($ExportFile)
        $exportDirectory = [System.IO.Path]::GetDirectoryName($exportPath)
        New-Item -ItemType Directory -Path $exportDirectory -Force | Out-Null

        $exportNames = New-Object 'System.Collections.Generic.HashSet[string]' ([StringComparer]::OrdinalIgnoreCase)
        foreach ($name in $values.Keys) {
            if ($null -ne [Environment]::GetEnvironmentVariable($name, "Process")) {
                [void]$exportNames.Add($name)
            }
        }
        foreach ($name in $keyAssignments[$TargetService]) {
            [void]$exportNames.Add($name)
        }

        $lines = New-Object 'System.Collections.Generic.List[string]'
        foreach ($name in ($exportNames | Sort-Object)) {
            $value = [Environment]::GetEnvironmentVariable($name, "Process")
            if ($null -eq $value) {
                continue
            }
            if ($value.Contains("`r") -or $value.Contains("`n")) {
                throw "Multiline values cannot be exported to a container environment file"
            }
            $escapedValue = $value.Replace("'", "\'")
            $lines.Add("$name='$escapedValue'")
        }
        try {
            [System.IO.File]::WriteAllLines($exportPath, $lines, (New-Object System.Text.UTF8Encoding($false)))

            $currentUser = [System.Security.Principal.WindowsIdentity]::GetCurrent().Name
            foreach ($securedPath in @($exportDirectory, $exportPath)) {
                $permissions = if ($securedPath -eq $exportDirectory) { "(OI)(CI)F" } else { "F" }
                $aclArguments = @(
                    $securedPath,
                    "/inheritance:r",
                    "/grant:r",
                    "${currentUser}:$permissions",
                    "/grant:r",
                    "*S-1-5-18:$permissions"
                )
                & icacls.exe @aclArguments | Out-Null
                if ($LASTEXITCODE -ne 0) {
                    throw "Unable to secure scoped runtime environment permissions"
                }
            }
        }
        catch {
            if (Test-Path -LiteralPath $exportPath -PathType Leaf) {
                Remove-Item -LiteralPath $exportPath -Force -ErrorAction Stop
            }
            throw
        }
        Write-Host "Exported scoped runtime environment for $TargetService."
    }
    Write-Host "Loaded environment for $TargetService; signing secrets were scoped to authorized services."
}

Set-BaselTrackEnvironment -InputFile $EnvFile -TargetService $Service
