param([string]$EnvFile = ".env")
$loader = Join-Path $PSScriptRoot "load-env.ps1"
& $loader -EnvFile $EnvFile
Set-Location (Join-Path $PSScriptRoot "..\eureka-server")
mvn spring-boot:run
