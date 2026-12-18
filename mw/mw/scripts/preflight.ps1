$ErrorActionPreference = 'Stop'
. "$PSScriptRoot/common.ps1"
foreach ($tool in @('git','java','mvn','powershell')) {
    if (!(Get-Command $tool -ErrorAction SilentlyContinue)) { throw "Missing tool: $tool" }
    Write-Host "[OK] $tool"
}
# java -version writes to stderr; do not merge stderr into PowerShell error pipeline.
& java -version
CheckExit 'Java unavailable'
& mvn -version
CheckExit 'Maven unavailable'
& git --version
CheckExit 'Git unavailable'
foreach ($file in @('pom.xml','docker-compose.yaml')) { if (!(Test-Path $file)) { throw "Missing $file" } }
foreach ($service in $Services) {
    if (!(Test-Path "$service/pom.xml")) { throw "Missing module POM for $service" }
    if (!(Test-Path "$service/Dockerfile")) { throw "Missing Dockerfile for $service" }
}
RequireEnv 'IMAGE_TAG'
Write-Host '[OK] CI preflight completed. Podman checks run only in deployment mode.'
