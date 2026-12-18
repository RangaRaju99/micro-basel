$ErrorActionPreference = 'Stop'
. "$PSScriptRoot/common.ps1"
foreach ($service in $Services) {
    $jar="$service/target/$service-1.0.0.jar"
    if (!(Test-Path $jar)) { throw "Missing JAR: $jar" }
    if ((Get-Item $jar).Length -eq 0) { throw "Empty JAR: $jar" }
    Write-Host "[OK] $jar"
}
