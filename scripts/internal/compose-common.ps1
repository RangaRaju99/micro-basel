$script:BaselTrackServices = @(
    [pscustomobject]@{ Name = "api-gateway"; Port = 8020; Database = $false; Schema = "" },
    [pscustomobject]@{ Name = "eureka-server"; Port = 8021; Database = $false; Schema = "" },
    [pscustomobject]@{ Name = "identity-service"; Port = 8022; Database = $true; Schema = "identity_schema" },
    [pscustomobject]@{ Name = "configuration-service"; Port = 8023; Database = $true; Schema = "configuration_schema" },
    [pscustomobject]@{ Name = "ingestion-service"; Port = 8024; Database = $true; Schema = "ingestion_schema" },
    [pscustomobject]@{ Name = "calculation-service"; Port = 8025; Database = $true; Schema = "calculation_schema" },
    [pscustomobject]@{ Name = "reconciliation-service"; Port = 8026; Database = $true; Schema = "reconciliation_schema" },
    [pscustomobject]@{ Name = "reporting-service"; Port = 8027; Database = $true; Schema = "reporting_schema" },
    [pscustomobject]@{ Name = "notification-service"; Port = 8028; Database = $true; Schema = "notification_schema" }
)

function Get-BaselTrackRoot {
    (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path
}

function Resolve-BaselTrackEnvironmentFile {
    param(
        [Parameter(Mandatory = $true)]
        [ValidateSet("Local", "Stage")]
        [string]$Environment,
        [string]$EnvFilePath
    )

    $root = Get-BaselTrackRoot
    if ([string]::IsNullOrWhiteSpace($EnvFilePath)) {
        if ($Environment -eq "Stage") {
            throw "Stage operations require the Jenkins Stage Secret File path."
        }
        $EnvFilePath = Join-Path $root ".env"
    }
    elseif (-not [System.IO.Path]::IsPathRooted($EnvFilePath)) {
        $EnvFilePath = Join-Path $root $EnvFilePath
    }
    if (-not (Test-Path -LiteralPath $EnvFilePath -PathType Leaf)) {
        throw "The selected environment file was not found."
    }
    (Resolve-Path -LiteralPath $EnvFilePath).Path
}

function Read-BaselTrackEnvironmentFile {
    param([Parameter(Mandatory = $true)][string]$Path)

    $values = @{}
    foreach ($rawLine in Get-Content -LiteralPath $Path) {
        $line = $rawLine.Trim()
        if (-not $line -or $line.StartsWith("#")) {
            continue
        }
        $separator = $line.IndexOf("=")
        if ($separator -lt 1) {
            throw "The environment file contains an invalid entry."
        }
        $name = $line.Substring(0, $separator).Trim()
        $value = $line.Substring($separator + 1).Trim()
        if ($name -notmatch '^[A-Za-z_][A-Za-z0-9_]*$') {
            throw "The environment file contains an invalid variable name."
        }
        if ($values.ContainsKey($name)) {
            throw "The environment file contains a duplicate variable: $name"
        }
        if ($value.Length -ge 2 -and
            (($value[0] -eq '"' -and $value[$value.Length - 1] -eq '"') -or
             ($value[0] -eq "'" -and $value[$value.Length - 1] -eq "'"))) {
            $value = $value.Substring(1, $value.Length - 2)
        }
        $values[$name] = $value
    }
    $values
}

function Get-BaselTrackSecretBytes {
    param(
        [Parameter(Mandatory = $true)][string]$Name,
        [Parameter(Mandatory = $true)][string]$Value
    )

    try {
        $bytes = [Convert]::FromBase64String($Value)
    }
    catch {
        throw "$Name must be Base64 encoded."
    }
    if ($bytes.Length -lt 32) {
        [Array]::Clear($bytes, 0, $bytes.Length)
        throw "$Name must decode to at least 32 bytes."
    }
    $bytes
}

function Initialize-BaselTrackComposeContext {
    param(
        [Parameter(Mandatory = $true)]
        [ValidateSet("Local", "Stage")]
        [string]$Environment,
        [string]$EnvFilePath,
        [switch]$SkipSecretValidation
    )

    $root = Get-BaselTrackRoot
    $environmentFile = Resolve-BaselTrackEnvironmentFile -Environment $Environment -EnvFilePath $EnvFilePath
    $values = Read-BaselTrackEnvironmentFile -Path $environmentFile

    if (-not $SkipSecretValidation) {
        if ($values.ContainsKey("BASELTRACK_SECRET")) {
            throw "BASELTRACK_SECRET is obsolete. Configure separate JWT_SECRET and SERVICE_SIGNING_SECRET values."
        }
        $jwtBytes = Get-BaselTrackSecretBytes -Name "JWT_SECRET" -Value ([string]$values["JWT_SECRET"])
        $signingBytes = Get-BaselTrackSecretBytes -Name "SERVICE_SIGNING_SECRET" -Value ([string]$values["SERVICE_SIGNING_SECRET"])
        try {
            if ([Convert]::ToBase64String($jwtBytes) -eq [Convert]::ToBase64String($signingBytes)) {
                throw "JWT_SECRET and SERVICE_SIGNING_SECRET must be different keys."
            }
        }
        finally {
            [Array]::Clear($jwtBytes, 0, $jwtBytes.Length)
            [Array]::Clear($signingBytes, 0, $signingBytes.Length)
        }

        foreach ($name in @("JWT_ISSUER", "JWT_AUDIENCE", "JWT_EXPIRATION", "CORS_ALLOWED_ORIGINS")) {
            if ([string]::IsNullOrWhiteSpace([string]$values[$name])) {
                throw "$name is required in the selected environment file."
            }
        }
        foreach ($name in @("JWT_EXPIRATION", "JWT_REFRESH_EXPIRATION", "PASSWORD_RESET_EXPIRATION", "SESSION_ABSOLUTE_LIFETIME")) {
            if ([string]$values[$name] -notmatch '^\d+$' -or [long]$values[$name] -lt 1) {
                throw "$name must be a positive integer duration in milliseconds."
            }
        }
        foreach ($name in @("DB_HOST", "DB_PORT", "DB_NAME", "DB_USERNAME", "DB_PASSWORD")) {
            if ([string]::IsNullOrWhiteSpace([string]$values[$name])) {
                throw "$name is required in the selected environment file."
            }
        }
        if ($values["DB_HOST"] -notmatch '^[A-Za-z0-9][A-Za-z0-9.-]*$') {
            throw "DB_HOST must be a hostname or IPv4 address without a port or URL path."
        }
        if ($values["DB_PORT"] -notmatch '^\d{1,5}$' -or
            [int]$values["DB_PORT"] -lt 1 -or [int]$values["DB_PORT"] -gt 65535) {
            throw "DB_PORT must be a valid TCP port."
        }
        if ($values["DB_NAME"] -notmatch '^[A-Za-z0-9_]+$') {
            throw "DB_NAME must contain only letters, digits, or underscores."
        }
        if ($Environment -eq "Stage" -and $values["DB_HOST"] -match '^(localhost|127\.0\.0\.1)$') {
            throw "Stage DB_HOST must be reachable from the Stage Podman host."
        }
        if ($Environment -eq "Stage" -and [string]$values["JPA_DDL_AUTO"] -ne "validate") {
            throw "JPA_DDL_AUTO must be validate in Stage."
        }
        if (-not [string]::IsNullOrWhiteSpace([string]$values["SPRING_PROFILES_ACTIVE"]) -and
            [string]$values["SPRING_PROFILES_ACTIVE"] -ne $Environment.ToLowerInvariant()) {
            throw "SPRING_PROFILES_ACTIVE must be '$($Environment.ToLowerInvariant())' for this environment."
        }
        if ([string]$values["EUREKA_SECURITY_ENABLED"] -match '^(?i:true|1|yes)$' -and
            ([string]::IsNullOrWhiteSpace([string]$values["EUREKA_USERNAME"]) -or
             [string]::IsNullOrWhiteSpace([string]$values["EUREKA_PASSWORD"]))) {
            throw "EUREKA_USERNAME and EUREKA_PASSWORD are required when Eureka security is enabled."
        }
    }

    $eurekaInternalUrl = "http://eureka-server:8021/eureka/"
    if ([string]$values["EUREKA_SECURITY_ENABLED"] -match '^(?i:true|1|yes)$') {
        $username = [Uri]::EscapeDataString([string]$values["EUREKA_USERNAME"])
        $password = [Uri]::EscapeDataString([string]$values["EUREKA_PASSWORD"])
        $eurekaInternalUrl = "http://${username}:${password}@eureka-server:8021/eureka/"
    }

    $profile = $Environment.ToLowerInvariant()
    $ddlMode = if ($Environment -eq "Stage") { "validate" } else { "update" }
    if (-not [string]::IsNullOrWhiteSpace([string]$values["JPA_DDL_AUTO"])) {
        $ddlMode = [string]$values["JPA_DDL_AUTO"]
    }
    $containerDbHost = [string]$values["DB_HOST"]
    if ($Environment -eq "Local" -and $containerDbHost -match '^(localhost|127\.0\.0\.1)$') {
        $containerDbHost = "host.containers.internal"
    }
    $migrationUsername = [string]$values["DB_MIGRATION_USERNAME"]
    $migrationPassword = [string]$values["DB_MIGRATION_PASSWORD"]
    if (-not $SkipSecretValidation -and
        ([string]::IsNullOrWhiteSpace($migrationUsername) -xor
         [string]::IsNullOrWhiteSpace($migrationPassword))) {
        throw "Configure both DB_MIGRATION_USERNAME and DB_MIGRATION_PASSWORD, or leave both unset."
    }
    if ([string]::IsNullOrWhiteSpace($migrationUsername)) {
        $migrationUsername = [string]$values["DB_USERNAME"]
    }
    if ([string]::IsNullOrWhiteSpace($migrationPassword)) {
        $migrationPassword = [string]$values["DB_PASSWORD"]
    }

    $registryHost = [string]$env:REGISTRY_HOST
    if ([string]::IsNullOrWhiteSpace($registryHost)) {
        if ($Environment -eq "Stage") {
            throw "The Stage registry host must be configured by Jenkins."
        }
        $registryHost = "localhost:5000"
    }
    if ($registryHost -notmatch '^[A-Za-z0-9][A-Za-z0-9.-]*(?::\d{1,5})?$') {
        throw "The configured registry host is invalid."
    }
    if (-not [string]::IsNullOrWhiteSpace([string]$env:REGISTRY_TLS_VERIFY) -and
        [string]$env:REGISTRY_TLS_VERIFY -notin @("true", "false")) {
        throw "REGISTRY_TLS_VERIFY must be true or false."
    }

    [Environment]::SetEnvironmentVariable("SPRING_PROFILES_ACTIVE", $profile, "Process")
    [Environment]::SetEnvironmentVariable("JPA_DDL_AUTO", $ddlMode, "Process")
    [Environment]::SetEnvironmentVariable("DB_HOST", $containerDbHost, "Process")
    [Environment]::SetEnvironmentVariable("DB_MIGRATION_USERNAME", $migrationUsername, "Process")
    [Environment]::SetEnvironmentVariable("DB_MIGRATION_PASSWORD", $migrationPassword, "Process")
    [Environment]::SetEnvironmentVariable("EUREKA_INTERNAL_URL", $eurekaInternalUrl, "Process")
    [Environment]::SetEnvironmentVariable("REGISTRY_HOST", $registryHost, "Process")

    [pscustomobject]@{
        Environment = $Environment
        ProjectName = "baseltrack-$profile"
        EnvironmentFile = $environmentFile
        ComposeFile = Join-Path $root "docker-compose.yaml"
        Values = $values
        RegistryHost = $registryHost
        RegistryTlsVerify = ([string]$env:REGISTRY_TLS_VERIFY -ne "false")
        Ports = $script:BaselTrackServices
    }
}

function Get-BaselTrackImageReference {
    param(
        [Parameter(Mandatory = $true)][pscustomobject]$Context,
        [Parameter(Mandatory = $true)][string]$ServiceName
    )

    $variable = "IMAGE_TAG_" + $ServiceName.Replace("-", "_").ToUpperInvariant()
    $tag = [Environment]::GetEnvironmentVariable($variable, "Process")
    if ([string]::IsNullOrWhiteSpace($tag)) {
        throw "The image tag is not available for $ServiceName. Run Build first."
    }
    "$($Context.RegistryHost)/baseltrack/${ServiceName}:$tag"
}

function Set-BaselTrackImageTags {
    param([Parameter(Mandatory = $true)][string]$Root)

    foreach ($service in $script:BaselTrackServices) {
        $jar = Join-Path $Root (Join-Path $service.Name "target\$($service.Name)-1.0.0.jar")
        $dockerfile = Join-Path $Root (Join-Path $service.Name "Dockerfile")
        $dockerignore = Join-Path $Root ".dockerignore"
        foreach ($path in @($jar, $dockerfile, $dockerignore)) {
            if (-not (Test-Path -LiteralPath $path -PathType Leaf)) {
                throw "Required image input is missing: $([System.IO.Path]::GetFileName($path))"
            }
        }

        $parts = @(
            (Get-FileHash -LiteralPath $jar -Algorithm SHA256).Hash,
            (Get-FileHash -LiteralPath $dockerfile -Algorithm SHA256).Hash,
            (Get-FileHash -LiteralPath $dockerignore -Algorithm SHA256).Hash
        )
        $bytes = [Text.Encoding]::UTF8.GetBytes([string]::Join(":", $parts))
        $sha = [Security.Cryptography.SHA256]::Create()
        try {
            $fingerprint = [BitConverter]::ToString($sha.ComputeHash($bytes)).Replace("-", "").ToLowerInvariant()
        }
        finally {
            $sha.Dispose()
            [Array]::Clear($bytes, 0, $bytes.Length)
        }
        $tag = "fp-" + $fingerprint.Substring(0, 24)
        $variable = "IMAGE_TAG_" + $service.Name.Replace("-", "_").ToUpperInvariant()
        [Environment]::SetEnvironmentVariable($variable, $tag, "Process")
    }
}

function Set-BaselTrackPlaceholderImageTags {
    foreach ($service in $script:BaselTrackServices) {
        $variable = "IMAGE_TAG_" + $service.Name.Replace("-", "_").ToUpperInvariant()
        [Environment]::SetEnvironmentVariable($variable, "diagnostics", "Process")
    }
}

function Get-BaselTrackImageFingerprint {
    param([Parameter(Mandatory = $true)][string]$Image)

    $value = & podman image inspect --format '{{ index .Config.Labels "io.baseltrack.source-fingerprint" }}' $Image 2>$null
    if ($LASTEXITCODE -ne 0) {
        return $null
    }
    ([string]$value).Trim()
}

function Get-BaselTrackServiceFingerprint {
    param(
        [Parameter(Mandatory = $true)][string]$Root,
        [Parameter(Mandatory = $true)][string]$ServiceName
    )

    $jar = Join-Path $Root (Join-Path $ServiceName "target\$ServiceName-1.0.0.jar")
    $dockerfile = Join-Path $Root (Join-Path $ServiceName "Dockerfile")
    $dockerignore = Join-Path $Root ".dockerignore"
    $parts = @(
        (Get-FileHash -LiteralPath $jar -Algorithm SHA256).Hash,
        (Get-FileHash -LiteralPath $dockerfile -Algorithm SHA256).Hash,
        (Get-FileHash -LiteralPath $dockerignore -Algorithm SHA256).Hash
    )
    $bytes = [Text.Encoding]::UTF8.GetBytes([string]::Join(":", $parts))
    $sha = [Security.Cryptography.SHA256]::Create()
    try {
        [BitConverter]::ToString($sha.ComputeHash($bytes)).Replace("-", "").ToLowerInvariant()
    }
    finally {
        $sha.Dispose()
        [Array]::Clear($bytes, 0, $bytes.Length)
    }
}

function Assert-BaselTrackPodmanCompose {
    $podman = Get-Command podman -CommandType Application -ErrorAction SilentlyContinue
    if (-not $podman) {
        throw "Podman is required but was not found on PATH."
    }
    & $podman.Source info --format "{{.Host.Arch}}" *> $null
    if ($LASTEXITCODE -ne 0) {
        throw "Podman is installed but its configured container engine is not reachable."
    }
    & $podman.Source compose version *> $null
    if ($LASTEXITCODE -ne 0) {
        throw "Podman Compose provider is unavailable on this host."
    }
}

function Test-RegistryImage {
    param([Parameter(Mandatory = $true)][string]$Image)

    $output = & podman manifest inspect $Image 2>&1
    if ($LASTEXITCODE -eq 0) {
        return $true
    }
    $details = [string]::Join(" ", @($output | ForEach-Object { [string]$_ }))
    if ($details -match '(?i)manifest unknown|name unknown|manifest not found|not found|404|no such manifest') {
        return $false
    }
    throw "Unable to verify registry availability for the required image."
}

function Invoke-BaselTrackCompose {
    param(
        [Parameter(Mandatory = $true)][pscustomobject]$Context,
        [Parameter(Mandatory = $true)][string[]]$Arguments
    )

    $podman = (Get-Command podman -CommandType Application -ErrorAction Stop).Source
    $composeArguments = @(
        "compose", "--env-file", $Context.EnvironmentFile,
        "-f", $Context.ComposeFile, "-p", $Context.ProjectName
    ) + $Arguments
    & $podman @composeArguments
    if ($LASTEXITCODE -ne 0) {
        throw "Podman Compose failed for project $($Context.ProjectName)."
    }
}

function Test-BaselTrackHostPort {
    param(
        [Parameter(Mandatory = $true)][int]$Port,
        [Parameter(Mandatory = $true)][string]$ProjectName
    )

    $containerIds = @(& podman ps --all --filter "publish=$Port" --format "{{.ID}}" 2>$null)
    if ($LASTEXITCODE -ne 0) {
        throw "Unable to inspect containers publishing port $Port."
    }
    foreach ($containerId in $containerIds) {
        if ([string]::IsNullOrWhiteSpace($containerId)) {
            continue
        }
        $labels = & podman inspect --format "{{json .Config.Labels}}" $containerId 2>$null
        if ($LASTEXITCODE -ne 0) {
            throw "Unable to inspect the owner of host port $Port."
        }
        $labelData = $labels | ConvertFrom-Json
        $owner = [string]$labelData.'com.docker.compose.project'
        if (-not $owner) {
            $owner = [string]$labelData.'io.podman.compose.project'
        }
        if ($owner -ne $ProjectName) {
            throw "Host port $Port is already used by a container outside $ProjectName."
        }
    }
    if ($containerIds.Count -eq 0) {
        $listener = $null
        try {
            $listener = New-Object System.Net.Sockets.TcpListener([System.Net.IPAddress]::Any, $Port)
            $listener.Start()
        }
        catch {
            throw "Host port $Port is already in use outside $ProjectName."
        }
        finally {
            if ($null -ne $listener) {
                $listener.Stop()
            }
        }
    }
}
