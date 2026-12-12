# BaselTrack Test Suite

## Generated JUnit 5 and Mockito test count

- Endpoint contract tests: **2178** (`242 endpoints x 9 assertions`)
- Mockito service unit tests: **35**
- API Gateway security tests: **5**
- Eureka Server tests: **3**
- **Total generated test cases: 2221**

The endpoint contract tests are JUnit Jupiter `@TestFactory` dynamic tests, so Maven Surefire reports every endpoint/assertion combination separately. Mockito tests verify persistence, list, not-found, delete, and audit behavior in each business service.

Run all tests:

```bash
mvn clean test
```

Run verification and JaCoCo reporting:

```bash
mvn clean verify
```

Surefire XML reports are produced under each module's `target/surefire-reports` directory. Jenkins publishes these files with `junit '**/target/surefire-reports/*.xml'`.
