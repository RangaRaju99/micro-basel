<#
.SYNOPSIS
    Verifies executable Maven JAR artifacts.
.DESCRIPTION
    Checks that each application produced the expected Spring Boot JAR before
    image construction or registry publication.
.MODULE
    Application Infrastructure
#>
$ErrorActionPreference = "Stop"
$expected = @(
 "eureka-server/target/eureka-server-1.0.0.jar",
 "api-gateway/target/api-gateway-1.0.0.jar",
 "identity-service/target/identity-service-1.0.0.jar",
 "configuration-service/target/configuration-service-1.0.0.jar",
 "ingestion-service/target/ingestion-service-1.0.0.jar",
 "calculation-service/target/calculation-service-1.0.0.jar",
 "reconciliation-service/target/reconciliation-service-1.0.0.jar",
 "reporting-service/target/reporting-service-1.0.0.jar",
 "notification-service/target/notification-service-1.0.0.jar"
)
foreach ($path in $expected) {
    if (!(Test-Path $path)) { throw "Expected JAR missing: $path. Check each module's artifactId/version/finalName." }
    $file = Get-Item $path
    if ($file.Length -le 0) { throw "JAR is empty: $path" }
    Write-Host "[JAR OK] $path ($($file.Length) bytes)"
}
