# Eureka Server

Local development does not require Eureka credentials:

```powershell
.\scripts\local\04-start-services.ps1
```

Run the command from the repository root. It starts/reuses Eureka and then starts the business services.

Dashboard: `http://localhost:8761/`

Health: `http://localhost:8761/actuator/health`

Registry: `http://localhost:8761/eureka/apps`

Registry authentication can be enabled explicitly with `EUREKA_SECURITY_ENABLED=true` and private
`EUREKA_USERNAME` / `EUREKA_PASSWORD` values. Restrict the local registry to a trusted network.
