param(
    [Parameter(Mandatory = $true)]
    [ValidateSet("dev", "stage")]
    [string]$Environment,
    [ValidateSet("prepare", "up")]
    [string]$Action = "prepare",
    [string]$EnvFile = $env:ENV_FILE,
    [string]$ConfigFile,
    [string]$RegistryUrl = $env:REGISTRY_URL,
    [string]$ImageTag = $env:IMAGE_TAG
)

$ErrorActionPreference = "Stop"
$root = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
if ([string]::IsNullOrWhiteSpace($EnvFile)) {
    $EnvFile = ".env"
}
if ([string]::IsNullOrWhiteSpace($ConfigFile)) {
    $ConfigFile = Join-Path $root "deployment\podman\$Environment.env"
}
elseif (-not [System.IO.Path]::IsPathRooted($ConfigFile)) {
    $ConfigFile = Join-Path $root $ConfigFile
}
if (-not [System.IO.Path]::IsPathRooted($EnvFile)) {
    $EnvFile = Join-Path $root $EnvFile
}
if (-not (Test-Path -LiteralPath $ConfigFile -PathType Leaf)) {
    $exampleFile = "$ConfigFile.example"
    if (Test-Path -LiteralPath $exampleFile -PathType Leaf) {
        $ConfigFile = $exampleFile
    }
    else {
        throw "Environment deployment settings are missing"
    }
}
if (-not (Test-Path -LiteralPath $EnvFile -PathType Leaf)) {
    throw "Private environment credential file was not found"
}

$settings = @{}
foreach ($rawLine in Get-Content -LiteralPath $ConfigFile) {
    $line = $rawLine.Trim()
    if ($line.Length -eq 0 -or $line.StartsWith("#")) {
        continue
    }
    $separator = $line.IndexOf("=")
    if ($separator -lt 1) {
        throw "Invalid environment deployment setting"
    }
    $name = $line.Substring(0, $separator).Trim()
    $value = $line.Substring($separator + 1).Trim()
    if ($name -notmatch '^[A-Za-z_][A-Za-z0-9_]*$' -or $settings.ContainsKey($name)) {
        throw "Invalid or duplicate environment deployment setting"
    }
    if ($value.Length -ge 2 -and
            (($value[0] -eq '"' -and $value[$value.Length - 1] -eq '"') -or
             ($value[0] -eq "'" -and $value[$value.Length - 1] -eq "'"))) {
        $value = $value.Substring(1, $value.Length - 2)
    }
    $settings[$name] = $value
}

if ($settings["DEPLOY_ENV"] -ne $Environment) {
    throw "Deployment settings do not match the selected environment"
}
if (-not [string]::IsNullOrWhiteSpace($RegistryUrl)) {
    $settings["REGISTRY_URL"] = $RegistryUrl
}
if (-not [string]::IsNullOrWhiteSpace($ImageTag)) {
    $settings["IMAGE_TAG"] = $ImageTag
}
elseif (-not [string]::IsNullOrWhiteSpace($env:BUILD_NUMBER)) {
    $settings["IMAGE_TAG"] = "$Environment-$env:BUILD_NUMBER"
}
if ([string]::IsNullOrWhiteSpace($settings["CONTAINER_DB_HOST"]) -or
        $settings["CONTAINER_DB_HOST"] -match '^(replace-|localhost$|127\.0\.0\.1$)') {
    throw "Configure a PostgreSQL host reachable from the Podman network"
}
if ($settings["REGISTRY_URL"] -match '^replace-' -or
        $settings["REGISTRY_URL"] -notmatch '^[A-Za-z0-9.-]+(?::[0-9]{1,5})?(?:/[A-Za-z0-9._-]+)*$') {
    throw "Registry URL has an invalid format"
}
if ($settings["IMAGE_TAG"] -notmatch '^[A-Za-z0-9_][A-Za-z0-9_.-]{0,127}$') {
    throw "Image tag has an invalid format"
}

foreach ($name in $settings.Keys) {
    [Environment]::SetEnvironmentVariable($name, $settings[$name], "Process")
}

$runtimeRoot = Join-Path ([System.IO.Path]::GetTempPath()) "BaselTrack\runtime-env\$Environment"
$runtimeDirectory = Join-Path $runtimeRoot ([Guid]::NewGuid().ToString("N"))
[Environment]::SetEnvironmentVariable("BASELTRACK_RUNTIME_ENV_DIR", $runtimeDirectory, "Process")
$services = @(
    "eureka-server", "api-gateway", "identity-service", "configuration-service",
    "ingestion-service", "calculation-service", "reconciliation-service",
    "reporting-service", "notification-service"
)
$loader = Join-Path $PSScriptRoot "load-env.ps1"
$powershell = Join-Path $PSHOME "powershell.exe"
if (-not (Test-Path -LiteralPath $powershell -PathType Leaf)) {
    $powershell = (Get-Command powershell.exe -ErrorAction Stop).Source
}

try {
    foreach ($service in $services) {
        $exportFile = Join-Path $runtimeDirectory "$service.env"
        & $powershell -NoProfile -ExecutionPolicy Bypass -File $loader `
            -EnvFile $EnvFile -Service $service -ExportFile $exportFile
        if ($LASTEXITCODE -ne 0) {
            throw "Scoped runtime environment generation failed for $service"
        }
    }

    if ($Action -eq "prepare") {
        Write-Host "DEV/STAGE settings and per-service environment scoping validated; no Podman command was run."
        return
    }

    $composeFile = Join-Path $root "deployment\podman\compose.yml"
    & podman compose --env-file $ConfigFile --file $composeFile up -d
    if ($LASTEXITCODE -ne 0) {
        throw "Podman Compose did not complete successfully"
    }
}
finally {
    if (Test-Path -LiteralPath $runtimeDirectory -PathType Container) {
        Remove-Item -LiteralPath $runtimeDirectory -Recurse -Force
    }
    [Environment]::SetEnvironmentVariable("BASELTRACK_RUNTIME_ENV_DIR", $null, "Process")
}
