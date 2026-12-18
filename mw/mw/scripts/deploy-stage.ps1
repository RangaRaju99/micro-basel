param([Parameter(Mandatory=$true)][string]$EnvFilePath)
$ErrorActionPreference = 'Stop'
. "$PSScriptRoot/common.ps1"
if (!(Test-Path -LiteralPath $EnvFilePath)) { throw 'Jenkins stage secret file missing' }
RequireEnv 'REGISTRY_HOST'; RequireEnv 'IMAGE_TAG'
$tag=$env:IMAGE_TAG
$argsBase=@('--env-file',$EnvFilePath,'-f','docker-compose.yaml','-p','baseltrack-stage')
foreach ($service in $Services) {
    & podman image exists (ImageRef $service)
    CheckExit "Required image missing: $service"
}
# Validate without logging expanded secrets.
& podman compose @argsBase config --quiet
CheckExit 'Compose validation failed'
$existing=@(& podman ps -a --format '{{.Names}}')
CheckExit 'Container enumeration failed'
$previous=@()
foreach ($service in $Services) {
    $name="baseltrack-stage-$service"
    if ($existing -contains $name) {
        $ref=(& podman inspect $name --format '{{.Config.Image}}').Trim()
        CheckExit "Cannot inspect $name"
        $prefix="$($env:REGISTRY_HOST)/baseltrack/${service}:"
        if (!$ref.StartsWith($prefix)) { throw "Unexpected previous image for $name" }
        $previous+= $ref.Substring($prefix.Length)
    }
}
if ($previous.Count -ne 0 -and $previous.Count -ne 9) { throw 'Partial prior deployment; manual recovery required' }
$oldTag=$null
if ($previous.Count -eq 9) {
    $unique=@($previous | Select-Object -Unique)
    if ($unique.Count -ne 1) { throw 'Previous deployment has mixed tags; manual recovery required' }
    $oldTag=$unique[0]
    foreach ($service in $Services) {
        $old="$($env:REGISTRY_HOST)/baseltrack/${service}:$oldTag"
        & podman image exists $old
        CheckExit "Rollback image not available: $old"
    }
}
try {
    if ($oldTag) { Compose ($argsBase+@('down')) }
    Compose ($argsBase+@('up','-d'))
    & powershell -NoProfile -ExecutionPolicy Bypass -File "$PSScriptRoot/verify-stage.ps1"
    CheckExit 'Stage verification failed'
    Write-Host "STAGE deployment verified: $tag"
} catch {
    $reason=$_.Exception.Message
    Write-Warning "STAGE deployment failed: $reason"
    if ($oldTag) {
        try {
            Compose ($argsBase+@('down'))
            $env:IMAGE_TAG=$oldTag
            Compose ($argsBase+@('up','-d'))
            & powershell -NoProfile -ExecutionPolicy Bypass -File "$PSScriptRoot/verify-stage.ps1"
            CheckExit 'Rollback verification failed'
            Write-Host "Previous deployment restored: $oldTag"
        } catch { Write-Warning "Rollback failed: $($_.Exception.Message)" }
    }
    throw "Deployment failed: $reason"
} finally { $env:IMAGE_TAG=$tag }
