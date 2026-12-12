# Eureka Server

Start with environment-only credentials:

```powershell
$env:EUREKA_USERNAME='registry'
$env:EUREKA_PASSWORD='replace-with-a-secure-value'
mvn spring-boot:run
```

Dashboard: `http://localhost:8761/`

Health: `http://localhost:8761/actuator/health`

Registry: `http://localhost:8761/eureka/apps`

Use a secure transport outside restricted local development. Do not commit credentials.
