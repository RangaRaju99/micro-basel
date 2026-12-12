param(
    [string]$Root = ".",
    [double]$MinimumLine = 95,
    [double]$MinimumBranch = 90
)

$lineCovered = 0
$lineMissed = 0
$branchCovered = 0
$branchMissed = 0

Get-ChildItem -Path $Root -Recurse -Filter jacoco.xml |
    Where-Object { $_.FullName -match '\\target\\site\\jacoco\\jacoco.xml$' } |
    ForEach-Object {
        [xml]$report = Get-Content $_.FullName
        foreach ($counter in $report.report.counter) {
            if ($counter.type -eq "LINE") {
                $lineCovered += [int]$counter.covered
                $lineMissed += [int]$counter.missed
            } elseif ($counter.type -eq "BRANCH") {
                $branchCovered += [int]$counter.covered
                $branchMissed += [int]$counter.missed
            }
        }
    }

$lineTotal = $lineCovered + $lineMissed
$branchTotal = $branchCovered + $branchMissed
$linePercent = if ($lineTotal -eq 0) { 0 } else { 100.0 * $lineCovered / $lineTotal }
$branchPercent = if ($branchTotal -eq 0) { 0 } else { 100.0 * $branchCovered / $branchTotal }

Write-Host "Aggregate line coverage: $([math]::Round($linePercent,2))% ($lineCovered/$lineTotal)"
Write-Host "Aggregate branch coverage: $([math]::Round($branchPercent,2))% ($branchCovered/$branchTotal)"

if ($linePercent -lt $MinimumLine -or $branchPercent -lt $MinimumBranch) {
    throw "Coverage gate failed: line >= $MinimumLine and branch >= $MinimumBranch"
}
