# Project Analysis

## Current architecture

The workspace contains nine Maven modules: Eureka Server, API Gateway, and seven business services. Each business service exposes a single `RegulatoryApiController` that delegates to a generic `RegulatoryOperationService`. The generic service persists a `RegulatoryRecord` and returns a generic `ApiResponse`; it does not implement the documented domain workflows.

## Existing services

| Module | Port | Current role |
|---|---:|---|
| eureka-server | 8761 | Eureka infrastructure |
| api-gateway | 8080 | Reactive gateway and JWT validation |
| identity-service | 8081 | Generic identity operations plus partial JWT/signing code |
| configuration-service | 8082 | Generic configuration/audit operations |
| ingestion-service | 8083 | Generic ingestion operations |
| calculation-service | 8084 | Generic calculation operations |
| reconciliation-service | 8085 | Generic reconciliation operations |
| reporting-service | 8086 | Generic reporting operations |
| notification-service | 8087 | Generic query/notification operations |

## Structure and source condition

- All nine modules use `com.baseltrack` and have direct main application classes.
- The root POM aggregates all nine modules.
- There are 207 main Java files and 20 test Java files.
- The seven business services contain 242 route mappings, but they are concentrated in seven generic controllers.
- The expected domain-specific controllers, services, repositories, entities, DTOs, and module separation are mostly absent.
- The project contains `target/` build artifacts and generated test reports; these are ignored by Git.

## Technology stack

- Java 21 runtime with Maven compiler target 17.
- Spring Boot 4.0.1.
- Spring Cloud 2025.1.0.
- Springdoc 3.2.1.
- JJWT 0.13.0.
- Spring Web MVC for business services.
- Spring Cloud Gateway WebFlux for API Gateway.
- Spring Data JPA, PostgreSQL, Hibernate, Jakarta Validation.
- Spring Security, Eureka, OpenFeign, LoadBalancer, Actuator.
- JUnit 5 and Mockito.

## Phase 2 foundation

- The root POM is a parent and aggregator for all nine modules.
- All modules use Java 17 release compilation with Maven compiler parameter metadata enabled.
- Maven Surefire, Failsafe, and JaCoCo are configured at the reactor level.
- API Gateway includes LoadBalancer, Spring Security Test, and Reactor Test.
- All secured services include Spring Security Test.
- The gateway's nine empty package-info-only directories were removed.
- A `scripts/` directory now exists for future non-destructive tooling.
- No service-name subpackages or non-`com.baseltrack` Java packages remain.

## Major architectural issues

1. The 242 APIs are route-level placeholders, not complete business implementations.
2. Authentication endpoints cannot be reached correctly because public gateway requests are forwarded to a downstream filter that requires signed identity headers.
3. Identity, session, refresh-token, password policy, and recovery persistence are incomplete.
4. Business-domain entities and relationships are missing.
5. API responses are inconsistent: each service defines a different `ApiResponse`/`ApiErrorResponse`.
6. Security is partially implemented but lacks active-session verification and complete role/bank authorization.
7. JaCoCo reporting now exists, but meaningful coverage targets remain unmet.
8. Database initialization is limited to schema creation and a generic `regulatory_records` table.
9. Swagger documentation contains only titles and no operation schemas or bearer security configuration.
10. The project has no runtime verification against PostgreSQL, Eureka, Gateway, or a complete end-to-end workflow.

## Verification basis

Analysis was performed from source, POMs, properties, database scripts, test files, existing reports, and the supplied endpoint inventory. `mvn compile` and `mvn test` completed successfully. No database-changing commands or Docker/Podman commands were executed.
