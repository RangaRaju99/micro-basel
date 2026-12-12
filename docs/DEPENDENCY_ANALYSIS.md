# Dependency Analysis

## Current versions

| Component | Current version |
|---|---|
| Java runtime | 21.0.11 |
| Maven compiler target | 17 |
| Maven | 3.9.14 |
| Spring Boot | 4.0.1 |
| Spring Cloud | 2025.1.0 |
| Springdoc | 3.2.1 |
| JJWT | 0.13.0 |
| PostgreSQL driver | managed by Spring Boot |

## Dependency coverage

All nine modules contain the appropriate primary framework dependencies:

- Gateway: WebFlux, Security, Eureka, Actuator, Springdoc, JJWT.
- Business services: Web MVC, Security, Validation, JPA, PostgreSQL, Actuator, Eureka, OpenFeign, LoadBalancer, Springdoc.
- Eureka: Eureka Server, Actuator.

## Missing dependencies/configuration

- JaCoCo 0.8.13 is configured for every module.
- Spring Security Test is declared by the gateway and all seven business services.
- Reactor Test is declared by the gateway.
- API Gateway now declares Spring Cloud LoadBalancer explicitly.
- No Resilience4j dependency.
- No Lombok dependency or annotation processor configuration.
- No MapStruct dependency or annotation processor configuration.
- No dedicated integration-test plugin configuration.
- Root POM now configures compiler, Surefire, Failsafe, and JaCoCo plugins.

## Compatibility concerns

- Spring Boot 4.0.1 and Spring Cloud 2025.1.0 are used together and the project compiles successfully.
- Springdoc 3.2.1 is compatible with the current Spring Boot stack as evidenced by dependency resolution and compilation.
- JJWT 0.13.0 compiles and tests successfully.
- Java 21 runtime is available, but the project target is Java 17. This is acceptable for the current project but should be documented.

## Unnecessary dependencies

- All business services declare OpenFeign and LoadBalancer even when no real downstream endpoint contract exists.
- `ConfigurationClient` exists in every business service, but it is not evidence of a required business dependency.
- Generic package-info files create empty packages without application behavior.

## Recommended stable combination

Retain the current verified combination during subsequent phases unless a specific incompatibility is found:

- Java 17 target with Java 21 runtime.
- Spring Boot 4.0.1.
- Spring Cloud 2025.1.0.
- Springdoc 3.2.1.
- JJWT 0.13.0.

Add only dependencies required by a later phase: JaCoCo, Resilience4j if a real retry/circuit-breaker requirement exists, Spring Security Test, and Lombok/MapStruct only where used.

## Phase 2 changes

- Preserved Spring Boot 4.0.1, Spring Cloud 2025.1.0, Springdoc 3.2.1, and JJWT 0.13.0 because the verified combination remains compatible.
- Added JaCoCo 0.8.13.
- Added Maven Compiler Plugin 3.14.1, Surefire 3.5.4, and Failsafe 3.5.4.
- Did not add Lombok or MapStruct because no current code requires annotation processing.
- Deferred Resilience4j to the phase that implements real downstream communication.

## Phase 7 changes

Eureka Server now includes Spring Security and Spring Security Test. All eight clients retain the
existing Eureka Client dependency and explicit registration/fetch settings. No incompatible discovery
dependency or additional server was introduced.
