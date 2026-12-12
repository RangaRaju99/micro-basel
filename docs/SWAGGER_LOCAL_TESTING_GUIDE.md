# Local Swagger Testing Guide

## Before starting

1. Follow `LOCAL_APPLICATION_STARTUP_GUIDE.md`. PostgreSQL, the seven schemas, reviewed tables,
   database grants, and local environment settings must be ready first.
2. Keep `DEVELOPMENT_USER_SEED_ENABLED=false` until employee email/bank-code mappings and
   role-permission assignments are approved. Do not use the example placeholders as credentials.
3. Start Eureka, then Gateway and the selected business services using the PowerShell scripts.
   Do not use Docker or Compose for this local workflow.

## Authenticate and call APIs

1. Open `http://localhost:8080/swagger-ui/index.html`.
2. Select the Identity service and call `POST /api/auth/login` with the provisioned test account:

   ```json
   {
     "username": "EMP1001",
     "password": "<private development password>"
   }
   ```

3. From the response `data`, copy `accessToken`. In Swagger's **Authorize** dialog, paste the
   token; the HTTP Bearer scheme adds the `Bearer` prefix.
4. Choose the relevant service definition and call its Gateway-relative endpoints. Public
   authentication endpoints do not require bearer authorization; protected requests require the
   matching permission and authorized bank scope.
5. Access tokens use the configured short expiration. Use `POST /api/auth/refresh-token` with the
   refresh token to rotate the session tokens when required; do not share or log either token.
6. Never send internal HMAC headers or service signing keys from Swagger.

## Current limitation

The local database has not been verified and employee seeding remains disabled pending private,
approved mappings. Therefore this workflow describes the intended local test sequence; successful
login, live Swagger requests, routing, and end-to-end authorization have not been verified.

Set `SWAGGER_ENABLED=false` to disable Swagger OpenAPI and UI resources in an environment where documentation access is not approved.
