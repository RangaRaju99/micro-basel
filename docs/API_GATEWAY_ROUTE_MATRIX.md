# API Gateway Route Matrix

All 242 business endpoints are grouped into seven discovery routes:

| Service | Destination | API count |
|---|---|---:|
| identity-service | lb://identity-service | 35 |
| configuration-service | lb://configuration-service | 30 |
| ingestion-service | lb://ingestion-service | 35 |
| reconciliation-service | lb://reconciliation-service | 38 |
| calculation-service | lb://calculation-service | 31 |
| reporting-service | lb://reporting-service | 41 |
| notification-service | lb://notification-service | 32 |

Internal endpoints and Eureka APIs are not public routes.
