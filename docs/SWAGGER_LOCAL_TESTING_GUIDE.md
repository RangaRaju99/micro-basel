# Local Swagger Testing Guide

1. Start Eureka.
2. Start API Gateway and the business services selected for testing.
3. Open `http://localhost:8080/swagger-ui.html`.
4. Select Identity, Configuration, Ingestion, Reconciliation, Calculation, Reporting or Notification.
5. Use the Authorize control for protected APIs and enter only a test JWT.
6. Public authentication routes do not require bearer authorization.
7. Execute business requests through the Gateway-relative server URL.
8. Do not provide internal HMAC headers or service signing keys.

Set `SWAGGER_ENABLED=false` to disable Swagger OpenAPI and UI resources in an environment where documentation access is not approved.
