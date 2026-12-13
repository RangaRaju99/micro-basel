param(
    [string]$EnvFile = ".env",
    [string]$ProposalFile = "docs/proposals/development-access-proposal.json",
    [string]$PsqlPath,
    [string]$ApprovedProposalSha256,
    [switch]$ApplyApproved
)

$ErrorActionPreference = "Stop"
$originalProcessEnvironment = @{}
foreach ($name in [Environment]::GetEnvironmentVariables("Process").Keys) {
    $originalProcessEnvironment[[string]$name] =
        [Environment]::GetEnvironmentVariable([string]$name, "Process")
}
try {
$root = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
if (-not [System.IO.Path]::IsPathRooted($EnvFile)) {
    $EnvFile = Join-Path $root $EnvFile
}
if (-not [System.IO.Path]::IsPathRooted($ProposalFile)) {
    $ProposalFile = Join-Path $root $ProposalFile
}

function ConvertTo-SqlLiteral {
    param([string]$Value)
    return "'" + $Value.Replace("'", "''") + "'"
}

function Get-LocalSettings {
    param([string]$Path)
    $settings = @{}
    foreach ($lineValue in Get-Content -LiteralPath $Path) {
        $line = $lineValue.Trim()
        if ($line.Length -eq 0 -or $line.StartsWith("#")) {
            continue
        }
        $separator = $line.IndexOf("=")
        if ($separator -lt 1) {
            throw "Invalid environment entry; no secret values were displayed"
        }
        $name = $line.Substring(0, $separator).Trim()
        if ($settings.ContainsKey($name)) {
            throw "Duplicate environment variable in private settings file"
        }
        $value = $line.Substring($separator + 1).Trim()
        if ($value.Length -ge 2 -and
            (($value[0] -eq '"' -and $value[$value.Length - 1] -eq '"') -or
             ($value[0] -eq "'" -and $value[$value.Length - 1] -eq "'"))) {
            $value = $value.Substring(1, $value.Length - 2)
        }
        $settings[$name] = $value
    }
    return $settings
}

function Get-PsqlExecutable {
    param([string]$Override, [string]$ConfiguredPath)
    if (-not [string]::IsNullOrWhiteSpace($Override)) {
        if (-not (Test-Path -LiteralPath $Override -PathType Leaf)) {
            throw "The requested psql executable does not exist"
        }
        return (Resolve-Path -LiteralPath $Override).Path
    }
    $command = Get-Command "psql.exe" -CommandType Application -ErrorAction SilentlyContinue
    if (-not $command) {
        $command = Get-Command "psql" -CommandType Application -ErrorAction SilentlyContinue
    }
    if ($command) {
        return $command.Source
    }
    $verifiedPath = "C:\Program Files\PostgreSQL\18\bin\psql.exe"
    if (Test-Path -LiteralPath $verifiedPath -PathType Leaf) {
        return $verifiedPath
    }
    if (-not [string]::IsNullOrWhiteSpace($ConfiguredPath) -and
        (Test-Path -LiteralPath $ConfiguredPath -PathType Leaf)) {
        return (Resolve-Path -LiteralPath $ConfiguredPath).Path
    }
    throw "psql was not found; no bootstrap or database writes were attempted"
}

function Invoke-ReadOnlySnapshot {
    param(
        [string]$Executable,
        [object]$Proposal,
        [string[]]$PermissionCodes,
        [string[]]$RoleNames
    )
    $bankCodes = @($Proposal.banks | ForEach-Object { ConvertTo-SqlLiteral $_.bankCode })
    $usernames = @($Proposal.employees | ForEach-Object { ConvertTo-SqlLiteral $_.employeeId })
    $emails = @($Proposal.employees | ForEach-Object { ConvertTo-SqlLiteral $_.email.ToLowerInvariant() })
    $permissions = @($PermissionCodes | ForEach-Object { ConvertTo-SqlLiteral $_ })
    $roleLiterals = @($RoleNames | ForEach-Object { ConvertTo-SqlLiteral $_ })
    $schemaNames = @(
        "identity_schema", "configuration_schema", "ingestion_schema",
        "reconciliation_schema", "calculation_schema", "reporting_schema",
        "notification_schema"
    )
    $schemaLiterals = @($schemaNames | ForEach-Object { ConvertTo-SqlLiteral $_ })
    $query = @"
BEGIN TRANSACTION READ ONLY;
SELECT 'SCHEMAS', count(*)::text, '', '', '', '' FROM information_schema.schemata WHERE schema_name IN ($($schemaLiterals -join ','));
SELECT 'TABLES', count(*)::text, '', '', '', '' FROM information_schema.tables WHERE table_schema IN ($($schemaLiterals -join ',')) AND table_type = 'BASE TABLE';
SELECT 'WORKFLOW_TABLES', count(*)::text, '', '', '', ''
FROM information_schema.tables
WHERE table_schema = 'reporting_schema'
  AND table_name IN ('workflow_assignment_history', 'workflow_queries', 'workflow_query_history');
SELECT 'WORKFLOW_COLUMNS', count(*)::text, '', '', '', ''
FROM information_schema.columns
WHERE table_schema = 'reporting_schema'
  AND (
      (table_name = 'regulatory_reports' AND column_name = 'created_by_user_id')
      OR (table_name = 'workflow_instances' AND column_name IN ('report_version', 'created_by_user_id'))
      OR (table_name = 'workflow_approval_history'
          AND column_name IN ('actor_type', 'outcome', 'report_version', 'trace_id'))
  );
SELECT 'COUNTS',
 (SELECT count(*) FROM identity_schema.users)::text,
 (SELECT count(*) FROM identity_schema.banks)::text,
 (SELECT count(*) FROM identity_schema.user_roles)::text,
 (SELECT count(*) FROM identity_schema.user_bank_access)::text, '';
SELECT 'POLICY',
 minimum_length::text || '|' || maximum_length::text || '|' ||
 require_uppercase::text || '|' || require_lowercase::text || '|' ||
 require_digit::text || '|' || require_special::text,
 '', '', '', ''
FROM identity_schema.password_policies WHERE id = 1;
SELECT 'PERMISSION', code, status, '', '', ''
FROM identity_schema.permissions WHERE code IN ($($permissions -join ','));
SELECT 'BANK', code, name, coalesce(country, ''), status, ''
FROM identity_schema.banks WHERE code IN ($($bankCodes -join ','));
SELECT 'USER', username, lower(email), status, '', ''
FROM identity_schema.users
WHERE username IN ($($usernames -join ','))
   OR lower(email) IN ($($emails -join ','));
SELECT 'ROLE_PERMISSION', role.name, coalesce(permission.code, ''), role.status,
       coalesce(permission.status, ''), ''
FROM identity_schema.roles AS role
LEFT JOIN identity_schema.role_permissions AS mapping ON mapping.role_id = role.id
LEFT JOIN identity_schema.permissions AS permission ON permission.id = mapping.permission_id
WHERE role.name IN ($($roleLiterals -join ','));
SELECT 'ACTIVE_PERMISSION', code, '', '', '', ''
FROM identity_schema.permissions WHERE status = 'ACTIVE';
SELECT 'USER_ROLE', user_record.username, role.name, user_record.status, role.status, ''
FROM identity_schema.users AS user_record
JOIN identity_schema.user_roles AS mapping ON mapping.user_id = user_record.id
JOIN identity_schema.roles AS role ON role.id = mapping.role_id
WHERE user_record.username IN ($($usernames -join ','));
SELECT 'USER_BANK', user_record.username, bank.code, user_record.status,
       access_record.status, ''
FROM identity_schema.users AS user_record
JOIN identity_schema.user_bank_access AS access_record ON access_record.user_id = user_record.id
JOIN identity_schema.banks AS bank ON bank.id = access_record.bank_id
WHERE user_record.username IN ($($usernames -join ','));
ROLLBACK;
"@
    $oldPassword = [Environment]::GetEnvironmentVariable("PGPASSWORD", "Process")
    [Environment]::SetEnvironmentVariable("PGPASSWORD", $env:DB_PASSWORD, "Process")
    try {
        $output = $query | & $Executable -X --no-psqlrc -w --set ON_ERROR_STOP=1 `
            --host $env:DB_HOST --port $env:DB_PORT --username $env:DB_USERNAME `
            --dbname $env:DB_NAME --tuples-only --no-align --field-separator "`t"
        if ($LASTEXITCODE -ne 0) {
            throw "Read-only database preflight failed; no bootstrap writes were attempted"
        }
    }
    finally {
        [Environment]::SetEnvironmentVariable("PGPASSWORD", $oldPassword, "Process")
    }

    $snapshot = @{
        schemas = 0
        tables = 0
        workflowTables = 0
        workflowColumns = 0
        counts = @(0, 0, 0, 0)
        policy = $null
        permissions = @{}
        banks = @{}
        users = @()
        roles = @{}
        activePermissions = @()
        userRoles = @{}
        userBanks = @{}
    }
    foreach ($line in $output) {
        $parts = ([string]$line).Split([char]9)
        if ($parts.Count -lt 2) {
            continue
        }
        switch ($parts[0]) {
            "SCHEMAS" { $snapshot.schemas = [int]$parts[1] }
            "TABLES" { $snapshot.tables = [int]$parts[1] }
            "WORKFLOW_TABLES" { $snapshot.workflowTables = [int]$parts[1] }
            "WORKFLOW_COLUMNS" { $snapshot.workflowColumns = [int]$parts[1] }
            "COUNTS" { $snapshot.counts = @($parts[1], $parts[2], $parts[3], $parts[4]) }
            "POLICY" { $snapshot.policy = $parts[1] }
            "PERMISSION" { $snapshot.permissions[$parts[1]] = $parts[2] }
            "BANK" {
                $snapshot.banks[$parts[1]] = @{
                    name = $parts[2]
                    country = $parts[3]
                    status = $parts[4]
                }
            }
            "USER" {
                $snapshot.users += @{
                    username = $parts[1]
                    email = $parts[2]
                    status = $parts[3]
                }
            }
            "ROLE_PERMISSION" {
                if (-not $snapshot.roles.ContainsKey($parts[1])) {
                    $snapshot.roles[$parts[1]] = @{ status = $parts[3]; permissions = @() }
                }
                if ($parts[2]) {
                    $snapshot.roles[$parts[1]].permissions += $parts[2]
                }
                if ($parts[3] -ne "ACTIVE" -or ($parts[4] -and $parts[4] -ne "ACTIVE")) {
                    $snapshot.roles[$parts[1]].status = "INACTIVE"
                }
            }
            "ACTIVE_PERMISSION" { $snapshot.activePermissions += $parts[1] }
            "USER_ROLE" {
                if (-not $snapshot.userRoles.ContainsKey($parts[1])) {
                    $snapshot.userRoles[$parts[1]] = @()
                }
                $snapshot.userRoles[$parts[1]] += $parts[2]
                if ($parts[3] -ne "ACTIVE" -or $parts[4] -ne "ACTIVE") {
                    $snapshot.userRoles[$parts[1]] += "__INACTIVE__"
                }
            }
            "USER_BANK" {
                if (-not $snapshot.userBanks.ContainsKey($parts[1])) {
                    $snapshot.userBanks[$parts[1]] = @()
                }
                $snapshot.userBanks[$parts[1]] += $parts[2]
                if ($parts[3] -ne "ACTIVE" -or $parts[4] -ne "ACTIVE") {
                    $snapshot.userBanks[$parts[1]] += "__INACTIVE__"
                }
            }
        }
    }
    return $snapshot
}

function Test-PrivatePassword {
    param([string]$Password, [string]$Policy)
    if ([string]::IsNullOrWhiteSpace($Password) -or [string]::IsNullOrWhiteSpace($Policy)) {
        return $false
    }
    $parts = $Policy.Split("|")
    if ($parts.Count -ne 6) {
        return $false
    }
    $min = [int]$parts[0]
    $max = [int]$parts[1]
    $bytes = [System.Text.Encoding]::UTF8.GetByteCount($Password)
    return $Password.Length -ge $min -and $Password.Length -le $max -and $bytes -le 72 `
        -and ($parts[2] -ne "true" -or $Password -cmatch "[A-Z]") `
        -and ($parts[3] -ne "true" -or $Password -cmatch "[a-z]") `
        -and ($parts[4] -ne "true" -or $Password -match "\d") `
        -and ($parts[5] -ne "true" -or $Password -match "[^A-Za-z0-9]")
}

if (-not (Test-Path -LiteralPath $EnvFile -PathType Leaf)) {
    throw "Private environment file was not found; no bootstrap writes were attempted"
}
if (-not (Test-Path -LiteralPath $ProposalFile -PathType Leaf)) {
    throw "Development access proposal was not found; no bootstrap writes were attempted"
}

$proposalSha256 = (Get-FileHash -LiteralPath $ProposalFile -Algorithm SHA256).Hash
if ($ApplyApproved -and
    ($ApprovedProposalSha256 -notmatch '^[A-Fa-f0-9]{64}$' -or
     -not $proposalSha256.Equals($ApprovedProposalSha256, [StringComparison]::OrdinalIgnoreCase))) {
    throw "Apply requires the exact approved proposal SHA-256 via -ApprovedProposalSha256"
}

$settings = Get-LocalSettings -Path $EnvFile
$proposal = Get-Content -LiteralPath $ProposalFile -Raw | ConvertFrom-Json
$databaseUrl = [regex]::Match(
    [string]$settings["DB_URL"],
    '^jdbc:postgresql://(?<host>[^/:]+)(:(?<port>\d+))?/(?<database>[^?]+)(?:\?.*)?$')
if (-not $databaseUrl.Success) {
    throw "DB_URL is not a valid PostgreSQL JDBC URL"
}
$jdbcHost = $databaseUrl.Groups["host"].Value.ToLowerInvariant()
$configuredHost = [string]$settings["DB_HOST"]
$hostMatches = $jdbcHost -eq $configuredHost.ToLowerInvariant() -or
    ($jdbcHost -in @("localhost", "127.0.0.1") -and
     $configuredHost -in @("localhost", "127.0.0.1"))
$jdbcPort = if ($databaseUrl.Groups["port"].Success) {
    $databaseUrl.Groups["port"].Value
}
else {
    "5432"
}
if (-not $hostMatches -or $jdbcPort -ne [string]$settings["DB_PORT"] -or
    $databaseUrl.Groups["database"].Value -ne [string]$settings["DB_NAME"]) {
    throw "DB_URL host, port, or database does not match the explicit local database target"
}
if (@($proposal.employees).Count -ne 11 -or
    @($proposal.banks).Count -ne 2 -or
    $proposal.approvalStatus -notin @("PENDING", "APPROVED")) {
    throw "Development access proposal has an unsupported structure"
}
if (-not $proposal.approvalStatus.Equals("APPROVED", [StringComparison]::Ordinal)) {
    $approvalStatus = "PENDING"
}
else {
    $approvalStatus = "APPROVED"
}
if ($settings["DEVELOPMENT_USER_SEED_ENABLED"] -match "^(?i:true|1|yes)$") {
    throw "Set DEVELOPMENT_USER_SEED_ENABLED=false in the private environment file; this script never edits it"
}
if ($settings["SPRING_PROFILES_ACTIVE"] -notmatch "(^|,)local(,|$)" -or
    $settings["DB_NAME"] -ne "baseltrack" -or
    $settings["DB_HOST"] -notmatch "^(localhost|127\.0\.0\.1)$") {
    throw "Bootstrap is restricted to the configured local BaselTrack database and local Spring profile"
}

$rolePermissions = $proposal.rolePermissions
$permissionCodes = @(
    $rolePermissions.PSObject.Properties | ForEach-Object { $_.Value } |
        ForEach-Object { $_ } | Sort-Object -Unique
)
if ($permissionCodes | Where-Object { $_ -notmatch "^[A-Z][A-Z0-9_]{0,99}$" }) {
    throw "The proposal contains an invalid permission code"
}
$expectedEmployeeIds = @(
    "EMP1001", "EMP1002", "EMP1003", "EMP1004", "EMP1005", "EMP1006",
    "EMP1007", "EMP1008", "EMP1009", "EMP1010", "EMP1011"
)
if (@($proposal.employees.employeeId | Sort-Object -Unique).Count -ne 11 -or
    (@($proposal.employees.employeeId | Sort-Object) -join ",") -ne
    (@($expectedEmployeeIds | Sort-Object) -join ",")) {
    throw "The proposal must contain the eleven specified employee IDs exactly once"
}
foreach ($employee in $proposal.employees) {
    if ($employee.email -notmatch "^[^@\s]+@[^@\s]+\.invalid$" -or
        @($employee.bankCodes).Count -lt 1 -or
        @($employee.bankCodes | Sort-Object -Unique).Count -ne @($employee.bankCodes).Count) {
        throw "Each proposed employee needs a non-deliverable development email and bank scope"
    }
}
$employeeEmails = @($proposal.employees | ForEach-Object { ([string]$_.email).ToLowerInvariant() })
if (@($employeeEmails | Sort-Object -Unique).Count -ne $employeeEmails.Count) {
    throw "The proposal contains duplicate employee emails"
}
$bankCodes = @($proposal.banks | ForEach-Object { [string]$_.bankCode })
if (@($bankCodes | Sort-Object -Unique).Count -ne $bankCodes.Count) {
    throw "The proposal contains duplicate bank codes"
}
$knownBankCodes = @{}
foreach ($bankCode in $bankCodes) {
    $knownBankCodes[$bankCode] = $true
}
foreach ($employee in $proposal.employees) {
    foreach ($bankCode in $employee.bankCodes) {
        if (-not $knownBankCodes.ContainsKey([string]$bankCode)) {
            throw "Employee bank scope references an undeclared bank code"
        }
    }
}
$expectedRoleNames = @($proposal.employees.role | Sort-Object -Unique)
$roleNames = @($expectedRoleNames)
$configuredRoleNames = @($rolePermissions.PSObject.Properties.Name | Sort-Object -Unique)
$requiredRoleNames = @($expectedRoleNames | Where-Object { $_ -ne "Super Admin" })
if (($configuredRoleNames -join "|") -ne ($requiredRoleNames -join "|")) {
    throw "Role permission configuration must match the ten non-Super-Admin employee roles exactly"
}
foreach ($property in $rolePermissions.PSObject.Properties) {
    $codes = @($property.Value)
    if ($codes.Count -eq 0 -or @($codes | Sort-Object -Unique).Count -ne $codes.Count) {
        throw "Each role must have a non-empty permission set without duplicates"
    }
}

$loader = Join-Path $PSScriptRoot "load-env.ps1"
& $loader -EnvFile $EnvFile -Service identity-service
if ($env:DEVELOPMENT_USER_SEED_ENABLED -match "^(?i:true|1|yes)$") {
    throw "The private environment file must keep ordinary employee seeding disabled"
}
$psql = Get-PsqlExecutable -Override $PsqlPath -ConfiguredPath $settings["PSQL_PATH"]
$snapshot = Invoke-ReadOnlySnapshot -Executable $psql -Proposal $proposal `
    -PermissionCodes $permissionCodes -RoleNames $roleNames
$issues = [System.Collections.Generic.List[string]]::new()
if ($snapshot.schemas -ne 7 -or $snapshot.tables -ne 83 -or
    $snapshot.workflowTables -ne 3 -or $snapshot.workflowColumns -ne 7) {
    $issues.Add("Expected updated schema catalog (7 service schemas, 83 tables, all workflow tables and columns) was not found")
}
if (-not (Test-PrivatePassword -Password $env:DEFAULT_EMPLOYEE_PASSWORD -Policy $snapshot.policy)) {
    $issues.Add("A private development password is missing or does not satisfy the stored policy and BCrypt byte limit")
}
foreach ($code in $permissionCodes) {
    if ($snapshot.permissions[$code] -ne "ACTIVE") {
        $issues.Add("Required permission is not active: $code")
    }
}
foreach ($bank in $proposal.banks) {
    $existing = $snapshot.banks[$bank.bankCode]
    if ($existing -and ($existing.name -ne $bank.bankName -or
            $existing.country -ne $bank.country -or $existing.status -ne $bank.status)) {
        $issues.Add("Existing bank conflicts with the proposed fixture: $($bank.bankCode)")
    }
}
foreach ($employee in $proposal.employees) {
    $existing = @($snapshot.users | Where-Object {
        $_.username -eq $employee.employeeId -or $_.email -eq $employee.email.ToLowerInvariant()
    })
    if ($existing.Count -gt 1 -or
        ($existing.Count -eq 1 -and
         ($existing[0].username -ne $employee.employeeId -or
          $existing[0].email -ne $employee.email.ToLowerInvariant() -or
          $existing[0].status -ne "ACTIVE"))) {
        $issues.Add("Existing account conflicts with the proposed identity: $($employee.employeeId)")
    }
    if ($existing.Count -eq 1) {
        $actualRoles = @($snapshot.userRoles[$employee.employeeId] | Sort-Object -Unique)
        $expectedBanks = @($employee.bankCodes | Sort-Object -Unique)
        $actualBanks = @($snapshot.userBanks[$employee.employeeId] | Sort-Object -Unique)
        if (($actualRoles -join "|") -ne [string]$employee.role -or
            ($actualRoles -contains "__INACTIVE__") -or
            ($actualBanks -join "|") -ne ($expectedBanks -join "|") -or
            ($actualBanks -contains "__INACTIVE__")) {
            $issues.Add("Existing role or bank-access assignments conflict with the proposed identity: $($employee.employeeId)")
        }
    }
}
foreach ($roleName in $roleNames) {
    $existingRole = $snapshot.roles[$roleName]
    if ($existingRole) {
        if ($existingRole.status -ne "ACTIVE") {
            $issues.Add("Existing role is inactive: $roleName")
            continue
        }
        $actualPermissions = @($existingRole.permissions | Sort-Object -Unique)
        if ($roleName -eq "Super Admin") {
            $expectedPermissions = @($snapshot.activePermissions | Sort-Object -Unique)
        }
        else {
            $expectedPermissions = @($rolePermissions.$roleName | Sort-Object -Unique)
        }
        if ($actualPermissions.Count -eq 0 -or
            ($actualPermissions -join "|") -ne ($expectedPermissions -join "|")) {
            $issues.Add("Existing role permissions conflict with the approved mapping: $roleName")
        }
    }
}

Write-Host "Development access preflight (read-only)"
Write-Host ("Database: {0}; schemas: {1}; tables: {2}; workflow tables/columns: {3}/{4}" -f
    $settings["DB_NAME"], $snapshot.schemas, $snapshot.tables,
    $snapshot.workflowTables, $snapshot.workflowColumns)
Write-Host ("Current users/banks/user-role links/bank-access links: {0}" -f ($snapshot.counts -join "/"))
Write-Host ("Proposal: banks={0}, employees={1}, roles={2}; approval={3}" -f
    @($proposal.banks).Count, @($proposal.employees).Count,
    @($rolePermissions.PSObject.Properties).Count, $approvalStatus)
Write-Host "Proposal SHA-256: $proposalSha256"
if ($issues.Count -gt 0) {
    foreach ($issue in $issues) {
        Write-Warning $issue
    }
}
if (-not $ApplyApproved) {
    Write-Host "Validation-only mode completed. No bank, role, permission, employee, or access records were changed."
    if ($issues.Count -gt 0) {
        throw "Preflight found $($issues.Count) issue(s); review the approval package before any apply operation"
    }
    if ($approvalStatus -ne "APPROVED") {
        Write-Host "The proposal remains pending approval. No apply operation is permitted."
    }
    return
}
if ($approvalStatus -ne "APPROVED") {
    throw "The exact proposal must be approved before -ApplyApproved can be used"
}
if ($issues.Count -gt 0) {
    throw "Preflight found $($issues.Count) issue(s); no bootstrap writes were attempted"
}

$runtimeDirectory = Join-Path $root "logs\runtime\development-access-bootstrap"
New-Item -ItemType Directory -Path $runtimeDirectory -Force | Out-Null
$stamp = Get-Date -Format "yyyyMMdd-HHmmssfff"
$stdoutLog = Join-Path $runtimeDirectory ("stdout-" + $stamp + ".log")
$stderrLog = Join-Path $runtimeDirectory ("stderr-" + $stamp + ".log")
$bootstrapSucceeded = $false

try {
    $currentProposalSha256 = (Get-FileHash -LiteralPath $ProposalFile -Algorithm SHA256).Hash
    if (-not $proposalSha256.Equals($currentProposalSha256, [StringComparison]::OrdinalIgnoreCase)) {
        throw "The approved proposal changed after preflight; no bootstrap writes were attempted"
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
        $maven = Get-Command "mvn" -ErrorAction SilentlyContinue
        if (-not $maven) {
            throw "Maven is required to build the current Identity bootstrap artifact"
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
        throw "The Identity bootstrap artifact was not found after the build"
    }

    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $archive = [System.IO.Compression.ZipFile]::OpenRead($targetJar)
    try {
        $manifestEntry = $archive.GetEntry("META-INF/MANIFEST.MF")
        if ($null -eq $manifestEntry) {
            throw "The Identity bootstrap artifact has no manifest; no bootstrap writes were attempted"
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
        throw "The Identity bootstrap artifact is not the expected executable Spring Boot JAR; no bootstrap writes were attempted"
    }

    $employees = @{}
    foreach ($employee in $proposal.employees) {
        $employees[$employee.employeeId] = @{
            email = $employee.email
            bankCodes = @($employee.bankCodes)
        }
    }
    $banks = @{}
    foreach ($bank in $proposal.banks) {
        $banks[$bank.bankCode] = @{
            bankName = $bank.bankName
            country = $bank.country
            status = $bank.status
        }
    }
    $env:DEVELOPMENT_USER_SEED_ENABLED = "true"
    $env:DEVELOPMENT_USER_SEED_DRY_RUN = "false"
    $env:DEVELOPMENT_EMPLOYEES_JSON = $employees | ConvertTo-Json -Compress -Depth 8
    $env:DEVELOPMENT_ROLE_PERMISSIONS_JSON = $rolePermissions | ConvertTo-Json -Compress -Depth 8
    $env:DEVELOPMENT_BANKS_JSON = $banks | ConvertTo-Json -Compress -Depth 8
    $env:MAIL_ENABLED = "false"
    $env:OUTBOX_ENABLED = "false"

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
    $arguments = @(
        "-jar", ('"' + $targetJar + '"'),
        "--spring.profiles.active=local",
        "--spring.main.web-application-type=none",
        "--eureka.client.enabled=false",
        "--app.development.user-seed.enabled=true",
        "--app.development.user-seed.dry-run=false",
        "--approved-development-bootstrap"
    )
    $bootstrap = Start-Process -FilePath $javaExecutable -ArgumentList $arguments `
        -WorkingDirectory $root -RedirectStandardOutput $stdoutLog `
        -RedirectStandardError $stderrLog -Wait -PassThru
    if ($bootstrap.ExitCode -ne 0) {
        throw "Identity bootstrap failed with exit code $($bootstrap.ExitCode); review sanitized runtime logs"
    }

    $postSnapshot = Invoke-ReadOnlySnapshot -Executable $psql -Proposal $proposal `
        -PermissionCodes $permissionCodes -RoleNames $roleNames
    $postIssues = [System.Collections.Generic.List[string]]::new()
    if ($postSnapshot.schemas -ne 7 -or $postSnapshot.tables -ne 83 -or
        $postSnapshot.workflowTables -ne 3 -or $postSnapshot.workflowColumns -ne 7) {
        $postIssues.Add("Post-bootstrap schema verification did not match the reviewed target")
    }
    foreach ($bank in $proposal.banks) {
        $actualBank = $postSnapshot.banks[$bank.bankCode]
        if (-not $actualBank -or $actualBank.name -ne $bank.bankName -or
            $actualBank.country -ne $bank.country -or $actualBank.status -ne $bank.status) {
            $postIssues.Add("Post-bootstrap bank verification failed: $($bank.bankCode)")
        }
    }
    foreach ($employee in $proposal.employees) {
        $actualUsers = @($postSnapshot.users | Where-Object {
            $_.username -eq $employee.employeeId -and
            $_.email -eq $employee.email.ToLowerInvariant() -and
            $_.status -eq "ACTIVE"
        })
        $actualRoles = @($postSnapshot.userRoles[$employee.employeeId] | Sort-Object -Unique)
        $actualBanks = @($postSnapshot.userBanks[$employee.employeeId] | Sort-Object -Unique)
        $expectedBanks = @($employee.bankCodes | Sort-Object -Unique)
        if ($actualUsers.Count -ne 1 -or
            ($actualRoles -join "|") -ne [string]$employee.role -or
            ($actualRoles -contains "__INACTIVE__") -or
            ($actualBanks -join "|") -ne ($expectedBanks -join "|") -or
            ($actualBanks -contains "__INACTIVE__")) {
            $postIssues.Add("Post-bootstrap identity, role, or bank-scope verification failed: $($employee.employeeId)")
        }
    }
    foreach ($roleName in $roleNames) {
        $actualRole = $postSnapshot.roles[$roleName]
        if (-not $actualRole -or $actualRole.status -ne "ACTIVE") {
            $postIssues.Add("Post-bootstrap role verification failed: $roleName")
            continue
        }
        $actualPermissions = @($actualRole.permissions | Sort-Object -Unique)
        if ($roleName -eq "Super Admin") {
            $expectedPermissions = @($postSnapshot.activePermissions | Sort-Object -Unique)
        }
        else {
            $expectedPermissions = @($rolePermissions.$roleName | Sort-Object -Unique)
        }
        if (($actualPermissions -join "|") -ne ($expectedPermissions -join "|")) {
            $postIssues.Add("Post-bootstrap permission mapping verification failed: $roleName")
        }
    }
    if ($postIssues.Count -gt 0) {
        throw "Post-bootstrap verification found $($postIssues.Count) issue(s); review the sanitized report before any retry"
    }
    $bootstrapSucceeded = $true
}
finally {
    foreach ($name in @(
        "DEVELOPMENT_USER_SEED_ENABLED", "DEVELOPMENT_USER_SEED_DRY_RUN",
        "DEVELOPMENT_EMPLOYEES_JSON", "DEVELOPMENT_ROLE_PERMISSIONS_JSON",
        "DEVELOPMENT_BANKS_JSON", "MAIL_ENABLED", "OUTBOX_ENABLED"
    )) {
        [Environment]::SetEnvironmentVariable($name, $null, "Process")
    }
}

if (-not $bootstrapSucceeded) {
    throw "Development access bootstrap did not complete successfully"
}
Write-Host "Approved development access bootstrap completed. Secret values were not logged."
}
finally {
    foreach ($name in [Environment]::GetEnvironmentVariables("Process").Keys) {
        if (-not $originalProcessEnvironment.ContainsKey([string]$name)) {
            [Environment]::SetEnvironmentVariable([string]$name, $null, "Process")
        }
    }
    foreach ($name in $originalProcessEnvironment.Keys) {
        [Environment]::SetEnvironmentVariable(
            [string]$name, [string]$originalProcessEnvironment[$name], "Process")
    }
}
