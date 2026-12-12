# Service Registration Matrix

| Service | Port | Application name | Instance ID | Source configuration | Runtime registration |
|---|---:|---|---|---|---|
| api-gateway | 8080 | api-gateway | api-gateway:${INSTANCE_ID:8080} | Implemented | Not verified |
| identity-service | 8081 | identity-service | identity-service:${INSTANCE_ID:8081} | Implemented | Not verified |
| configuration-service | 8082 | configuration-service | configuration-service:${INSTANCE_ID:8082} | Implemented | Not verified |
| ingestion-service | 8083 | ingestion-service | ingestion-service:${INSTANCE_ID:8083} | Implemented | Not verified |
| calculation-service | 8084 | calculation-service | calculation-service:${INSTANCE_ID:8084} | Implemented | Not verified |
| reconciliation-service | 8085 | reconciliation-service | reconciliation-service:${INSTANCE_ID:8085} | Implemented | Not verified |
| reporting-service | 8086 | reporting-service | reporting-service:${INSTANCE_ID:8086} | Implemented | Not verified |
| notification-service | 8087 | notification-service | notification-service:${INSTANCE_ID:8087} | Implemented | Not verified |

API Gateway uses `lb://` destinations for all seven business services.
