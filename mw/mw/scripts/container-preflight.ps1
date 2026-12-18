$ErrorActionPreference = 'Stop'
. "$PSScriptRoot/common.ps1"
RequireEnv 'REGISTRY_HOST'
if (!(Get-Command podman -ErrorAction SilentlyContinue)) { throw 'Podman CLI not installed' }
& podman --version
CheckExit 'Podman CLI failed'
# Jenkins Pipeline timeout bounds hung SSH/Podman connections.
& podman info --format '{{.Host.Os}}'
CheckExit 'Podman engine unavailable. Check Jenkins Windows service account / Podman machine.'
& podman compose version
CheckExit 'Podman Compose provider unavailable. Install/configure a compatible provider.'
Write-Host '[OK] Podman engine and Compose provider available.'
