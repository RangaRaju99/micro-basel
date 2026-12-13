$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$cli = Join-Path $env:USERPROFILE ".m2\repository\org\jacoco\org.jacoco.cli\0.8.13\org.jacoco.cli-0.8.13-nodeps.jar"
$modules = @(
    "eureka-server",
    "api-gateway",
    "identity-service",
    "configuration-service",
    "ingestion-service",
    "calculation-service",
    "reconciliation-service",
    "reporting-service",
    "notification-service"
)

if (-not (Test-Path $cli)) {
    throw "JaCoCo CLI is missing. Run: mvn dependency:get ""-Dartifact=org.jacoco:org.jacoco.cli:0.8.13:jar:nodeps"""
}

foreach ($module in $modules) {
    $modulePath = Join-Path $root $module
    $target = Join-Path $modulePath "target"
    $executionData = Join-Path $target "jacoco.exec"
    $testClasses = Join-Path $target "maven-build\test-classes"
    $testSources = Join-Path $modulePath "src\test\java"
    $reportDirectory = Join-Path $target "jacoco-test-classes"
    $reportFile = Join-Path $reportDirectory "jacoco.xml"

    foreach ($requiredPath in @($executionData, $testClasses, $testSources)) {
        if (-not (Test-Path $requiredPath)) {
            throw "$module is missing required coverage input: $requiredPath. Run the full Maven test suite first."
        }
    }

    New-Item -ItemType Directory -Force -Path $reportDirectory | Out-Null
    & java -jar $cli report $executionData `
        --classfiles $testClasses `
        --sourcefiles $testSources `
        --xml $reportFile
    if ($LASTEXITCODE -ne 0) {
        throw "JaCoCo test-source report generation failed for $module."
    }
}
