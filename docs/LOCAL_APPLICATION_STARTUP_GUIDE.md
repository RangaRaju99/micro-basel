# Local Application Startup Guide

1. Preserve the existing `.env`; if absent, copy `.env.example` and fill it privately.
2. Provide PostgreSQL host/port/database and one local application username/password. All seven schemas must already exist and match the reviewed SQL.
3. Generate `BASELTRACK_SECRET` locally with `openssl rand -base64 32`. Do not export the master secret to Java.
4. Reuse or start Eureka with `.\scripts\start-eureka.ps1`. A healthy existing instance is reused;
   local Eureka does not require database or JWT credentials.
5. Optionally verify PostgreSQL using `.\scripts\check-db-readiness.ps1 -ReadOnly`; this runs read-only SELECT checks and requires `psql`.
6. After confirming PostgreSQL and Eureka are ready, run `.\scripts\start-business-services.ps1`.
   It starts services sequentially, injects only the keys each process needs, waits for health,
   readiness, and Eureka registration, then starts Gateway last. Runtime logs and PID evidence are
   saved under `logs/runtime/`.
7. After all services are verified, open `http://localhost:8761/` and
   `http://localhost:8080/swagger-ui/index.html`.

To start one service, use `.\scripts\start-service.ps1 -Service identity-service`. Spring Boot
`.env` loading is not automatic; use these scripts or load the environment through
`scripts/load-env.ps1` for the exact target. Do not disable Hibernate validation or business-service
security. Employee seeding, mail, and outbox are disabled; the scripts do not run SQL or container
commands.
