# Actuator Configuration

All nine services expose `health`, `info`, and `metrics`. Detailed health is shown only when
authorized, and health probes are enabled. The gateway no longer exposes its internal gateway
endpoint.

## URLs

| Service | Health | Info | Metrics |
|---|---|---|---|
| eureka-server | http://localhost:8761/actuator/health | .../info | .../metrics |
| api-gateway | http://localhost:8080/actuator/health | .../info | .../metrics |
| identity-service | http://localhost:8081/actuator/health | .../info | .../metrics |
| configuration-service | http://localhost:8082/actuator/health | .../info | .../metrics |
| ingestion-service | http://localhost:8083/actuator/health | .../info | .../metrics |
| calculation-service | http://localhost:8084/actuator/health | .../info | .../metrics |
| reconciliation-service | http://localhost:8085/actuator/health | .../info | .../metrics |
| reporting-service | http://localhost:8086/actuator/health | .../info | .../metrics |
| notification-service | http://localhost:8087/actuator/health | .../info | .../metrics |

Business services enable database health. Eureka and the gateway do not add database indicators.
Liveness/readiness probes are configured where supported. Live health and Eureka registration
remain unverified because no services were started and no approved database was available.

Eureka Server's standalone health, dashboard, and registry security were verified at runtime.

Gateway health and registration remain pending live startup verification.

Sensitive endpoints such as `env`, `configprops`, `heapdump`, `threaddump`, `logfile`, and
`shutdown` are not exposed.
