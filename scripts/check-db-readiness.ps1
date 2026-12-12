param(
    [Parameter(Mandatory=$true)]
    [string]$EnvFile,
    [switch]$ReadOnly
)

if (-not (Test-Path -LiteralPath $EnvFile)) {
    throw "Environment file was not found"
}
Get-Content -LiteralPath $EnvFile | ForEach-Object {
    $line = $_.Trim()
    if ($line -ne "" -and -not $line.StartsWith("#")) {
        $parts = $line.Split("=", 2)
        if ($parts.Count -eq 2) {
            [Environment]::SetEnvironmentVariable($parts[0].Trim(), $parts[1].Trim(), "Process")
        }
    }
}
$dbUrl = [Environment]::GetEnvironmentVariable("DB_URL", "Process")
$dbUser = [Environment]::GetEnvironmentVariable("DB_USERNAME", "Process")
$dbPassword = [Environment]::GetEnvironmentVariable("DB_PASSWORD", "Process")
if ([string]::IsNullOrWhiteSpace($dbUrl) -or [string]::IsNullOrWhiteSpace($dbUser) -or [string]::IsNullOrWhiteSpace($dbPassword)) {
    throw "DB_URL, DB_USERNAME and DB_PASSWORD are required"
}
if (-not $ReadOnly) {
    throw "Read-only database verification is required for this script"
}
$psql = Get-Command psql -ErrorAction SilentlyContinue
if (-not $psql) {
    throw "psql is unavailable; no database connection was attempted"
}
Write-Host "The PostgreSQL client is available, but this source-only script performs no mutations."
