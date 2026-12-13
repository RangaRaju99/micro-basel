param(
    [Parameter(Mandatory = $true)]
    [ValidateSet("build", "push")]
    [string]$Operation,
    [ValidateSet("dev", "stage")]
    [string]$Environment = $env:DEPLOY_ENV,
    [string]$RegistryUrl = $env:REGISTRY_URL,
    [string]$ImageTag = $env:IMAGE_TAG
)

$ErrorActionPreference = "Stop"
$root = Resolve-Path (Join-Path $PSScriptRoot "..")

if ([string]::IsNullOrWhiteSpace($Environment)) {
    $Environment = "dev"
}
if ([string]::IsNullOrWhiteSpace($ImageTag) -and -not [string]::IsNullOrWhiteSpace($env:BUILD_NUMBER)) {
    $ImageTag = "$Environment-$env:BUILD_NUMBER"
}
if ([string]::IsNullOrWhiteSpace($RegistryUrl) -or [string]::IsNullOrWhiteSpace($ImageTag)) {
    $settingsFile = Join-Path $root "deployment\podman\$Environment.env"
    if (-not (Test-Path -LiteralPath $settingsFile -PathType Leaf)) {
        $settingsFile = "$settingsFile.example"
    }
    foreach ($line in Get-Content -LiteralPath $settingsFile) {
        if ($line -match '^\s*REGISTRY_URL\s*=\s*(.*?)\s*$' -and [string]::IsNullOrWhiteSpace($RegistryUrl)) {
            $RegistryUrl = $Matches[1].Trim("'`"")
        }
        if ($line -match '^\s*IMAGE_TAG\s*=\s*(.*?)\s*$' -and [string]::IsNullOrWhiteSpace($ImageTag)) {
            $ImageTag = $Matches[1].Trim("'`"")
        }
    }
}
if ($RegistryUrl -match '^replace-' -or
        $RegistryUrl -notmatch '^[A-Za-z0-9.-]+(?::[0-9]{1,5})?(?:/[A-Za-z0-9._-]+)*$') {
    throw "Registry URL has an invalid format"
}
if ($ImageTag -notmatch '^[A-Za-z0-9_][A-Za-z0-9_.-]{0,127}$') {
    throw "Image tag has an invalid format"
}

$services = @(
    "eureka-server", "api-gateway", "identity-service", "configuration-service",
    "ingestion-service", "calculation-service", "reconciliation-service",
    "reporting-service", "notification-service"
)
$registry = $RegistryUrl.TrimEnd("/")

if ($Operation -eq "push") {
    if ([string]::IsNullOrWhiteSpace($env:REGISTRY_USER) -or
            [string]::IsNullOrEmpty($env:REGISTRY_PASSWORD) -or
            $env:REGISTRY_PASSWORD.Contains("`r") -or
            $env:REGISTRY_PASSWORD.Contains("`n")) {
        throw "Registry credentials are missing or invalid"
    }
    $env:REGISTRY_PASSWORD | & podman login --username $env:REGISTRY_USER --password-stdin $registry
    if ($LASTEXITCODE -ne 0) {
        throw "Podman registry login failed"
    }
}

foreach ($service in $services) {
    $image = "$registry/baseltrack/$service`:$ImageTag"
    if ($Operation -eq "build") {
        $dockerfile = Join-Path $root "$service\Dockerfile"
        & podman build --tag $image --file $dockerfile $root
    }
    else {
        & podman push $image
    }
    if ($LASTEXITCODE -ne 0) {
        throw "Podman $Operation failed for $service"
    }
    Write-Host "Podman $Operation completed for $service."
}
