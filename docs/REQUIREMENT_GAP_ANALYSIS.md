# Requirement Gap Analysis

| Requirement | Current implementation | Expected implementation | Gap | Service | Exact files | Priority | Recommended solution | Phase |
|---|---|---|---|---|---|---|---|---|
| Real authentication flow | Generic operation persistence; login is marked authenticated | Credential authentication, BCrypt, token issuance, session creation | Missing | identity-service | `controller/RegulatoryApiController.java`, `service/impl/RegulatoryOperationServiceImpl.java` | P0 | Implement dedicated AuthService and persistence model | 8 |
| Public auth endpoints | Gateway permits auth routes, downstream filter requires identity headers | Public login/recovery routes must enter without trusted identity headers | Incorrect | gateway, identity | `api-gateway/.../SecurityConfig.java`, `identity-service/.../GatewayHeaderAuthenticationFilter.java` | P0 | Add explicit public-route bypass and secure auth controller contracts | 9/8 |
| Refresh-token rotation | Property only; no refresh-token entity/service | Rotating opaque refresh tokens with hashes and revocation | Missing | identity-service | `application.properties`, entity/service packages | P0 | Add RefreshToken entity/repository/service | 8 |
| Session revocation | `UserSession` has only an ID | Active session state, expiry, revocation and gateway verification | Missing | identity-service, gateway | `entity/UserSession.java`, `security/JwtAuthenticationFilter.java` | P0 | Add session repository/service and gateway session validation | 8/9 |
| Logout | Generic operation record | Revoke session and refresh token | Incorrect | identity-service | `controller/RegulatoryApiController.java` | P0 | Implement dedicated logout workflow | 8 |
| Password management | Empty/stub entities | BCrypt policy, history, reset hashes, expiry, lockout | Missing | identity-service | `entity/PasswordPolicy.java`, `entity/PasswordResetToken.java` | P1 | Implement dedicated password domain services and tables | 8 |
| User/role/bank domain | Only generic identity/role/profile placeholders | Complete entities, DTOs, repositories, authorization and bank isolation | Missing | identity-service | `entity/*.java`, `controller/RegulatoryApiController.java` | P1 | Implement module-specific classes | 8 |
| JWT claims | Issuer/audience/algorithm/claims are validated | Same requirements plus active-session verification | Partial | gateway, identity | `security/JwtService.java`, `security/JwtTokenService.java` | P1 | Add session lookup and reject disabled/revoked accounts | 8/9 |
| JWT secret | Environment-backed 32-byte minimum | Securely provisioned shared secret only in identity/gateway | Partial | identity, gateway | `application.properties`, `.env.example` | P1 | Validate startup configuration and rotate placeholders | 8/9 |
| Internal signing | HMAC is implemented with replay cache | Separate secret and service-specific caller policy | Partial | all services | `security/InternalRequestSigner.java` | P1 | Restrict callers per target and add distributed replay protection | 9/16 |
| Gateway RBAC | Broad path patterns only | Exact endpoint/role/permission mapping | Partial | gateway | `config/SecurityConfig.java` | P1 | Map all 242 endpoints and permissions | 9 |
| Downstream authorization | Signed headers create authentication | Method-level and bank-level authorization | Partial | business services | `security/GatewayHeaderAuthenticationFilter.java` | P1 | Add `@PreAuthorize`/`@PostAuthorize` and bank checks | 9-15 |
| API responses | One equivalent `com.baseltrack.response.ApiResponse<T>` in all eight applicable services | One generic contract with consistent fields/builders | Complete for response infrastructure | all applicable services | `response/ApiResponse.java`, `util/ResponseUtil.java` | P1 | Continue domain-specific response DTOs and codes | 4 |
| Exception handling | Minimal handlers | Complete custom exceptions and mappings | Partial | all business services | `exception/GlobalExceptionHandler.java` | P1 | Implement reference-complete handler | 5 |
| Validation | Generic envelope with only remarks size | Operation-specific DTO validation and business validation | Missing | all business services | `dto/request/RegulatoryCommandRequest.java` | P1 | Create operation DTOs and validators | 5 |
| Exception handling | Complete standard handlers, custom exceptions, security and Feign mappings | Domain-specific service behavior | Partial | all business services | `exception/GlobalExceptionHandler.java`, `security/SecurityErrorHandler.java` | P1 | Complete domain validation in later phases | 5 |
| Domain APIs | 242 generic routes | Dedicated domain workflows and persistence | Partial | all business services | `controller/RegulatoryApiController.java` | P1 | Implement service-specific modules | 8-15 |
| Database | Seven schema-qualified domain tables, constraints, indexes and repositories are defined | Live verified schema, constraints, indexes and ownership | Partial | all business services | `database/**`, `src/main/java/com/baseltrack/entity/**` | P1 | Execute reviewed scripts against an approved database | 3 |
| Hibernate | `ddl-auto=update` | Validated schema with controlled migrations | Incorrect | business services | `application.properties` | P1 | Use migration tooling or `validate` after scripts | 3 |
| Feign | Generic configuration clients exist; endpoint contracts are unclear | Real, signed, resilient downstream contracts | Partial | business services | `client/ConfigurationClient.java`, `config/FeignConfig.java` | P1 | Implement only required contracts and error decoding | 16 |
| Swagger | Title-only OpenAPI | Security scheme, tags, schemas, examples and errors | Partial | all services | `config/SwaggerConfig.java` | P2 | Configure complete OpenAPI | 17 |
| Gateway Swagger | Routes aggregate docs | Correct server URLs and protected request flow | Partial | gateway | `application.properties`, `config/SwaggerConfig.java` | P2 | Verify routes and authorization | 17 |
| Actuator | Health/info/metrics exposed | Restricted details and database health | Partial | all services | `application.properties` | P2 | Secure management endpoints | 6 |
| Logging | Standard Logback, trace-aware request logging, safe Feign/error logging | Runtime rollover and live cross-service trace verification | Partial | all services | `filter/CorrelationIdFilter.java`, `logback-spring.xml` | P2 | Verify in live runtime | 6 |
| Tests | 2,230 mostly contract assertions | Approximately 2,500 meaningful behavioral tests | Partial | all services | `src/test/java/**` | P1 | Add domain/security/integration tests | 18 |
| Coverage | JaCoCo configured; 16.26% line and 15.53% branch coverage | 95% line and 90% branch meaningful coverage | Partial | all modules | root `pom.xml` | P1 | Add meaningful domain tests | 18 |
| Environment | `.env.example` exists; `.env` may contain local values | Safe placeholders only and no committed secrets | Partial | root | `.env`, `.env.example`, `.gitignore` | P1 | Audit `.env` and enforce secret scanning | 19 |
| Docker/Jenkins | Docker files and compose exist | Docker inactive; Maven Jenkins pipeline | Partial | root | `docker-compose.yml`, `Jenkinsfile`, Dockerfiles | P2 | Align with required inactive Docker policy | 19 |
| Runtime | Compile/tests succeed | Eureka, PostgreSQL, gateway, Swagger and workflows verified | Blocked | all services | all runtime configuration | P1 | Start services with approved local dependencies | 20 |

## Critical observations

- No API should be considered complete solely from a route mapping.
- The generic operation service can persist arbitrary operation records, which does not satisfy any domain-specific business rule.
- The identity authentication endpoints are currently inaccessible in the intended public flow.
- Direct service access is protected by signatures, but replay state is process-local and not distributed.
