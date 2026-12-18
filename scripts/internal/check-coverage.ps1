<#
.SYNOPSIS
    Enforces BaselTrack JaCoCo coverage thresholds.
.DESCRIPTION
    Parses generated coverage reports and fails when configured line or branch
    thresholds are not met.
.MODULE
    Application Infrastructure
#>
param(
  [double]$MinimumLine = 95,
  [double]$MinimumBranch = 90
)
$ErrorActionPreference = "Stop"
$files = Get-ChildItem -Path . -Filter "jacoco.xml" -Recurse |
         Where-Object { $_.FullName -match "[\\/]target[\\/]site[\\/]jacoco[\\/]jacoco\.xml$" }
if (!$files) { throw "No JaCoCo XML reports found. Ensure JaCoCo is configured in the parent/module POMs." }

$totalLineCovered = 0; $totalLineMissed = 0
$totalBranchCovered = 0; $totalBranchMissed = 0
foreach ($file in $files) {
    [xml]$xml = Get-Content -LiteralPath $file.FullName
    $line = $xml.report.counter | Where-Object { $_.type -eq "LINE" } | Select-Object -Last 1
    $branch = $xml.report.counter | Where-Object { $_.type -eq "BRANCH" } | Select-Object -Last 1
    if ($line) {
        $totalLineCovered += [int]$line.covered
        $totalLineMissed += [int]$line.missed
    }
    if ($branch) {
        $totalBranchCovered += [int]$branch.covered
        $totalBranchMissed += [int]$branch.missed
    }
    Write-Host "Report: $($file.FullName)"
}
$lineTotal = $totalLineCovered + $totalLineMissed
$branchTotal = $totalBranchCovered + $totalBranchMissed
$linePct = if ($lineTotal -gt 0) { 100 * $totalLineCovered / $lineTotal } else { 0 }
$branchPct = if ($branchTotal -gt 0) { 100 * $totalBranchCovered / $branchTotal } else { 0 }
Write-Host ("AGGREGATE LINE COVERAGE: {0:N2}% (minimum {1:N2}%)" -f $linePct, $MinimumLine)
Write-Host ("AGGREGATE BRANCH COVERAGE: {0:N2}% (minimum {1:N2}%)" -f $branchPct, $MinimumBranch)
if ($linePct -lt $MinimumLine -or $branchPct -lt $MinimumBranch) {
    throw "JaCoCo coverage gate failed."
}
Write-Host "JaCoCo coverage gate PASSED."
