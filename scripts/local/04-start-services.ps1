param(
    [string]$EnvFile = ".env",
    [ValidateRange(30, 600)]
    [int]$HealthTimeoutSeconds = 180,
    [ValidateRange(10, 180)]
    [int]$RegistrationTimeoutSeconds = 60
)

$ErrorActionPreference = "Stop"
$rootScript = Join-Path $PSScriptRoot "..\start-eureka.ps1"
& $rootScript -EnvFile $EnvFile -HealthTimeoutSeconds $HealthTimeoutSeconds

$rootScript = Join-Path $PSScriptRoot "..\start-business-services.ps1"
& $rootScript -EnvFile $EnvFile -HealthTimeoutSeconds $HealthTimeoutSeconds `
    -RegistrationTimeoutSeconds $RegistrationTimeoutSeconds
