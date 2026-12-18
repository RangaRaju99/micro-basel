$ErrorActionPreference = 'Stop'
$Services = @('api-gateway','eureka-server','identity-service','configuration-service','ingestion-service','calculation-service','reconciliation-service','reporting-service','notification-service')
$Ports = @(8020,8021,8022,8023,8024,8025,8026,8027,8028)
function CheckExit([string]$Message) { if ($LASTEXITCODE -ne 0) { throw "$Message (exit $LASTEXITCODE)" } }
function RequireEnv([string]$Key) { if ([string]::IsNullOrWhiteSpace([Environment]::GetEnvironmentVariable($Key))) { throw "Missing environment variable $Key" } }
function ImageRef([string]$Service) { return "$($env:REGISTRY_HOST)/baseltrack/${Service}:$($env:IMAGE_TAG)" }
# podman compose delegates to a separately installed Compose provider.
function Compose([string[]]$ComposeArgs) { & podman compose @ComposeArgs; CheckExit 'Podman Compose command failed' }
