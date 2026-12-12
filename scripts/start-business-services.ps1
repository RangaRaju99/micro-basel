param([string]$EnvFile = ".env")
$root = Resolve-Path (Join-Path $PSScriptRoot "..")
$loader = Join-Path $PSScriptRoot "load-env.ps1"
& $loader -EnvFile $EnvFile
$required = @("DB_URL","IDENTITY_DB_USERNAME","IDENTITY_DB_PASSWORD","JWT_SECRET","EUREKA_URL")
foreach ($name in $required) {
    if ([string]::IsNullOrWhiteSpace([Environment]::GetEnvironmentVariable($name, "Process"))) {
        throw "Required runtime variable is missing: $name"
    }
}
$modules = @("api-gateway","identity-service","configuration-service","ingestion-service","reconciliation-service","calculation-service","reporting-service","notification-service")
foreach ($module in $modules) {
    Write-Host "Prepared start command: mvn -f $root\$module\pom.xml spring-boot:run"
}
