param(
    [string]$EnvFile = ".env",
    [string]$PsqlPath,
    [switch]$Approved
)

$ErrorActionPreference = "Stop"
$rootScript = Join-Path $PSScriptRoot "..\initialize-baseltrack.ps1"
$arguments = @{
    EnvFile = $EnvFile
    Approved = $Approved
}
if (-not [string]::IsNullOrWhiteSpace($PsqlPath)) {
    $arguments.PsqlPath = $PsqlPath
}
& $rootScript @arguments
