# Scripts

- `load-env.ps1` reads the private `.env`, validates `BASELTRACK_SECRET`, and derives target-specific
  keys with HKDF-SHA256. It never sets the master key in the process environment.
- `start-eureka.ps1` reuses a healthy local registry, otherwise starts it without database or JWT
  credentials; it verifies health, readiness, the root endpoint, and the registry endpoint.
- `start-service.ps1 -Service <name>` builds a stale/missing artifact, starts one Java process with
  only its required derived keys, records PID/status evidence, and captures persistent stdout/stderr
  logs under `logs/runtime/<service>/`.
- `start-business-services.ps1` starts or reuses services sequentially, waits for health/readiness
  and Eureka registration, and starts Gateway last. It does not seed users.
- `check-db-readiness.ps1` performs read-only connectivity checks.

Startup scripts do not create schemas, run migrations, or seed employees. They require an existing
local database and Eureka instance. A healthy existing Eureka process is never restarted. Review
and apply database scripts separately with explicit authorization.

For manual Maven launch from the same PowerShell window, use:

```powershell
& .\scripts\load-env.ps1 -Service identity-service
mvn -f .\identity-service\pom.xml spring-boot:run
```
