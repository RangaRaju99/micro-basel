<#
.SYNOPSIS
    Checks PostgreSQL connectivity and baseline readiness.
.DESCRIPTION
    Loads environment settings and runs read-only or availability checks without
    modifying database schema or application data.
.MODULE
    Application Infrastructure
#>
param(
    [string]$EnvFile = ".env",
    [switch]$ReadOnly,
    [string]$PsqlPath
)

if (-not $ReadOnly) {
    throw "Pass -ReadOnly to approve the non-mutating connection and catalog checks"
}

$root = Resolve-Path (Join-Path $PSScriptRoot "..\..")
if (-not [System.IO.Path]::IsPathRooted($EnvFile)) {
    $EnvFile = Join-Path $root $EnvFile
}
if (-not (Test-Path -LiteralPath $EnvFile -PathType Leaf)) {
    throw "Environment credential file was not found"
}

$requiredNames = @("DB_HOST", "DB_PORT", "DB_NAME", "DB_USERNAME", "DB_PASSWORD")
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

foreach ($name in $requiredNames) {
    if ([string]::IsNullOrWhiteSpace($values[$name])) {
        throw "Required database variable is missing: $name"
    }
}
if ($values["DB_PORT"] -notmatch '^\d{1,5}$' -or
    [int]$values["DB_PORT"] -lt 1 -or [int]$values["DB_PORT"] -gt 65535) {
    throw "DB_PORT must be a valid TCP port"
}
if ($values["DB_HOST"] -match '[:/\\?#\s]' -or
    $values["DB_NAME"] -notmatch '^[A-Za-z0-9_]+$') {
    throw "DB_HOST or DB_NAME is invalid"
}

$psqlExecutable = $null
$pathCommand = Get-Command "psql.exe" -CommandType Application -ErrorAction SilentlyContinue
if (-not $pathCommand) {
    $pathCommand = Get-Command "psql" -CommandType Application -ErrorAction SilentlyContinue
}
if ($pathCommand) {
    $psqlExecutable = $pathCommand.Source
}

$verifiedPath = "C:\Program Files\PostgreSQL\18\bin\psql.exe"
if (-not $psqlExecutable -and (Test-Path -LiteralPath $verifiedPath -PathType Leaf)) {
    $psqlExecutable = $verifiedPath
}

$configuredPath = $PsqlPath
if ([string]::IsNullOrWhiteSpace($configuredPath)) {
    $configuredPath = $values["PSQL_PATH"]
}
if (-not $psqlExecutable -and -not [string]::IsNullOrWhiteSpace($configuredPath)) {
    if (-not (Test-Path -LiteralPath $configuredPath -PathType Leaf)) {
        throw "Configured psql executable was not found"
    }
    $psqlExecutable = (Resolve-Path -LiteralPath $configuredPath).Path
}
if (-not $psqlExecutable) {
    throw "psql was not found in PATH, the verified PostgreSQL 18 location, or PsqlPath/PSQL_PATH"
}

$previousPassword = [Environment]::GetEnvironmentVariable("PGPASSWORD", "Process")
$env:PGPASSWORD = $values["DB_PASSWORD"]
try {
    $catalogQueries = @'
BEGIN TRANSACTION READ ONLY;
SELECT 'connection' AS section, current_database() AS database_name,
       current_user AS client_user, version() AS server_version;
SELECT 'current_role_capabilities' AS section, rolname, rolsuper, rolcreatedb,
       rolcreaterole, rolreplication
FROM pg_roles
WHERE rolname = current_user;
SELECT 'schemas' AS section, schema_name, schema_owner
FROM information_schema.schemata
WHERE schema_name NOT IN ('pg_catalog', 'information_schema', 'pg_toast')
ORDER BY schema_name;
SELECT 'tables_and_views' AS section, table_schema, table_name, table_type
FROM information_schema.tables
WHERE table_schema NOT IN ('pg_catalog', 'information_schema', 'pg_toast')
ORDER BY table_schema, table_name;
SELECT 'constraints' AS section, n.nspname AS schema_name, t.relname AS table_name,
       c.conname, c.contype, pg_get_constraintdef(c.oid) AS definition
FROM pg_constraint c
JOIN pg_class t ON t.oid = c.conrelid
JOIN pg_namespace n ON n.oid = t.relnamespace
WHERE n.nspname NOT IN ('pg_catalog', 'information_schema', 'pg_toast')
ORDER BY n.nspname, t.relname, c.conname;
SELECT 'indexes' AS section, schemaname, tablename, indexname, indexdef
FROM pg_indexes
WHERE schemaname NOT IN ('pg_catalog', 'information_schema', 'pg_toast')
ORDER BY schemaname, tablename, indexname;
SELECT 'sequences' AS section, sequence_schema, sequence_name, data_type
FROM information_schema.sequences
WHERE sequence_schema NOT IN ('pg_catalog', 'information_schema', 'pg_toast')
ORDER BY sequence_schema, sequence_name;
SELECT 'database_privileges' AS section, rolname,
       has_database_privilege(rolname, current_database(), 'CONNECT') AS can_connect,
       has_database_privilege(rolname, current_database(), 'CREATE') AS can_create,
       has_database_privilege(rolname, current_database(), 'TEMP') AS can_temp
FROM pg_roles
WHERE rolcanlogin
ORDER BY rolname;
SELECT 'schema_privileges' AS section, r.rolname, n.nspname AS schema_name,
       has_schema_privilege(r.rolname, n.oid, 'USAGE') AS can_use,
       has_schema_privilege(r.rolname, n.oid, 'CREATE') AS can_create
FROM pg_roles r
CROSS JOIN pg_namespace n
WHERE r.rolcanlogin
  AND n.nspname NOT IN ('pg_catalog', 'information_schema', 'pg_toast')
ORDER BY r.rolname, n.nspname;
SELECT 'table_privileges' AS section, grantee, table_schema, table_name, privilege_type
FROM information_schema.table_privileges
WHERE table_schema NOT IN ('pg_catalog', 'information_schema', 'pg_toast')
ORDER BY table_schema, table_name, grantee, privilege_type;
SELECT 'sequence_privileges' AS section, grantee, object_schema, object_name, privilege_type
FROM information_schema.usage_privileges
WHERE object_type = 'SEQUENCE'
  AND object_schema NOT IN ('pg_catalog', 'information_schema', 'pg_toast')
ORDER BY object_schema, object_name, grantee, privilege_type;
SELECT 'migration_tables' AS section, table_schema, table_name
FROM information_schema.tables
WHERE lower(table_name) LIKE '%flyway%'
   OR lower(table_name) LIKE '%liquibase%'
   OR lower(table_name) LIKE '%migration%'
ORDER BY table_schema, table_name;
SELECT format(
    'SELECT %L AS section, %L AS table_name, count(*)::bigint AS row_count FROM %I.%I;',
    'public_row_count', tablename, schemaname, tablename)
FROM pg_tables
WHERE schemaname = 'public'
ORDER BY tablename;
\gexec
ROLLBACK;
'@

    Write-Host "Using psql client: $psqlExecutable"
    $catalogQueries | & $psqlExecutable -X --no-psqlrc -w `
        --host $values["DB_HOST"] --port $values["DB_PORT"] `
        --username $values["DB_USERNAME"] --dbname $values["DB_NAME"] `
        -v ON_ERROR_STOP=1 -P pager=off
    if ($LASTEXITCODE -ne 0) {
        throw "Read-only PostgreSQL catalog verification failed"
    }
    Write-Host "Read-only PostgreSQL catalog verification completed; no database changes were made."
}
finally {
    [Environment]::SetEnvironmentVariable("PGPASSWORD", $previousPassword, "Process")
}
