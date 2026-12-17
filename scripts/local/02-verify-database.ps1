param(
    [string]$EnvFile = ".env",
    [string]$PsqlPath
)

$ErrorActionPreference = "Stop"
$rootScript = Join-Path $PSScriptRoot "..\check-db-readiness.ps1"
$arguments = @{
    EnvFile = $EnvFile
    ReadOnly = $true
}
if (-not [string]::IsNullOrWhiteSpace($PsqlPath)) {
    $arguments.PsqlPath = $PsqlPath
}
& $rootScript @arguments
