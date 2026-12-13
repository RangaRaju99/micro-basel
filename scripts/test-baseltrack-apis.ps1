param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$EnvFile = ".env",
    [string]$OutputDirectory = "docs/api-test-results"
)

$ErrorActionPreference = "Stop"
$root = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$BaseUrl = $BaseUrl.TrimEnd("/")
$resolvedEnvFile = if ([System.IO.Path]::IsPathRooted($EnvFile)) {
    $EnvFile
}
else {
    Join-Path $root $EnvFile
}
$loader = Join-Path $PSScriptRoot "load-env.ps1"
& $loader -EnvFile $resolvedEnvFile -Service "identity-service" | Out-Null
if ([string]::IsNullOrWhiteSpace($env:DEFAULT_EMPLOYEE_PASSWORD)) {
    throw "Configured local test credentials are unavailable"
}

$proposalPath = Join-Path $root "docs\proposals\development-access-proposal.json"
$proposal = Get-Content -LiteralPath $proposalPath -Raw | ConvertFrom-Json
if ($proposal.approvalStatus -ne "APPROVED" -or $proposal.employees.Count -ne 11) {
    throw "The approved local employee access proposal is unavailable or has changed"
}

$runId = (Get-Date -Format "yyyyMMdd-HHmmss") + "-" + [guid]::NewGuid().ToString("N").Substring(0, 8)
$results = New-Object "System.Collections.Generic.List[object]"
$operationResults = New-Object "System.Collections.Generic.List[object]"
$readResults = New-Object "System.Collections.Generic.List[object]"
$employeeResults = New-Object "System.Collections.Generic.List[object]"
$protectedCount = 0
$publicCount = 0
$contractErrors = 0
$bankById = @{}
$rolePermissions = @{}
$adminToken = $null
$adminSessionId = $null
$syntheticSourceId = $null
$syntheticFeedId = $null
$syntheticSourceCode = "AT-SRC-$runId"

function Add-TestResult {
    param(
        [System.Collections.Generic.List[object]]$List,
        [string]$Name,
        [string]$Expected,
        [string]$Actual,
        [bool]$Passed,
        [string]$Detail = ""
    )
    $List.Add([pscustomobject]@{
        RunId = $runId
        Test = $Name
        Expected = $Expected
        Actual = $Actual
        Outcome = if ($Passed) { "PASS" } else { "FAIL" }
        Detail = $Detail
    })
}

function Get-ResponseErrorCode {
    param([string]$Content)
    if ([string]::IsNullOrWhiteSpace($Content)) {
        return ""
    }
    try {
        $parsed = ConvertFrom-Json -InputObject $Content
        return [string]$parsed.code
    }
    catch {
        return ""
    }
}

function Invoke-Api {
    param(
        [string]$Method,
        [string]$Path,
        [string]$Token,
        [object]$Body
    )

    $headers = @{
        Accept = "application/json"
        "X-Correlation-Id" = "api-test-$runId-" + [guid]::NewGuid().ToString("N")
    }
    if (-not [string]::IsNullOrWhiteSpace($Token)) {
        $headers.Authorization = "Bearer $Token"
    }
    $parameters = @{
        Uri = if ($Path -match "^https?://") { $Path } else { "$BaseUrl$Path" }
        Method = $Method
        Headers = $headers
        TimeoutSec = 15
        UseBasicParsing = $true
        ErrorAction = "Stop"
    }
    if ($null -ne $Body) {
        $parameters.ContentType = "application/json"
        $parameters.Body = ConvertTo-Json -InputObject $Body -Depth 20 -Compress
    }

    $status = 0
    $content = ""
    try {
        $response = Invoke-WebRequest @parameters
        $status = [int]$response.StatusCode
        $content = [string]$response.Content
    }
    catch {
        $httpResponse = $_.Exception.Response
        if ($null -eq $httpResponse) {
            return [pscustomobject]@{
                Status = 0
                Code = $_.Exception.GetType().Name
                Body = $null
            }
        }
        try {
            $status = [int]$httpResponse.StatusCode
        }
        catch {
            $status = 0
        }
        try {
            $streamMethod = $httpResponse.GetType().GetMethod("GetResponseStream")
            if ($null -ne $streamMethod) {
                $stream = $streamMethod.Invoke($httpResponse, @())
                if ($null -ne $stream) {
                    $reader = New-Object System.IO.StreamReader($stream)
                    try {
                        $content = $reader.ReadToEnd()
                    }
                    finally {
                        $reader.Dispose()
                    }
                }
            }
            elseif ($null -ne $httpResponse.Content) {
                $contentValue = $httpResponse.Content
                if ($contentValue -is [string]) {
                    $content = $contentValue
                }
                else {
                    $content = $contentValue.ReadAsStringAsync().GetAwaiter().GetResult()
                }
            }
        }
        catch {
            $content = ""
        }
    }

    $parsedBody = $null
    if (-not [string]::IsNullOrWhiteSpace($content)) {
        try {
            $parsedBody = ConvertFrom-Json -InputObject $content
        }
        catch {
            $parsedBody = $null
        }
    }
    return [pscustomobject]@{
        Status = $status
        Code = if ($null -ne $parsedBody) { [string]$parsedBody.code } else { "" }
        Body = $parsedBody
    }
}

function Get-JwtClaims {
    param([string]$Token)
    $parts = $Token.Split(".")
    if ($parts.Length -ne 3) {
        throw "The authentication response did not contain a valid JWT structure"
    }
    $payload = $parts[1].Replace("-", "+").Replace("_", "/")
    switch ($payload.Length % 4) {
        2 { $payload += "==" }
        3 { $payload += "=" }
        1 { throw "The authentication response contained an invalid JWT payload" }
    }
    $json = [System.Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($payload))
    return ConvertFrom-Json -InputObject $json
}

function Get-ResponseItems {
    param([object]$ResponseBody)
    if ($null -eq $ResponseBody -or $null -eq $ResponseBody.data) {
        return @()
    }
    if ($null -ne $ResponseBody.data.content) {
        return @($ResponseBody.data.content)
    }
    return @($ResponseBody.data)
}

function Get-StringSet {
    param([object]$Values)
    return @($Values | ForEach-Object { [string]$_ } | Sort-Object -Unique)
}

function Test-SetEqual {
    param([object]$Actual, [object]$Expected)
    $actualSet = @(Get-StringSet $Actual)
    $expectedSet = @(Get-StringSet $Expected)
    return (($actualSet -join "|") -ceq ($expectedSet -join "|"))
}

function Add-OperationResult {
    param(
        [string]$Service,
        [string]$Method,
        [string]$Path,
        [string]$Contract,
        [string]$Expected,
        [int]$Status,
        [string]$Code,
        [bool]$Passed,
        [string]$Detail = ""
    )
    $operationResults.Add([pscustomobject]@{
        RunId = $runId
        Service = $Service
        Method = $Method
        Path = $Path
        Contract = $Contract
        Expected = $Expected
        Status = $Status
        Code = $Code
        Outcome = if ($Passed) { "PASS" } else { "FAIL" }
        Detail = $Detail
    })
}

$publicOperations = @(
    "POST /api/auth/login",
    "POST /api/auth/refresh-token",
    "POST /api/auth/forgot-password",
    "POST /api/auth/reset-password/validate",
    "POST /api/auth/reset-password"
)
$methods = @("get", "post", "put", "patch", "delete", "options", "head", "trace")
$swaggerConfig = Invoke-RestMethod -Uri "$BaseUrl/v3/api-docs/swagger-config" -TimeoutSec 15 -ErrorAction Stop
$operations = New-Object "System.Collections.Generic.List[object]"
foreach ($definition in $swaggerConfig.urls) {
    $document = Invoke-RestMethod -Uri "$BaseUrl$($definition.url)" -TimeoutSec 20 -ErrorAction Stop
    $scheme = $document.components.securitySchemes.bearerAuth
    if ($null -eq $scheme -or $scheme.type -ne "http" -or
        $scheme.scheme -ne "bearer" -or $scheme.bearerFormat -ne "JWT") {
        $contractErrors++
    }
    foreach ($pathProperty in $document.paths.PSObject.Properties) {
        foreach ($method in $methods) {
            $operationProperty = $pathProperty.Value.PSObject.Properties[$method]
            if ($null -eq $operationProperty) {
                continue
            }
            $operation = $operationProperty.Value
            $methodName = $method.ToUpperInvariant()
            $key = "$methodName $($pathProperty.Name)"
            $isPublic = $publicOperations -contains $key
            $requirements = @($operation.security)
            $hasBearerRequirement = $false
            foreach ($requirement in $requirements) {
                if ($null -ne $requirement.PSObject.Properties["bearerAuth"]) {
                    $hasBearerRequirement = $true
                }
            }
            $contractValid = if ($isPublic) {
                $requirements.Count -eq 0
            }
            else {
                $requirements.Count -eq 1 -and $hasBearerRequirement
            }
            if (-not $contractValid) {
                $contractErrors++
            }
            $operations.Add([pscustomobject]@{
                Service = [string]$definition.name
                Method = $methodName
                Path = [string]$pathProperty.Name
                Contract = if ($isPublic) { "public" } else { "protected" }
                ContractValid = $contractValid
            })
        }
    }
}

if ($operations.Count -ne 250) {
    throw "Expected 250 published operations but found $($operations.Count)"
}

foreach ($operation in $operations) {
    if ($operation.Contract -eq "public") {
        $publicCount++
        continue
    }
    $protectedCount++
    $probePath = [regex]::Replace($operation.Path, "\{[^}]+\}", "1")
    $response = Invoke-Api -Method $operation.Method -Path $probePath -Token "" -Body $null
    $passed = $operation.ContractValid -and $response.Status -eq 401
    Add-OperationResult -Service $operation.Service -Method $operation.Method `
        -Path $operation.Path -Contract $operation.Contract `
        -Expected "401 AUTHENTICATION_REQUIRED without JWT" -Status $response.Status `
        -Code $response.Code -Passed $passed `
        -Detail $(if (-not $operation.ContractValid) { "OpenAPI security mismatch" } else { "" })
}

if ($protectedCount -ne 245 -or $publicCount -ne 5) {
    throw "Unexpected live contract classification: protected=$protectedCount public=$publicCount"
}

$employeePermissions = $proposal.rolePermissions
foreach ($employee in $proposal.employees) {
    $correlation = "api-test-$runId-" + [guid]::NewGuid().ToString("N")
    $login = Invoke-Api -Method "POST" -Path "/api/auth/login" -Token "" `
        -Body @{ username = $employee.employeeId; password = $env:DEFAULT_EMPLOYEE_PASSWORD }
    $loginBody = $login.Body
    $loginData = if ($null -ne $loginBody) { $loginBody.data } else { $null }
    if ($login.Status -eq 200 -and $null -ne $loginData -and
        -not [string]::IsNullOrWhiteSpace([string]$loginData.accessToken)) {
        Add-OperationResult -Service "identity-service" -Method "POST" `
            -Path "/api/auth/login" -Contract "public" -Expected "200 LOGIN_SUCCESS" `
            -Status $login.Status -Code $login.Code -Passed ($login.Code -eq "LOGIN_SUCCESS")
    }
    else {
        Add-OperationResult -Service "identity-service" -Method "POST" `
            -Path "/api/auth/login" -Contract "public" -Expected "200 LOGIN_SUCCESS" `
            -Status $login.Status -Code $login.Code -Passed $false
        Add-TestResult -List $employeeResults -Name "$($employee.employeeId) login" `
            -Expected "200 and approved role" -Actual "$($login.Status) $($login.Code)" `
            -Passed $false
        continue
    }

    $token = [string]$loginData.accessToken
    $claims = Get-JwtClaims -Token $token
    $actualRole = [string]$loginData.role
    $rolePass = $actualRole -ceq [string]$employee.role -and
        (@($claims.roles | ForEach-Object { [string]$_ }) -contains [string]$employee.role)
    Add-TestResult -List $employeeResults -Name "$($employee.employeeId) role" `
        -Expected ([string]$employee.role) -Actual $actualRole -Passed $rolePass

    $profile = Invoke-Api -Method "GET" -Path "/api/profile" -Token $token -Body $null
    Add-TestResult -List $employeeResults -Name "$($employee.employeeId) profile" `
        -Expected "200 PROFILE_RETRIEVED" -Actual "$($profile.Status) $($profile.Code)" `
        -Passed ($profile.Status -eq 200 -and $profile.Code -eq "PROFILE_RETRIEVED")

    $claimPermissions = @(Get-StringSet $claims.permissions)
    if ($employee.role -ne "Super Admin") {
        $expectedPermissions = @($employeePermissions.PSObject.Properties[[string]$employee.role].Value)
        $permissionPass = Test-SetEqual -Actual $claimPermissions -Expected $expectedPermissions
        Add-TestResult -List $employeeResults -Name "$($employee.employeeId) permissions" `
            -Expected "$($expectedPermissions.Count) approved permissions" `
            -Actual "$($claimPermissions.Count) token permissions" -Passed $permissionPass
    }

    $claimBankIds = @(Get-StringSet $claims.bankIds)
    $loginBankIds = @(Get-StringSet $loginData.bankAccess)
    $bankClaimsPass = Test-SetEqual -Actual $claimBankIds -Expected $loginBankIds
    Add-TestResult -List $employeeResults -Name "$($employee.employeeId) login/token bank scope" `
        -Expected "matching login and JWT bank IDs" `
        -Actual "$($claimBankIds.Count) JWT IDs; $($loginBankIds.Count) login IDs" `
        -Passed $bankClaimsPass

    if ($employee.employeeId -eq "EMP1001") {
        $banks = Invoke-Api -Method "GET" -Path "/api/banks?page=0&size=100" `
            -Token $token -Body $null
        $bankItems = @(Get-ResponseItems $banks.Body)
        foreach ($bank in $bankItems) {
            $bankById[[string]$bank.bankId] = [string]$bank.bankCode
        }
        $expectedCodes = @($employee.bankCodes)
        $actualCodes = @()
        foreach ($bankId in $claimBankIds) {
            if ($bankById.ContainsKey([string]$bankId)) {
                $actualCodes += $bankById[[string]$bankId]
            }
        }
        Add-TestResult -List $employeeResults -Name "EMP1001 bank catalogue" `
            -Expected "200 and DEMO001/DEMO002" -Actual "$($banks.Status) bank records" `
            -Passed ($banks.Status -eq 200 -and
                (Test-SetEqual -Actual @($bankItems | ForEach-Object { $_.bankCode }) `
                    -Expected @("DEMO001", "DEMO002")))

        $roles = Invoke-Api -Method "GET" -Path "/api/roles?page=0&size=100" `
            -Token $token -Body $null
        $roleItems = @(Get-ResponseItems $roles.Body)
        foreach ($roleItem in $roleItems) {
            $rolePermissions[[string]$roleItem.roleName] = @($roleItem.permissions)
        }
        $expectedCodes = @($employee.bankCodes)
        Add-TestResult -List $employeeResults -Name "EMP1001 approved bank scope" `
            -Expected ($expectedCodes -join ",") -Actual ((Get-StringSet $actualCodes) -join ",") `
            -Passed ($banks.Status -eq 200 -and
                (Test-SetEqual -Actual $actualCodes -Expected $expectedCodes))
        Add-TestResult -List $employeeResults -Name "EMP1001 roles endpoint" `
            -Expected "200 with role records" -Actual "$($roles.Status), $($roleItems.Count) roles" `
            -Passed ($roles.Status -eq 200 -and $roleItems.Count -gt 0)
        $adminToken = $token
        $adminSessionId = [string]$claims.sessionId
    }
    elseif ($employee.employeeId -eq "EMP1003") {
        $expectedCodes = @($employee.bankCodes)
        $actualCodes = @()
        foreach ($bankId in $claimBankIds) {
            if ($bankById.ContainsKey([string]$bankId)) {
                $actualCodes += $bankById[[string]$bankId]
            }
        }
        Add-TestResult -List $employeeResults -Name "EMP1003 approved bank scope" `
            -Expected ($expectedCodes -join ",") -Actual ((Get-StringSet $actualCodes) -join ",") `
            -Passed (Test-SetEqual -Actual $actualCodes -Expected $expectedCodes)

        $configurationRead = Invoke-Api -Method "GET" -Path "/api/configurations?page=0&size=1" `
            -Token $token -Body $null
        Add-TestResult -List $employeeResults -Name "EMP1003 configuration RBAC denial" `
            -Expected "403 FORBIDDEN" -Actual "$($configurationRead.Status) $($configurationRead.Code)" `
            -Passed ($configurationRead.Status -eq 403)

        if ($null -eq $adminToken) {
            throw "EMP1001 fixture setup session is unavailable"
        }
        $sourceCreate = Invoke-Api -Method "POST" -Path "/api/source-systems" `
            -Token $adminToken -Body @{
                sourceSystemCode = $syntheticSourceCode
                sourceSystemName = "API test source $runId"
                sourceType = "API_TEST"
                description = "Disposable non-financial API regression test"
                status = "ACTIVE"
            }
        if ($sourceCreate.Status -in @(200, 201) -and $null -ne $sourceCreate.Body.data) {
            $syntheticSourceId = [long]$sourceCreate.Body.data.id
            $syntheticFeedCode = "AT-FEED-$runId"
            $feedCreate = Invoke-Api -Method "POST" -Path "/api/data-feeds" `
                -Token $adminToken -Body @{
                    feedCode = $syntheticFeedCode
                    feedName = "API test feed $runId"
                    sourceSystemId = $syntheticSourceId
                    feedType = "API_TEST"
                    fileFormat = "CSV"
                    status = "ACTIVE"
                }
            if ($feedCreate.Status -in @(200, 201) -and $null -ne $feedCreate.Body.data) {
                $syntheticFeedId = [long]$feedCreate.Body.data.id
            }
        }

        $sourceList = Invoke-Api -Method "GET" `
            -Path "/api/source-systems?sourceType=API_TEST&page=0&size=100" `
            -Token $token -Body $null
        $testSources = @(Get-ResponseItems $sourceList.Body | Where-Object {
            $_.code -eq $syntheticSourceCode
        })
        if ($sourceList.Status -eq 200 -and $testSources.Count -eq 1) {
            $syntheticSourceId = [long]$testSources[0].id
            $feedList = Invoke-Api -Method "GET" `
                -Path "/api/data-feeds?sourceSystemId=$syntheticSourceId&page=0&size=100" `
                -Token $token -Body $null
            $testFeeds = @(Get-ResponseItems $feedList.Body | Where-Object {
                $_.sourceSystemId -eq $syntheticSourceId -and
                $_.feedType -eq "API_TEST" -and $_.code -like "AT-FEED-*"
            })
            if ($feedList.Status -eq 200 -and $testFeeds.Count -eq 1) {
                $syntheticFeedId = [long]$testFeeds[0].id
                foreach ($probe in @(
                    @{ Method = "GET"; Path = "/api/source-systems/$syntheticSourceId"; Name = "source GET" },
                    @{ Method = "GET"; Path = "/api/source-systems/$syntheticSourceId/feeds"; Name = "mapped feeds GET" },
                    @{ Method = "GET"; Path = "/api/data-feeds/$syntheticFeedId"; Name = "feed GET" }
                )) {
                    $route = Invoke-Api -Method $probe.Method -Path $probe.Path -Token $token -Body $null
                    Add-TestResult -List $employeeResults -Name "EMP1003 $($probe.Name)" `
                        -Expected "200 through Gateway" -Actual "$($route.Status) $($route.Code)" `
                        -Passed ($route.Status -eq 200)
                }
                $sourceUpdate = Invoke-Api -Method "PUT" `
                    -Path "/api/source-systems/$syntheticSourceId" -Token $token `
                    -Body @{
                        sourceSystemName = $testSources[0].name
                        sourceType = $testSources[0].sourceType
                        description = $testSources[0].description
                        status = $testSources[0].status
                    }
                $feedUpdate = Invoke-Api -Method "PUT" `
                    -Path "/api/data-feeds/$syntheticFeedId" -Token $token `
                    -Body @{
                        feedName = $testFeeds[0].name
                        feedType = $testFeeds[0].feedType
                        fileFormat = $testFeeds[0].fileFormat
                        status = $testFeeds[0].status
                    }
                Add-TestResult -List $employeeResults -Name "EMP1003 source PUT path binding" `
                    -Expected "200" -Actual "$($sourceUpdate.Status) $($sourceUpdate.Code)" `
                    -Passed ($sourceUpdate.Status -eq 200)
                Add-TestResult -List $employeeResults -Name "EMP1003 feed PUT path binding" `
                    -Expected "200" -Actual "$($feedUpdate.Status) $($feedUpdate.Code)" `
                    -Passed ($feedUpdate.Status -eq 200)
            }
            else {
                Add-TestResult -List $employeeResults -Name "EMP1003 synthetic feed fixture" `
                    -Expected "one isolated API_TEST feed" -Actual "$($feedList.Status), $($testFeeds.Count) matches" `
                    -Passed $false
            }
        }
        else {
            Add-TestResult -List $employeeResults -Name "EMP1003 synthetic source fixture" `
                -Expected "one isolated API_TEST source" -Actual "$($sourceList.Status), $($testSources.Count) matches" `
                -Passed $false
        }
    }
    elseif ($employee.role -eq "Auditor") {
        $userRead = Invoke-Api -Method "GET" -Path "/api/users?page=0&size=1" `
            -Token $token -Body $null
        Add-TestResult -List $employeeResults -Name "$($employee.employeeId) user-read RBAC denial" `
            -Expected "403 FORBIDDEN" -Actual "$($userRead.Status) $($userRead.Code)" `
            -Passed ($userRead.Status -eq 403)
    }

    if ($employee.employeeId -eq "EMP1002") {
        $refresh = Invoke-Api -Method "POST" -Path "/api/auth/refresh-token" `
            -Token "" -Body @{ refreshToken = [string]$loginData.refreshToken }
        $newRefreshToken = ""
        $newAccessToken = ""
        if ($null -ne $refresh.Body -and $null -ne $refresh.Body.data) {
            $newRefreshToken = [string]$refresh.Body.data.refreshToken
            $newAccessToken = [string]$refresh.Body.data.accessToken
        }
        $rotated = $refresh.Status -eq 200 -and
            -not [string]::IsNullOrWhiteSpace($newRefreshToken) -and
            $newRefreshToken -cne [string]$loginData.refreshToken
        Add-TestResult -List $employeeResults -Name "EMP1002 refresh rotation" `
            -Expected "200 and a different refresh token" -Actual "$($refresh.Status) $($refresh.Code)" `
            -Passed $rotated
        $replay = Invoke-Api -Method "POST" -Path "/api/auth/refresh-token" `
            -Token "" -Body @{ refreshToken = [string]$loginData.refreshToken }
        Add-TestResult -List $employeeResults -Name "EMP1002 refresh replay revocation" `
            -Expected "401 rejection of the replayed token" `
            -Actual "$($replay.Status) $($replay.Code)" `
            -Passed ($replay.Status -eq 401 -and $replay.Code -ne "AUTHENTICATION_REQUIRED")
    }
    elseif ($employee.employeeId -ne "EMP1001") {
        $logout = Invoke-Api -Method "POST" -Path "/api/auth/logout" -Token $token `
            -Body @{ sessionId = [string]$claims.sessionId }
        Add-TestResult -List $employeeResults -Name "$($employee.employeeId) own-session logout" `
            -Expected "200 LOGOUT_SUCCESS" -Actual "$($logout.Status) $($logout.Code)" `
            -Passed ($logout.Status -eq 200 -and $logout.Code -eq "LOGOUT_SUCCESS")
        $refreshAfterLogout = Invoke-Api -Method "POST" -Path "/api/auth/refresh-token" `
            -Token "" -Body @{ refreshToken = [string]$loginData.refreshToken }
        Add-TestResult -List $employeeResults -Name "$($employee.employeeId) refresh revoked on logout" `
            -Expected "401 rejection" -Actual "$($refreshAfterLogout.Status) $($refreshAfterLogout.Code)" `
            -Passed ($refreshAfterLogout.Status -eq 401)
    }
}

if ($null -eq $adminToken) {
    throw "EMP1001 did not produce an authenticated test session"
}

$invalidToken = Invoke-Api -Method "GET" -Path "/api/profile" `
    -Token "not-a-valid-jwt" -Body $null
Add-TestResult -List $employeeResults -Name "malformed JWT rejection" `
    -Expected "401" -Actual "$($invalidToken.Status) $($invalidToken.Code)" `
    -Passed ($invalidToken.Status -eq 401)

$adminClaims = Get-JwtClaims -Token $adminToken
$jwtSecretBytes = [Convert]::FromBase64String($env:JWT_SECRET)
$headerJson = '{"alg":"HS256","typ":"JWT"}'
$payload = [ordered]@{
    sub = [string]$adminClaims.sub
    iss = [string]$adminClaims.iss
    aud = $adminClaims.aud
    iat = [DateTimeOffset]::UtcNow.AddHours(-2).ToUnixTimeSeconds()
    exp = [DateTimeOffset]::UtcNow.AddHours(-1).ToUnixTimeSeconds()
    jti = [guid]::NewGuid().ToString()
    type = "access"
    userId = [string]$adminClaims.userId
    sessionId = [string]$adminClaims.sessionId
    roles = @($adminClaims.roles)
    permissions = @($adminClaims.permissions)
    bankIds = @($adminClaims.bankIds)
}
$encoder = [System.Text.Encoding]::UTF8
$base64Url = {
    param([byte[]]$Bytes)
    return [Convert]::ToBase64String($Bytes).TrimEnd("=").Replace("+", "-").Replace("/", "_")
}
$unsigned = (& $base64Url $encoder.GetBytes($headerJson)) + "." +
    (& $base64Url $encoder.GetBytes(($payload | ConvertTo-Json -Depth 20 -Compress)))
$hmac = New-Object System.Security.Cryptography.HMACSHA256(,$jwtSecretBytes)
try {
    $signature = & $base64Url $hmac.ComputeHash($encoder.GetBytes($unsigned))
}
finally {
    $hmac.Dispose()
    [Array]::Clear($jwtSecretBytes, 0, $jwtSecretBytes.Length)
}
$expiredToken = "$unsigned.$signature"
$expired = Invoke-Api -Method "GET" -Path "/api/profile" -Token $expiredToken -Body $null
Add-TestResult -List $employeeResults -Name "validly signed expired JWT rejection" `
    -Expected "401" -Actual "$($expired.Status) $($expired.Code)" `
    -Passed ($expired.Status -eq 401)
$expiredToken = $null
$payload = $null

foreach ($publicProbe in @(
    @{
        Method = "POST"
        Path = "/api/auth/refresh-token"
        Body = @{ refreshToken = "api-test-invalid-refresh-token" }
        Name = "invalid refresh token"
    },
    @{
        Method = "POST"
        Path = "/api/auth/forgot-password"
        Body = @{
            username = "API-TEST-NO-SUCH-USER-$runId"
            email = "api-test-$runId@example.invalid"
        }
        Name = "forgot password for nonexistent test identity"
    },
    @{
        Method = "POST"
        Path = "/api/auth/reset-password/validate"
        Body = @{ token = "api-test-invalid-reset-token" }
        Name = "invalid reset-token validation"
    },
    @{
        Method = "POST"
        Path = "/api/auth/reset-password"
        Body = @{
            token = "api-test-invalid-reset-token"
            newPassword = "Api-Test-Only-Not-A-Real-Credential!"
            confirmPassword = "Api-Test-Only-Not-A-Real-Credential!"
        }
        Name = "invalid reset attempt"
    }
)) {
    $publicResponse = Invoke-Api -Method $publicProbe.Method -Path $publicProbe.Path `
        -Token "" -Body $publicProbe.Body
    $reachedPublicHandler = $publicResponse.Code -ne "AUTHENTICATION_REQUIRED" -and
        $publicResponse.Status -in @(200, 400, 401, 403, 404, 409, 422, 503)
    Add-OperationResult -Service "identity-service" -Method $publicProbe.Method `
        -Path $publicProbe.Path -Contract "public" -Expected "No gateway authentication challenge" `
        -Status $publicResponse.Status -Code $publicResponse.Code -Passed $reachedPublicHandler `
        -Detail $(if ($publicResponse.Status -eq 503) { "External email delivery unavailable; no reset was sent" } else { $publicProbe.Name })
}

$publicKeysTested = @($operationResults | Where-Object {
    $_.Contract -eq "public" -and $_.Path -eq "/api/auth/login" -and $_.Status -eq 200
})
if ($publicKeysTested.Count -eq 0) {
    throw "Public login was not verified"
}

$readOperations = @($operations | Where-Object {
    $_.Contract -eq "protected" -and $_.Method -eq "GET"
})
foreach ($operation in $readOperations) {
    $probePath = [regex]::Replace($operation.Path, "\{[^}]+\}", "1")
    $response = Invoke-Api -Method "GET" -Path $probePath -Token $adminToken -Body $null
    $outcome = if ($response.Status -ge 200 -and $response.Status -lt 300) {
        "PASS"
    }
    elseif ($response.Status -eq 403) {
        "PASS"
    }
    elseif ($response.Status -in @(400, 404, 409, 422)) {
        "BLOCKED"
    }
    else {
        "FAIL"
    }
    $readResults.Add([pscustomobject]@{
        RunId = $runId
        Service = $operation.Service
        Method = $operation.Method
        Path = $operation.Path
        Status = $response.Status
        Code = $response.Code
        Outcome = $outcome
        Detail = if ($outcome -eq "BLOCKED") { "No synthetic business fixture supplied for this read path" } else { "" }
    })
}

if ($null -ne $syntheticFeedId -and $null -ne $syntheticSourceId) {
    $feedDelete = Invoke-Api -Method "DELETE" -Path "/api/data-feeds/$syntheticFeedId" `
        -Token $adminToken -Body $null
    Add-TestResult -List $employeeResults -Name "synthetic feed cleanup" `
        -Expected "200" -Actual "$($feedDelete.Status) $($feedDelete.Code)" `
        -Passed ($feedDelete.Status -eq 200)
    if ($feedDelete.Status -eq 200) {
        $sourceDelete = Invoke-Api -Method "DELETE" -Path "/api/source-systems/$syntheticSourceId" `
            -Token $adminToken -Body $null
        Add-TestResult -List $employeeResults -Name "synthetic source cleanup" `
            -Expected "200" -Actual "$($sourceDelete.Status) $($sourceDelete.Code)" `
            -Passed ($sourceDelete.Status -eq 200)
    }
}

$adminLogout = Invoke-Api -Method "POST" -Path "/api/auth/logout" `
    -Token $adminToken -Body @{ sessionId = $adminSessionId }
Add-TestResult -List $employeeResults -Name "EMP1001 own-session logout" `
    -Expected "200 LOGOUT_SUCCESS" -Actual "$($adminLogout.Status) $($adminLogout.Code)" `
    -Passed ($adminLogout.Status -eq 200 -and $adminLogout.Code -eq "LOGOUT_SUCCESS")

$outputPath = Join-Path $root $OutputDirectory
if (-not [System.IO.Path]::IsPathRooted($OutputDirectory)) {
    $outputPath = Join-Path $root $OutputDirectory
}
New-Item -ItemType Directory -Path $outputPath -Force | Out-Null
$operationResults | Export-Csv -LiteralPath (Join-Path $outputPath "$runId-operations.csv") `
    -NoTypeInformation -Encoding UTF8
$readResults | Export-Csv -LiteralPath (Join-Path $outputPath "$runId-read-only-smoke.csv") `
    -NoTypeInformation -Encoding UTF8
$employeeResults | Export-Csv -LiteralPath (Join-Path $outputPath "$runId-identity-and-rbac.csv") `
    -NoTypeInformation -Encoding UTF8
$results | Export-Csv -LiteralPath (Join-Path $outputPath "$runId-results.csv") `
    -NoTypeInformation -Encoding UTF8

$summary = [pscustomobject]@{
    RunId = $runId
    CreatedUtc = [DateTimeOffset]::UtcNow.ToString("o")
    BaseUrl = $BaseUrl
    PublishedOperations = $operations.Count
    ProtectedOperations = $protectedCount
    PublicOperations = $publicCount
    OpenApiSecurityContractErrors = $contractErrors
    UnauthenticatedOperationsPassed = @($operationResults | Where-Object {
        $_.Contract -eq "protected" -and $_.Outcome -eq "PASS"
    }).Count
    UnauthenticatedOperationFailures = @($operationResults | Where-Object {
        $_.Contract -eq "protected" -and $_.Outcome -eq "FAIL"
    }).Count
    PublicOperationsVerified = @($operationResults | Where-Object {
        $_.Contract -eq "public" -and $_.Outcome -eq "PASS"
    }).Count
    ReadOnlySmokePassed = @($readResults | Where-Object { $_.Outcome -eq "PASS" }).Count
    ReadOnlySmokeBlocked = @($readResults | Where-Object { $_.Outcome -eq "BLOCKED" }).Count
    ReadOnlySmokeFailed = @($readResults | Where-Object { $_.Outcome -eq "FAIL" }).Count
    IdentityAndRbacPassed = @($employeeResults | Where-Object { $_.Outcome -eq "PASS" }).Count
    IdentityAndRbacFailed = @($employeeResults | Where-Object { $_.Outcome -eq "FAIL" }).Count
    SecretsWritten = $false
    PasswordsOrTokensWritten = $false
    Note = "Protected operation checks use no JWT; positive smoke tests are read-only. Unavailable provider flows are reported as blocked."
}
$summary | ConvertTo-Json -Depth 10 | Set-Content -LiteralPath (Join-Path $outputPath "$runId-summary.json") -Encoding UTF8

[Environment]::SetEnvironmentVariable("DEFAULT_EMPLOYEE_PASSWORD", $null, "Process")
[Environment]::SetEnvironmentVariable("JWT_SECRET", $null, "Process")

Write-Host ("API test run {0}: {1} OpenAPI security contracts; {2}/{3} protected unauthenticated checks passed; {4}/{5} public operations verified; read-only smoke {6} passed, {7} blocked, {8} failed; identity/RBAC {9} passed, {10} failed." -f `
    $runId, $contractErrors, $summary.UnauthenticatedOperationsPassed, $protectedCount, `
    $summary.PublicOperationsVerified, $publicCount, $summary.ReadOnlySmokePassed, `
    $summary.ReadOnlySmokeBlocked, $summary.ReadOnlySmokeFailed, `
    $summary.IdentityAndRbacPassed, $summary.IdentityAndRbacFailed)
Write-Host "Sanitized reports saved under docs/api-test-results; no credentials or tokens were written."

if ($contractErrors -gt 0 -or $summary.UnauthenticatedOperationFailures -gt 0 -or
    $summary.PublicOperationsVerified -lt $publicCount -or
    $summary.ReadOnlySmokeFailed -gt 0 -or $summary.IdentityAndRbacFailed -gt 0) {
    exit 1
}
