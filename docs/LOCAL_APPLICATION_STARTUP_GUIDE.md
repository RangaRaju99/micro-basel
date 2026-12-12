# Local Application Startup Guide

1. Prepare approved PostgreSQL credentials and `.env`.
2. Load `.env` values into the Eclipse or PowerShell process.
3. Start Eureka Server on port 8761.
4. Start API Gateway and business services.
5. Open Eureka at `http://localhost:8761/`.
6. Open Swagger at `http://localhost:8080/swagger-ui/index.html`.

Actual startup remains blocked until approved database access and credentials are available. Do not disable Hibernate validation or security.
