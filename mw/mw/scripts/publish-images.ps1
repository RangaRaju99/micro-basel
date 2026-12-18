$ErrorActionPreference = 'Stop'
. "$PSScriptRoot/common.ps1"
RequireEnv 'REGISTRY_HOST'; RequireEnv 'IMAGE_TAG'
$verify=if ($env:REGISTRY_TLS_VERIFY -eq 'true') {'true'} else {'false'}
foreach ($service in $Services) {
    $image=ImageRef $service
    & podman push "--tls-verify=$verify" $image
    CheckExit "Registry push failed: $image"
    & podman pull "--tls-verify=$verify" $image
    CheckExit "Registry pull failed: $image"
    Write-Host "[PUBLISHED] $image"
}
