# BASELTRACK — URLs, Health Checks, Test Results & JaCoCo Coverage

**Coverage snapshot:** 13 December 2026  
**Scope:** All nine Maven applications; latest full-suite report supplied by the project owner.  
**Status:** Historical local verification, not a new test run. Subsequent remote-bootstrap work passed compilation and static checks only; its new coverage has not been measured.

This is the third companion guide, after `BASELTRACK_COMMANDS_CHEATSHEET.md` (startup and rebuilds) and `BASELTRACK_SWAGGER_API_EXECUTION_GUIDE.md` (API execution order and inputs).

## 1. Most important links

Open these in a browser on the machine running the applications.

| Purpose | URL |
|---|---|
| Centralized Swagger UI | http://localhost:8080/swagger-ui/index.html |
| Eureka dashboard | http://localhost:8761/ |
| Eureka application registry | http://localhost:8761/eureka/apps |
| Gateway OpenAPI JSON | http://localhost:8080/v3/api-docs |
| Swagger configuration / service definitions | http://localhost:8080/v3/api-docs/swagger-config |
| Gateway health | http://localhost:8080/actuator/health |
| Gateway readiness | http://localhost:8080/actuator/health/readiness |
| Eureka health | http://localhost:8761/actuator/health |
| Eureka readiness | http://localhost:8761/actuator/health/readiness |

Use the Gateway Swagger UI for business API calls. Direct service ports below are for operational health checks, not bypassing Gateway security. If the registry or Actuator endpoint requires authentication, use approved access. If applications run on DEV/STAGE servers, use their approved hostnames and published ports instead of localhost; those deployment URLs have not been supplied.

## 2. Application ports and health URLs

| Application / Maven module | Port | Health | Readiness |
|---|---:|---|---|
| `eureka-server` | 8761 | http://localhost:8761/actuator/health | http://localhost:8761/actuator/health/readiness |
| `api-gateway` | 8080 | http://localhost:8080/actuator/health | http://localhost:8080/actuator/health/readiness |
| `identity-service` | 8081 | http://localhost:8081/actuator/health | http://localhost:8081/actuator/health/readiness |
| `configuration-service` | 8082 | http://localhost:8082/actuator/health | http://localhost:8082/actuator/health/readiness |
| `ingestion-service` | 8083 | http://localhost:8083/actuator/health | http://localhost:8083/actuator/health/readiness |
| `calculation-service` | 8084 | http://localhost:8084/actuator/health | http://localhost:8084/actuator/health/readiness |
| `reconciliation-service` | 8085 | http://localhost:8085/actuator/health | http://localhost:8085/actuator/health/readiness |
| `reporting-service` | 8086 | http://localhost:8086/actuator/health | http://localhost:8086/actuator/health/readiness |
| `notification-service` | 8087 | http://localhost:8087/actuator/health | http://localhost:8087/actuator/health/readiness |

PostgreSQL uses the company-provided host and port (often 5432). It is a JDBC database connection, not a browser URL:

```text
jdbc:postgresql://COMPANY_HOST:COMPANY_PORT/COMPANY_DATABASE
```

No local PostgreSQL server or psql is required for the prepared Eclipse/JDBC remote setup. Preserve the approved TLS options. Never include credentials in URLs or this guide.

## 3. All seven business-service OpenAPI URLs

These are JSON API definitions proxied through the Gateway. To call an API, select the appropriate definition in the centralized Swagger UI.

| Service | Operations in documented snapshot | OpenAPI URL |
|---|---:|---|
| `identity-service` | 35 | http://localhost:8080/identity-service/v3/api-docs |
| `configuration-service` | 30 | http://localhost:8080/configuration-service/v3/api-docs |
| `ingestion-service` | 35 | http://localhost:8080/ingestion-service/v3/api-docs |
| `calculation-service` | 31 | http://localhost:8080/calculation-service/v3/api-docs |
| `reconciliation-service` | 38 | http://localhost:8080/reconciliation-service/v3/api-docs |
| `reporting-service` | 49 | http://localhost:8080/reporting-service/v3/api-docs |
| `notification-service` | 32 | http://localhost:8080/notification-service/v3/api-docs |
| **Total** | **250** | 245 protected; 5 public |

The public authentication operations are `POST /api/auth/login`, `/api/auth/refresh-token`, `/api/auth/forgot-password`, `/api/auth/reset-password/validate`, and `/api/auth/reset-password`. Do not send real passwords or tokens in browser address-bar URLs. Use Swagger request bodies and its Authorize control. The login endpoint is public, but requires valid application credentials.

## 4. Other useful Actuator endpoints

The project documentation describes health, info, metrics and health probes. The following are standard paths to try **only if exposed and authorized** by the running service. Exposure and authorization may vary by application; these are not individually live-verified.

| Endpoint example (Identity port 8081) | Purpose |
|---|---|
| http://localhost:8081/actuator | Discovery of exposed management endpoints |
| http://localhost:8081/actuator/health | Overall health |
| http://localhost:8081/actuator/health/readiness | Ready to serve requests |
| http://localhost:8081/actuator/health/liveness | Liveness probe |
| http://localhost:8081/actuator/info | Published application information |
| http://localhost:8081/actuator/metrics | Available metric names |
| http://localhost:8081/actuator/metrics/jvm.memory.used | Example JVM memory metric |
| http://localhost:8081/actuator/metrics/process.uptime | Example process uptime metric |
| http://localhost:8081/actuator/metrics/http.server.requests | Example HTTP request metric, if registered |

Replace 8081 with the relevant service port. A 401/403 can be an intentional security restriction; 404 can mean an endpoint is not exposed. Do not enable sensitive Actuator endpoints or disable security just to access them. No additional Grafana, Prometheus or Zipkin dashboard is assumed.

## 5. Open URLs and check health using PowerShell

Run from the project root in Windows PowerShell or the VS Code PowerShell terminal.

```powershell
Start-Process "http://localhost:8761/"
Start-Process "http://localhost:8080/swagger-ui/index.html"
Invoke-RestMethod "http://localhost:8081/actuator/health/readiness"
```

Check all nine services:

```powershell
$ports = @(8761,8080,8081,8082,8083,8084,8085,8086,8087)
foreach ($port in $ports) {
    try {
        $health = Invoke-RestMethod -Uri "http://localhost:$port/actuator/health" -TimeoutSec 5
        Write-Host "${port}: $($health.status)"
    } catch {
        Write-Host "${port}: CHECK FAILED OR ACCESS RESTRICTED"
    }
}
```

Expected for healthy applications: `UP`. Check readiness separately, and confirm eight Eureka clients are registered. Health alone does not establish business workflow success.

## 6. Latest reported Java test results

| Metric | Result |
|---|---:|
| Modules | 9 |
| Tests executed | 2,566 |
| Passed | 2,566 |
| Failed | 0 |
| Errors | 0 |
| Skipped | 0 |
| Test pass rate | 100.00% |

These are the latest **supplied full-suite results**, dated 2026-12-13. The latest remote-bootstrap changes were compiled, but tests were deliberately not run. Therefore the table is not a fresh measurement of the modified repository.

## 7. Latest reported aggregate JaCoCo coverage

| Java source set | Line | Branch | Instruction |
|---|---:|---:|---:|
| `src/main/java` (production code) | **58.78%** | 40.61% | 48.84% |
| `src/test/java` (test code) | **98.79%** | 78.26% | 96.19% |
| Combined Java source sets | **73.70%** | 42.11% | 65.32% |

**The actual production-source line coverage is 58.78%, not 98.79% or 73.70%.** Test-source coverage measures how much of the test code was executed. Combined coverage mixes main and test source counters. Aggregates are weighted by covered and total counters, not a simple average of module percentages.

## 8. Coverage by microservice (main vs test Java)

| Module | `src/main/java` line | `src/test/java` line | Main line gap to 95% |
|---|---:|---:|---:|
| `eureka-server` | 91.30% | 100.00% | 3.70 pp |
| `api-gateway` | 83.28% | 100.00% | 11.72 pp |
| `identity-service` | 60.41% | 98.15% | 34.59 pp |
| `configuration-service` | 50.52% | 98.35% | 44.48 pp |
| `ingestion-service` | 62.50% | 96.52% | 32.50 pp |
| `calculation-service` | 54.13% | 98.45% | 40.87 pp |
| `reconciliation-service` | 58.13% | 99.35% | 36.87 pp |
| `reporting-service` | 60.00% | 99.63% | 35.00 pp |
| `notification-service` | 43.73% | 99.52% | 51.27 pp |

The source report provides module-level line coverage only. Module-level branch/instruction coverage, latest per-module test counts, class/method coverage and raw counters are not available in this snapshot; read the generated JaCoCo and Surefire reports for those. Do not substitute older module test counts.

## 9. Coverage targets and gaps

| Production metric | Configured target | Latest reported | Remaining gap |
|---|---:|---:|---:|
| Line | 95.00% | 58.78% | 36.22 percentage points |
| Branch | 90.00% | 40.61% | 49.39 percentage points |

Both targets remain unmet. All tests passing is not the same as achieving the coverage gate. The largest main-source line gaps are Notification, Configuration and Calculation. The percentages alone do not reveal which module has the most uncovered lines; use raw class-level counters when prioritizing new tests.

## 10. Java source and generated report paths

Relative to the repository root, each Maven module contains:

```text
<service>/src/main/java/                 Production Java source
<service>/src/test/java/                 Test Java source
<service>/target/surefire-reports/       Surefire unit test results
<service>/target/failsafe-reports/       Integration test reports, if generated
<service>/target/site/jacoco/index.html  Standard JaCoCo HTML report location
<service>/target/site/jacoco/jacoco.xml  Standard JaCoCo XML counters
```

JaCoCo HTML reports are local files, not HTTP endpoints served by Spring Boot. The default JaCoCo paths above may be overridden by the POM. The exact custom test-source and aggregate report output filenames were not provided in the latest report; discover them with the following commands instead of assuming a path.

### Open a standard production report

PowerShell, project root (example for Identity):

```powershell
$report = ".\identity-service\target\site\jacoco\index.html"
if (Test-Path -LiteralPath $report) {
    Start-Process (Resolve-Path -LiteralPath $report).Path
} else {
    Write-Host "Report not found; locate generated reports first."
}
```

### Discover and open all generated JaCoCo HTML reports

```powershell
Get-ChildItem -Path . -Recurse -File -Filter index.html |
    Where-Object { $_.FullName -match 'jacoco|coverage' } |
    Select-Object FullName
```

Open the desired actual path with `Start-Process "FULL_PATH_FROM_OUTPUT"`. Check the report title and source-set configuration to distinguish main Java from test Java.

### Locate aggregated reports and coverage counters

```powershell
Get-ChildItem -Path . -Recurse -File |
    Where-Object { $_.Name -eq 'jacoco.xml' -or $_.Name -match 'jacoco.*(report|coverage)|coverage.*(report|summary)' } |
    Select-Object FullName, LastWriteTime
```

An earlier guide referenced `docs/JACOCO_AGGREGATE_COVERAGE_REPORT.md`. Check its timestamp and contents before treating it as current. The custom generator's actual output should take precedence over any older file.

## 11. Generate fresh test and coverage reports

**Location:** PowerShell, project root, in a separate build workspace or after stopping applications using the affected target artifacts.

Only run tests with mocks or an approved isolated test database. Do not run database-mutating tests against the shared company database. `mvn clean` removes target files and runnable JARs.

The documented report-generation sequence is:

```powershell
mvn clean test
mvn jacoco:report
.\scripts\generate-jacoco-test-source-reports.ps1
node .\scripts\aggregate-jacoco-local.cjs
```

Run each command only after the previous one succeeds. The last command requires Node.js. Confirm scripts are present and review their configured output paths. Preserve production/test source-set separation. Record the date, commit, tests and line/branch/instruction counters.

After cleaning and testing, package the applications again if needed:

```powershell
mvn package -DskipTests
```

This packages previously tested code without repeating test execution; the skipped-test build itself is not a new passing test result.

## 12. Run selected Java tests

PowerShell, project root; confirm the test environment before executing.

```powershell
# All modules
mvn test

# Only Identity
mvn -pl identity-service test

# Only selected modules
mvn -pl identity-service,notification-service test

# Specific test class (replace with a real class name)
mvn -pl identity-service "-Dtest=YourTestClass" test

# Specific test method (replace placeholders)
mvn -pl identity-service "-Dtest=YourTestClass#yourTestMethod" test

# Generate a production coverage report for Identity
mvn -pl identity-service jacoco:report
```

A partial test run does not establish a new whole-project coverage result. Do not combine stale execution data with a fresh run and present it as a clean aggregate.

## 13. Summarize latest generated Surefire XML reports

This reads existing reports without running tests. Use immediately after a fresh full-suite run. Old or duplicate reports can distort the totals, so inspect timestamps first.

```powershell
$reports = Get-ChildItem -Path . -Recurse -File -Filter 'TEST-*.xml' |
    Where-Object { $_.DirectoryName -match 'surefire-reports$' }
$rows = foreach ($file in $reports) {
    [xml]$xml = Get-Content -LiteralPath $file.FullName -Raw
    $suite = $xml.testsuite
    if ($suite) {
        [PSCustomObject]@{
            Tests    = [int]$suite.tests
            Failures = [int]$suite.failures
            Errors   = [int]$suite.errors
            Skipped  = [int]$suite.skipped
        }
    }
}
$tests = ($rows | Measure-Object Tests -Sum).Sum
$failures = ($rows | Measure-Object Failures -Sum).Sum
$errors = ($rows | Measure-Object Errors -Sum).Sum
$skipped = ($rows | Measure-Object Skipped -Sum).Sum
[PSCustomObject]@{
    Tests = $tests
    Passed = $tests - $failures - $errors - $skipped
    Failures = $failures
    Errors = $errors
    Skipped = $skipped
}
```

Surefire counts are separate from Failsafe integration test results, if Failsafe is used. The supplied 2,566-test figure comes from the documented full-suite report, not execution of this snippet.

## 14. API verification snapshot (separate from Java test coverage)

| Verification | Latest supplied local result |
|---|---|
| Published business operations | 250 |
| Protected / public | 245 / 5 |
| Missing-JWT protected checks | 245/245 passed |
| Read-only API smoke checks | 95 passed, 25 fixture/provider-dependent, 0 failed |
| Identity/RBAC checks | 79/79 passed |
| Runtime availability in documented campaign | 9 applications healthy; 8 Eureka clients registered |

These results describe the earlier documented API campaign, not a new check. They do not establish that all 250 operations have successful business outcomes. Approved datasets, scanning, calculation eligibility, report rendering and external delivery remain prerequisites for dependent flows. Browser authorization was not independently observed in that final automated campaign. Remote database execution has not been verified.

## 15. Quick troubleshooting

| Problem | Check |
|---|---|
| Swagger not opening | Gateway 8080 health; correct `/swagger-ui/index.html` path |
| Missing Swagger service definition | Gateway Swagger config and corresponding proxied `/v3/api-docs` |
| Eureka empty | Registry health and client registration; verify all eight clients |
| Readiness DOWN | Service logs, database connectivity and required dependencies |
| JaCoCo report missing | Confirm tests ran with JaCoCo instrumentation and report generation succeeded |
| Old coverage values | Compare report timestamps/commit; regenerate in clean isolated workspace |
| Tests pass but coverage gate fails | Add meaningful tests for untested production paths and branches |
| Test-source percentage near 100% | Not proof of high production coverage; inspect main-source report |

## 16. Source and verification notes

- Latest numerical evidence: **BaselTrack Database, Startup, Swagger, and Coverage Guide**, status date 2026-12-13, section 7 (test and coverage results); sections 3 and 6 (startup/health and API contract checks).
- API campaign: **BaselTrack Manual Browser Swagger Execution Guide**, supplied 2026-12-13.
- Latest remote-bootstrap report supplied after the coverage run: compilation and static checks passed; tests and runtime were not executed.
- Default local file paths and conditional Actuator examples are practical conventions, not assertions that every file or endpoint currently exists.
- No tests, application startup, database operations or live endpoint checks were performed while creating this cheat sheet. Obtain a new full-suite report after the latest code changes before presenting coverage as current.
