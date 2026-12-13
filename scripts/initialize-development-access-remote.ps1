param(
    [string]$EnvFile = ".env",
    [string]$ProposalFile = "docs/proposals/development-access-proposal.json",
    [switch]$ApplyApproved
)

$ErrorActionPreference = "Stop"
$root = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$expectedProposalSha256 = "FE2F7C25FD575983CD8DCC2131A9392BBCF18AF9A2306FCD4C3C3A432247297A"
$originalProcessEnvironment = @{}
foreach ($name in [Environment]::GetEnvironmentVariables("Process").Keys) {
    $originalProcessEnvironment[[string]$name] =
        [Environment]::GetEnvironmentVariable([string]$name, "Process")
}

function Restore-ProcessEnvironment {
    param([hashtable]$Snapshot)

    foreach ($name in [Environment]::GetEnvironmentVariables("Process").Keys) {
        if (-not $Snapshot.ContainsKey([string]$name)) {
            [Environment]::SetEnvironmentVariable([string]$name, $null, "Process")
        }
    }
    foreach ($name in $Snapshot.Keys) {
        [Environment]::SetEnvironmentVariable([string]$name, $Snapshot[$name], "Process")
    }
}

function Normalize-Host {
    param([string]$Value)
    return $Value.Trim().TrimEnd(".").ToLowerInvariant()
}

try {
    if (-not [System.IO.Path]::IsPathRooted($EnvFile)) {
        $EnvFile = Join-Path $root $EnvFile
    }
    if (-not [System.IO.Path]::IsPathRooted($ProposalFile)) {
        $ProposalFile = Join-Path $root $ProposalFile
    }
    if (-not (Test-Path -LiteralPath $EnvFile -PathType Leaf)) {
        throw "Private environment file was not found"
    }
    if (-not (Test-Path -LiteralPath $ProposalFile -PathType Leaf)) {
        throw "Development access proposal was not found"
    }
    $proposalText = [System.IO.File]::ReadAllText($ProposalFile)
    $normalizedProposalText = $proposalText -replace "`r`n?", "`n"
    $sha256 = [System.Security.Cryptography.SHA256]::Create()
    try {
        $proposalSha256 = [BitConverter]::ToString(
            $sha256.ComputeHash([Text.Encoding]::UTF8.GetBytes($normalizedProposalText))
        ).Replace("-", "")
    }
    finally {
        $sha256.Dispose()
    }
    if (-not $proposalSha256.Equals($expectedProposalSha256, [StringComparison]::OrdinalIgnoreCase)) {
        throw "The development fixture differs from the reviewed baseline; update requires a reviewed code change"
    }
    $proposal = Get-Content -LiteralPath $ProposalFile -Raw | ConvertFrom-Json
    $expectedEmployeeIds = @(
        "EMP1001", "EMP1002", "EMP1003", "EMP1004", "EMP1005", "EMP1006",
        "EMP1007", "EMP1008", "EMP1009", "EMP1010", "EMP1011"
    )
    $expectedEmployeeRoles = @{
        "EMP1001" = "Super Admin"
        "EMP1002" = "Regulatory Admin"
        "EMP1003" = "Data Operations Analyst"
        "EMP1004" = "Data Quality Analyst"
        "EMP1005" = "Regulatory Reporting Analyst"
        "EMP1006" = "Risk Analyst"
        "EMP1007" = "Finance Approver"
        "EMP1008" = "Compliance Officer"
        "EMP1009" = "Senior Manager"
        "EMP1010" = "Auditor"
        "EMP1011" = "Regulatory Reviewer"
    }
    $actualEmployeeIds = @($proposal.employees | ForEach-Object { [string]$_.employeeId } | Sort-Object -Unique)
    if ($proposal.approvalStatus -ne "APPROVED" -or
        @($proposal.employees).Count -ne 11 -or
        ($actualEmployeeIds -join "|") -ne (@($expectedEmployeeIds | Sort-Object) -join "|") -or
        @($proposal.banks).Count -ne 2) {
        throw "The proposal does not contain the approved eleven-employee, two-bank fixture"
    }
    $actualBankCodes = @($proposal.banks.bankCode | Sort-Object -Unique)
    if (($actualBankCodes -join "|") -ne "DEMO001|DEMO002") {
        throw "The proposal must contain exactly DEMO001 and DEMO002"
    }
    foreach ($employee in $proposal.employees) {
        if ($expectedEmployeeRoles[[string]$employee.employeeId] -ne [string]$employee.role) {
            throw "The proposal role mapping does not match the reviewed development fixture"
        }
    }

    $loader = Join-Path $PSScriptRoot "load-env.ps1"
    [Environment]::SetEnvironmentVariable("REMOTE_BOOTSTRAP_AUTHORIZATION_REFERENCE", $null, "Process")
    & $loader -EnvFile $EnvFile -Service identity-service
    if ([string]::IsNullOrWhiteSpace($env:DB_USERNAME) -or
        [string]::IsNullOrWhiteSpace($env:DB_PASSWORD)) {
        throw "DB_USERNAME and DB_PASSWORD must be configured in the private environment"
    }
    if ([string]::IsNullOrWhiteSpace($env:DEFAULT_EMPLOYEE_PASSWORD)) {
        throw "DEFAULT_EMPLOYEE_PASSWORD must be configured in the private environment"
    }
    if ($env:DEVELOPMENT_USER_SEED_ENABLED -match "^(?i:true|1|yes)$") {
        throw "Keep the existing local seeder disabled in the private environment"
    }

    $databaseHost = ([string]$env:DB_HOST).Trim()
    $databaseName = ([string]$env:DB_NAME).Trim()
    $databasePort = 0
    if ([string]::IsNullOrWhiteSpace($databaseHost) -or
        [string]::IsNullOrWhiteSpace($databaseName) -or
        -not [int]::TryParse([string]$env:DB_PORT, [ref]$databasePort) -or
        $databasePort -lt 1 -or $databasePort -gt 65535) {
        throw "DB_HOST, DB_PORT, and DB_NAME must be valid in the private environment"
    }
    if ($databaseHost -match '[:/,?#\s]' -or $databaseName -match '[/\\?#\s]') {
        throw "DB_HOST and DB_NAME must identify one PostgreSQL host and database"
    }

    $expectedHost = $databaseHost
    $expectedDatabase = $databaseName
    $env:DB_HOST = $databaseHost
    $env:DB_PORT = $databasePort.ToString([Globalization.CultureInfo]::InvariantCulture)
    $env:DB_NAME = $databaseName
    $expectedHostNormalized = Normalize-Host $expectedHost
    if ($expectedHostNormalized -in @(
        "localhost", "127.0.0.1", "::1", "0.0.0.0", "0:0:0:0:0:0:0:0"
    )) {
        throw "The remote bootstrap refuses a local database host"
    }

    $jdbcOptions = ""
    if (-not [string]::IsNullOrWhiteSpace($env:DB_URL)) {
        $existingUrlMatch = [regex]::Match(
            [string]$env:DB_URL,
            '^jdbc:postgresql://(?<host>[^/:,@]+)(:(?<port>\d+))?/(?<database>[^/?#]+)(?<options>\?.*)?$')
        if (-not $existingUrlMatch.Success) {
            throw "Existing DB_URL must be a single-host PostgreSQL JDBC URL"
        }
        $jdbcOptions = $existingUrlMatch.Groups["options"].Value
    }
    $env:DB_URL = "jdbc:postgresql://{0}:{1}/{2}{3}" -f $databaseHost, $databasePort, $databaseName, $jdbcOptions
    $urlMatch = [regex]::Match(
        [string]$env:DB_URL,
        '^jdbc:postgresql://(?<host>[^/:,]+)(:(?<port>\d+))?/(?<database>[^/?#]+)(?:\?.*)?$')
    if (-not $urlMatch.Success) {
        throw "DB_URL must identify a single PostgreSQL hostname and database"
    }
    $urlHost = Normalize-Host $urlMatch.Groups["host"].Value
    $urlPort = if ($urlMatch.Groups["port"].Success) { [int]$urlMatch.Groups["port"].Value } else { 5432 }
    if ($urlHost -ne $expectedHostNormalized -or
        (Normalize-Host ([string]$env:DB_HOST)) -ne $expectedHostNormalized -or
        $urlPort -ne $databasePort -or
        $urlMatch.Groups["database"].Value -ne $databaseName) {
        throw "DB_URL does not match the five database connection details in the private environment"
    }

    $target = "{0}:{1}/{2}" -f $expectedHost, $databasePort, $expectedDatabase
    Write-Host "Remote database target from .env: $target"
    if ($ApplyApproved -and
        $proposal.implementationApproval.target -cne $target) {
        throw "The reviewed proposal does not authorize this exact database target; obtain and review a target-specific proposal"
    }

    $env:DEVELOPMENT_USER_SEED_ENABLED = "false"
    $env:DEVELOPMENT_ACCESS_PROPOSAL_JSON = $normalizedProposalText
    $env:MAIL_ENABLED = "false"
    $env:OUTBOX_ENABLED = "false"

    Write-Host "Remote development provisioning preflight"
    Write-Host "Fixture: 11 employees and 2 demo banks; reviewed proposal fingerprint verified."
    if ($ApplyApproved) {
        Write-Host "Apply requested; the runner will complete a dry-run before prompting for confirmation."
    }
    else {
        Write-Host "Dry-run mode: no records will be inserted."
    }

    $targetJar = Join-Path $root "identity-service\target\identity-service-1.0.0.jar"
    $sourceFiles = @(
        Get-ChildItem -LiteralPath (Join-Path $root "identity-service\src\main") -File -Recurse
        Get-Item -LiteralPath (Join-Path $root "pom.xml")
        Get-Item -LiteralPath (Join-Path $root "identity-service\pom.xml")
    )
    $jarIsCurrent = Test-Path -LiteralPath $targetJar -PathType Leaf
    if ($jarIsCurrent) {
        $jarTime = (Get-Item -LiteralPath $targetJar).LastWriteTimeUtc
        $jarIsCurrent = -not ($sourceFiles | Where-Object { $_.LastWriteTimeUtc -gt $jarTime })
    }
    if (-not $jarIsCurrent) {
        if (Test-Path -LiteralPath $targetJar -PathType Leaf) {
            try {
                $javaProcesses = @(Get-CimInstance -ClassName Win32_Process `
                    -Filter "Name='java.exe' OR Name='javaw.exe'" -ErrorAction Stop)
            }
            catch {
                throw "Could not safely check whether the Identity JAR is in use; refusing to rebuild it"
            }
            if (@($javaProcesses | Where-Object {
                        [string]::IsNullOrWhiteSpace($_.CommandLine)
                    }).Count -gt 0) {
                throw "A Java process command line could not be inspected; refusing to rebuild the Identity JAR"
            }
            $targetJarPath = [System.IO.Path]::GetFullPath($targetJar).Replace("/", "\")
            $jarUsers = @($javaProcesses | Where-Object {
                -not [string]::IsNullOrWhiteSpace($_.CommandLine) -and
                $_.CommandLine.Replace("/", "\").IndexOf(
                    $targetJarPath, [StringComparison]::OrdinalIgnoreCase) -ge 0
            })
            if ($jarUsers.Count -gt 0) {
                throw "The Identity JAR is in use by a Java process; run provisioning before starting Identity or rebuild after that process exits"
            }
        }
        $maven = Get-Command "mvn" -ErrorAction SilentlyContinue
        if (-not $maven) {
            throw "Maven is required to build the Identity JDBC bootstrap"
        }
        Push-Location $root
        try {
            & $maven.Source -pl identity-service -am -DskipTests package
            if ($LASTEXITCODE -ne 0) {
                throw "Identity bootstrap artifact build failed"
            }
        }
        finally {
            Pop-Location
        }
    }
    if (-not (Test-Path -LiteralPath $targetJar -PathType Leaf)) {
        throw "The Identity JDBC bootstrap artifact was not found"
    }

    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $archive = [System.IO.Compression.ZipFile]::OpenRead($targetJar)
    try {
        $manifestEntry = $archive.GetEntry("META-INF/MANIFEST.MF")
        if ($null -eq $manifestEntry) {
            throw "The Identity bootstrap artifact has no manifest"
        }
        $reader = New-Object System.IO.StreamReader($manifestEntry.Open())
        try {
            $manifestText = $reader.ReadToEnd()
        }
        finally {
            $reader.Dispose()
        }
    }
    finally {
        $archive.Dispose()
    }
    if ($manifestText -notmatch '(?m)^Main-Class:\s*org\.springframework\.boot\.loader\.launch\.JarLauncher\s*$' -or
        $manifestText -notmatch '(?m)^Start-Class:\s*com\.baseltrack\.IdentityServiceApplication\s*$') {
        throw "The bootstrap artifact is not the expected executable Identity service JAR"
    }

    $javaExecutable = $null
    if (-not [string]::IsNullOrWhiteSpace($env:JAVA_HOME)) {
        $javaHomeExecutable = Join-Path (Join-Path $env:JAVA_HOME "bin") "java.exe"
        if (Test-Path -LiteralPath $javaHomeExecutable -PathType Leaf) {
            $javaExecutable = $javaHomeExecutable
        }
    }
    if ([string]::IsNullOrWhiteSpace($javaExecutable)) {
        $javaCommand = Get-Command "java.exe" -CommandType Application -ErrorAction SilentlyContinue |
            Select-Object -First 1
        if ($null -eq $javaCommand) {
            $javaCommand = Get-Command "java" -CommandType Application -ErrorAction SilentlyContinue |
                Select-Object -First 1
        }
        if ($null -ne $javaCommand) {
            $javaExecutable = $javaCommand.Source
        }
    }
    if ([string]::IsNullOrWhiteSpace($javaExecutable)) {
        throw "Java executable was not found"
    }

    $runModes = if ($ApplyApproved) { @($false, $true) } else { @($false) }
    foreach ($isApply in $runModes) {
        $confirmTarget = ""
        if ($isApply) {
            $confirmTarget = Read-Host "Type the exact target '$target' to confirm apply"
            if ($confirmTarget -cne $target) {
                throw "Target confirmation did not match; no provisioning writes were performed"
            }
            $authorizationReference = Read-Host "Enter the company approval or change reference"
            if ([string]::IsNullOrWhiteSpace($authorizationReference)) {
                throw "A company authorization reference is required; no provisioning writes were performed"
            }
            $env:REMOTE_BOOTSTRAP_AUTHORIZATION_REFERENCE = $authorizationReference
        }

        $dryRunValue = if ($isApply) { "false" } else { "true" }
        $arguments = @(
            "-jar", $targetJar,
            "--spring.profiles.active=remote-development-bootstrap",
            "--spring.main.web-application-type=none",
            "--eureka.client.enabled=false",
            "--app.remote-development.bootstrap.enabled=true",
            "--app.remote-development.bootstrap.dry-run=$dryRunValue",
            "--app.remote-development.bootstrap.expected-host=$expectedHost",
            "--app.remote-development.bootstrap.expected-database=$expectedDatabase",
            "--app.remote-development.bootstrap.confirm-target=$confirmTarget",
            "--app.development.user-seed.enabled=false",
            "--app.mail.enabled=false",
            "--app.outbox.enabled=false"
        )
        if ($isApply) {
            $arguments += "--approved-remote-development-bootstrap"
        }

        Push-Location $root
        try {
            & $javaExecutable @arguments
            if ($LASTEXITCODE -ne 0) {
                throw "Remote development JDBC bootstrap failed; inspect sanitized output before retrying"
            }
        }
        finally {
            Pop-Location
        }
    }
}
finally {
    Restore-ProcessEnvironment -Snapshot $originalProcessEnvironment
}
