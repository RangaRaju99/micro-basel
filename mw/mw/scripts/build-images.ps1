$ErrorActionPreference = 'Stop'
. "$PSScriptRoot/common.ps1"
RequireEnv 'REGISTRY_HOST'; RequireEnv 'IMAGE_TAG'
foreach ($service in $Services) {
    $image=ImageRef $service
    & podman build -f "$service/Dockerfile" -t $image .
    CheckExit "Image build failed: $image"
    & podman image exists $image
    CheckExit "Image missing: $image"
    Write-Host "[BUILT] $image"
}
