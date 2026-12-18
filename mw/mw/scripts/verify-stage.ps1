param([int]$Attempts=12,[int]$DelaySeconds=10)
$ErrorActionPreference = 'Stop'
. "$PSScriptRoot/common.ps1"
RequireEnv 'REGISTRY_HOST'; RequireEnv 'IMAGE_TAG'
$ids=@{}
foreach ($i in 0..($Services.Count-1)) {
    $service=$Services[$i]; $port=$Ports[$i]
    $name="baseltrack-stage-$service"; $image=ImageRef $service
    $raw=& podman inspect $name --format '{{json .}}'
    CheckExit "Missing container: $name"
    $item=$raw | ConvertFrom-Json
    if (!$item.State.Running) { throw "Container stopped: $name" }
    if ($item.Config.Image -ne $image) { throw "Incorrect image for $name : $($item.Config.Image)" }
    $id=(& podman image inspect $image --format '{{.Id}}').Trim()
    CheckExit "Missing image: $image"
    if ($item.Image -ne $id) { throw "Image ID mismatch for $name" }
    if ($ids.ContainsKey($id)) { throw "Duplicate image ID between $service and $($ids[$id])" }
    $ids[$id]=$service
    $ok=$false
    $path='/actuator/health'
    for ($attempt=1; $attempt -le $Attempts; $attempt++) {
        try {
            $response=Invoke-WebRequest -Uri "http://127.0.0.1:$port$path" -TimeoutSec 5 -UseBasicParsing
            if ([int]$response.StatusCode -ge 200 -and [int]$response.StatusCode -lt 300) { $ok=$true; break }
        } catch { }
        Start-Sleep -Seconds $DelaySeconds
    }
    if (!$ok) { & podman logs --tail 40 $name; throw "Health endpoint failed for $name on port $port" }
    Write-Host "[VERIFIED] $service | $image | $name | $port"
}
if ($ids.Count -ne 9) { throw 'Expected nine distinct service images' }
Write-Host '[OK] All nine services have distinct images, running containers and healthy HTTP endpoints.'
