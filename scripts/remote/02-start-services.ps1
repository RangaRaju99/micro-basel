param(
    [string]$EnvFile = ".env.remote",
    [ValidateRange(30, 600)]
    [int]$HealthTimeoutSeconds = 180,
    [ValidateRange(10, 180)]
    [int]$RegistrationTimeoutSeconds = 60
)

$ErrorActionPreference = "Stop"
$root = (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path
if (-not [System.IO.Path]::IsPathRooted($EnvFile)) {
    $EnvFile = Join-Path $root $EnvFile
}
if (-not (Test-Path -LiteralPath $EnvFile -PathType Leaf)) {
    throw "Remote environment file was not found"
}

$settings = @{}
foreach ($rawLine in Get-Content -LiteralPath $EnvFile) {
    $line = $rawLine.Trim()
    if ($line.Length -eq 0 -or $line.StartsWith("#")) {
        continue
    }
    $separator = $line.IndexOf("=")
    if ($separator -lt 1) {
        throw "Invalid entry in remote environment file"
    }
    $name = $line.Substring(0, $separator).Trim()
    $value = $line.Substring($separator + 1).Trim()
    if ($value.Length -ge 2 -and
        (($value[0] -eq '"' -and $value[$value.Length - 1] -eq '"') -or
         ($value[0] -eq "'" -and $value[$value.Length - 1] -eq "'"))) {
        $value = $value.Substring(1, $value.Length - 2)
    }
    if ($settings.ContainsKey($name)) {
        throw "Duplicate environment variable in remote environment file: $name"
    }
    $settings[$name] = $value
}

foreach ($name in @("DB_HOST", "DB_PORT", "DB_NAME", "DB_URL", "DB_USERNAME", "DB_PASSWORD")) {
    if ([string]::IsNullOrWhiteSpace($settings[$name])) {
        throw "Required remote database setting is missing: $name"
    }
}
if ($settings["DB_HOST"] -match '^(?i:localhost|127(?:\.\d{1,3}){3}|::1)$' -or
    $settings["DB_HOST"] -match '^(0\.0\.0\.0|::)$') {
    throw "The remote startup entrypoint requires a non-loopback, non-wildcard DB_HOST"
}
if ($settings["DB_PORT"] -notmatch '^\d{1,5}$' -or
    [int]$settings["DB_PORT"] -lt 1 -or [int]$settings["DB_PORT"] -gt 65535) {
    throw "DB_PORT must be a valid TCP port"
}
$dbUrlMatch = [regex]::Match(
    $settings["DB_URL"],
    '^jdbc:postgresql://([^:/]+):([0-9]+)/([^?]+)(?:\?.*)?$')
if (-not $dbUrlMatch.Success -or
    $dbUrlMatch.Groups[1].Value -ne $settings["DB_HOST"] -or
    $dbUrlMatch.Groups[2].Value -ne $settings["DB_PORT"] -or
    $dbUrlMatch.Groups[3].Value -ne $settings["DB_NAME"]) {
    throw "DB_URL must match DB_HOST, DB_PORT, and DB_NAME in the remote environment file"
}

$rootScript = Join-Path $PSScriptRoot "..\start-eureka.ps1"
& $rootScript -EnvFile $EnvFile -HealthTimeoutSeconds $HealthTimeoutSeconds

$rootScript = Join-Path $PSScriptRoot "..\start-business-services.ps1"
& $rootScript -EnvFile $EnvFile -HealthTimeoutSeconds $HealthTimeoutSeconds `
    -RegistrationTimeoutSeconds $RegistrationTimeoutSeconds
