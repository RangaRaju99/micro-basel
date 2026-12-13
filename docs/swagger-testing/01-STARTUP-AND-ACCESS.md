# 01 — Startup and Swagger access

## Safe local startup

Run PowerShell from the repository root. These scripts start or reuse healthy services; they do
not require Docker or an external authentication server.

```powershell
.\scripts\start-eureka.ps1 -EnvFile .env
.\scripts\start-business-services.ps1 -EnvFile .env
```

The business-services script starts/reuses Identity, Configuration, Ingestion, Reconciliation,
Calculation, Reporting, Notification, then Gateway. It checks readiness and Eureka registration.
If services are already healthy, do not stop or restart them.

The `.env` file is private runtime configuration. Do not print it, edit it for this test, commit
it, or copy its values into Swagger documentation.

## Readiness checks

Check the registry and service-specific health endpoint before using Swagger:

| Service | Port | Health/readiness path |
|---|---:|---|
| Eureka | 8761 | `/actuator/health` |
| API Gateway | 8080 | `/actuator/health/readiness` |
| Identity | 8081 | `/actuator/health/readiness` |
| Configuration | 8082 | `/actuator/health/readiness` |
| Ingestion | 8083 | `/actuator/health/readiness` |
| Calculation | 8084 | `/actuator/health/readiness` |
| Reconciliation | 8085 | `/actuator/health/readiness` |
| Reporting | 8086 | `/actuator/health/readiness` |
| Notification | 8087 | `/actuator/health/readiness` |

Verify Gateway OpenAPI access without authentication:

```text
http://localhost:8080/v3/api-docs
http://localhost:8080/identity-service/v3/api-docs
http://localhost:8080/configuration-service/v3/api-docs
http://localhost:8080/ingestion-service/v3/api-docs
http://localhost:8080/reconciliation-service/v3/api-docs
http://localhost:8080/calculation-service/v3/api-docs
http://localhost:8080/reporting-service/v3/api-docs
http://localhost:8080/notification-service/v3/api-docs
```

Swagger UI: `http://localhost:8080/swagger-ui/index.html`. If a health or API-doc endpoint is
unavailable, stop and diagnose that service; do not infer that the database or business workflow
is healthy from Swagger UI loading.

## Swagger navigation

Choose the service document from the Swagger UI selector. Calls use Gateway-relative paths (for
example `/api/profile`); do not call service ports directly for an authenticated workflow test.
For bearer authentication and role tests, follow [03 — RBAC and security](03-RBAC-AND-SECURITY.md).

Use `X-Correlation-Id` only as a trace identifier. Gateway may generate one when omitted. Do not
send internal signatures or trusted identity headers.

