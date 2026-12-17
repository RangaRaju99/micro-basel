param(
    [string]$EnvFile = ".env",
    [string]$PsqlPath,
    [switch]$Approved
)

if (-not $Approved) {
    throw "This is a one-time database initializer. Review the target and SQL, then rerun with -Approved."
}

$root = Resolve-Path (Join-Path $PSScriptRoot "..")
if (-not [System.IO.Path]::IsPathRooted($EnvFile)) {
    $EnvFile = Join-Path $root $EnvFile
}
if (-not (Test-Path -LiteralPath $EnvFile -PathType Leaf)) {
    throw "Environment credential file was not found"
}

$values = @{}
foreach ($rawLine in Get-Content -LiteralPath $EnvFile) {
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
    if ($value.Length -ge 2 -and
        (($value[0] -eq '"' -and $value[$value.Length - 1] -eq '"') -or
         ($value[0] -eq "'" -and $value[$value.Length - 1] -eq "'"))) {
        $value = $value.Substring(1, $value.Length - 2)
    }
    if ($values.ContainsKey($name)) {
        throw "Duplicate environment variable in credential file: $name"
    }
    $values[$name] = $value
}

foreach ($name in @("DB_HOST", "DB_PORT", "DB_NAME", "DB_URL", "DB_USERNAME", "DB_PASSWORD")) {
    if ([string]::IsNullOrWhiteSpace($values[$name])) {
        throw "Required database variable is missing: $name"
    }
}
if ($values["DB_HOST"] -notin @("localhost", "127.0.0.1") -or
    $values["DB_PORT"] -ne "5432" -or $values["DB_NAME"] -ne "baseltrack") {
    throw "Initialization is restricted to localhost:5432/baseltrack"
}
$urlMatch = [regex]::Match(
    $values["DB_URL"],
    '^jdbc:postgresql://([^:/]+):([0-9]+)/([^?]+)(?:\?.*)?$')
if (-not $urlMatch.Success -or
    $urlMatch.Groups[1].Value -ne $values["DB_HOST"] -or
    $urlMatch.Groups[2].Value -ne $values["DB_PORT"] -or
    $urlMatch.Groups[3].Value -ne $values["DB_NAME"]) {
    throw "DB_URL must match DB_HOST, DB_PORT, and DB_NAME"
}

if ([string]::IsNullOrWhiteSpace($PsqlPath)) {
    $PsqlPath = $values["PSQL_PATH"]
}
$psqlExecutable = $null
if (-not [string]::IsNullOrWhiteSpace($PsqlPath)) {
    if (-not (Test-Path -LiteralPath $PsqlPath -PathType Leaf)) {
        throw "Configured psql executable was not found"
    }
    $psqlExecutable = (Resolve-Path -LiteralPath $PsqlPath).Path
}
else {
    $pathCommand = Get-Command "psql.exe" -CommandType Application -ErrorAction SilentlyContinue
    if (-not $pathCommand) {
        $pathCommand = Get-Command "psql" -CommandType Application -ErrorAction SilentlyContinue
    }
    if ($pathCommand) {
        $psqlExecutable = $pathCommand.Source
    }
    elseif (Test-Path -LiteralPath "C:\Program Files\PostgreSQL\18\bin\psql.exe" -PathType Leaf) {
        $psqlExecutable = "C:\Program Files\PostgreSQL\18\bin\psql.exe"
    }
}
if (-not $psqlExecutable) {
    throw "psql was not found; set PSQL_PATH in .env or pass -PsqlPath"
}

$sqlFile = Join-Path $root "database\initialize-baseltrack.sql"
if (-not (Test-Path -LiteralPath $sqlFile -PathType Leaf)) {
    throw "Database initialization SQL file was not found"
}

Write-Host "Approved initialization target: localhost:5432/baseltrack"
Write-Host "This one-time operation applies schemas, tables, indexes, migrations, and reference data."
Write-Host "No database roles or grants are created by this command."

$previousPassword = [Environment]::GetEnvironmentVariable("PGPASSWORD", "Process")
$env:PGPASSWORD = $values["DB_PASSWORD"]
try {
    $existingSchemaCount = & $psqlExecutable -X --no-psqlrc -w `
        --host $values["DB_HOST"] --port $values["DB_PORT"] `
        --username $values["DB_USERNAME"] --dbname $values["DB_NAME"] `
        -v ON_ERROR_STOP=1 -tA `
        -c "SELECT count(*) FROM pg_namespace WHERE nspname IN ('identity_schema','configuration_schema','ingestion_schema','calculation_schema','reconciliation_schema','reporting_schema','notification_schema');"
    if ($LASTEXITCODE -ne 0) {
        throw "Could not safely check for an existing BaselTrack schema; initialization was not run"
    }
    $existingSchemaCountText = ($existingSchemaCount -join "").Trim()
    $existingSchemaCountValue = 0
    if (-not [int]::TryParse($existingSchemaCountText, [ref]$existingSchemaCountValue)) {
        throw "Could not interpret the existing-schema check; initialization was not run"
    }
    if ($existingSchemaCountValue -gt 0) {
        throw "BaselTrack schemas already exist. This initializer is one-time only; use reviewed additive migrations instead."
    }

    & $psqlExecutable -X --no-psqlrc -w `
        --host $values["DB_HOST"] --port $values["DB_PORT"] `
        --username $values["DB_USERNAME"] --dbname $values["DB_NAME"] `
        -v ON_ERROR_STOP=1 -P pager=off -f $sqlFile
    if ($LASTEXITCODE -ne 0) {
        throw "BaselTrack database initialization failed; psql exited with code $LASTEXITCODE"
    }
}
finally {
    [Environment]::SetEnvironmentVariable("PGPASSWORD", $previousPassword, "Process")
}
