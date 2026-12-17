param(
    [string]$EnvFile = ".env",
    [string]$ProposalFile = "docs/proposals/development-access-proposal.json",
    [switch]$Apply
)

$ErrorActionPreference = "Stop"
$rootScript = Join-Path $PSScriptRoot "..\initialize-development-access-remote.ps1"
& $rootScript -EnvFile $EnvFile -ProposalFile $ProposalFile `
    -AllowLocalTarget -Apply:$Apply
