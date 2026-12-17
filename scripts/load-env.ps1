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

    $root = Resolve-Path (Join-Path $PSScriptRoot "..")
    if (-not [System.IO.Path]::IsPathRooted($InputFile)) {
        $InputFile = Join-Path $root $InputFile
    }
    if (-not (Test-Path -LiteralPath $InputFile -PathType Leaf)) {
        throw "Environment credential file was not found"
    }

    $managedSecrets = @("BASELTRACK_SECRET", "JWT_SECRET", "SERVICE_SIGNING_SECRET")
    $obsoleteSigningVariablePattern = '^[A-Z]+_TO_[A-Z]+_SIGNING_KEY$'
    foreach ($name in $managedSecrets) {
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
        $values[$name] = $value
    }

    $masterBytes = $null
    $requiresJwt = $TargetService -in @("api-gateway", "identity-service", "compose")
    if ($requiresJwt) {
        $masterText = $values["BASELTRACK_SECRET"]
        if ([string]::IsNullOrWhiteSpace($masterText)) {
            throw "BASELTRACK_SECRET is required in the environment credential file"
        }
        try {
            $masterBytes = [Convert]::FromBase64String($masterText)
        }
        catch {
            throw "BASELTRACK_SECRET must be valid Base64"
        }
        if ($masterBytes.Length -lt 32) {
            throw "BASELTRACK_SECRET must decode to at least 32 bytes"
        }
    }
    $serviceSigningSecret = $null
    $serviceSigningBytes = $null
    if ($TargetService -ne "eureka-server") {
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
        "eureka-server" = @()
        "compose" = @("JWT_SECRET", "SERVICE_SIGNING_SECRET")
    }

    foreach ($name in $values.Keys) {
        if ($name -eq "BASELTRACK_SECRET" -or $managedSecrets -contains $name -or
            $name -match $obsoleteSigningVariablePattern -or
            $name -match '^(IDENTITY|CONFIGURATION|INGESTION|CALCULATION|RECONCILIATION|REPORTING|NOTIFICATION)_DB_(USERNAME|PASSWORD)$') {
            continue
        }
        if ($name -match '^DB_' -and $TargetService -in @("api-gateway", "eureka-server")) {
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

    if ($TargetService -ne "eureka-server") {
        foreach ($name in $keyAssignments[$TargetService]) {
            if ($name -eq "SERVICE_SIGNING_SECRET") {
                [Environment]::SetEnvironmentVariable($name, $serviceSigningSecret, "Process")
                continue
            }
            if ($name -eq "JWT_SECRET") {
                $label = "BaselTrack/v1/jwt/HS256"
            }
            $salt = [Text.Encoding]::UTF8.GetBytes("BaselTrack/HKDF-SHA256/v1")
            $extractor = New-Object System.Security.Cryptography.HMACSHA256
            $extractor.Key = $salt
            $pseudorandomKey = $extractor.ComputeHash($masterBytes)
            $extractor.Dispose()

            $expander = New-Object System.Security.Cryptography.HMACSHA256
            $expander.Key = $pseudorandomKey
            $info = [Text.Encoding]::UTF8.GetBytes($label)
            $blockInput = New-Object byte[] ($info.Length + 1)
            [Array]::Copy($info, $blockInput, $info.Length)
            $blockInput[$info.Length] = 1
            $derivedBytes = $expander.ComputeHash($blockInput)
            $expander.Dispose()
            [Environment]::SetEnvironmentVariable($name, [Convert]::ToBase64String($derivedBytes), "Process")
        }
    }

    if ($null -ne $masterBytes) {
        [Array]::Clear($masterBytes, 0, $masterBytes.Length)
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
    Write-Host "Loaded local environment for $TargetService; the master secret was not exported."
}

Set-BaselTrackEnvironment -InputFile $EnvFile -TargetService $Service
