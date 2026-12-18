# Eureka Server

Eureka provides service registration and discovery for the BaselTrack
applications. It is infrastructure, not a business microservice.

Local development does not require Eureka credentials:

```powershell
.\baseltrack.ps1
```

Run the command from the repository root. It starts/reuses Eureka and then starts the business services.

Dashboard: `http://localhost:8021/`

Health: `http://localhost:8021/actuator/health`

Registry: `http://localhost:8021/eureka/apps`

Registry authentication can be enabled explicitly with `EUREKA_SECURITY_ENABLED=true` and private
`EUREKA_USERNAME` / `EUREKA_PASSWORD` values. Restrict the local registry to a trusted network.

**Ownership:** The supplied ownership matrix does not assign a Eureka Server
owner; see the [ownership matrix](../project/TEAM_OWNERSHIP.md).
