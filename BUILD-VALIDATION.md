# Build validation

```json
{
  "endpointCount": 242,
  "services": {
    "identity-service": 35,
    "configuration-service": 30,
    "ingestion-service": 35,
    "reconciliation-service": 38,
    "calculation-service": 31,
    "reporting-service": 41,
    "notification-service": 32
  },
  "javaFiles": 198
}
```

Static checks: endpoint count, Java brace balance, POM XML parse, duplicate method/path check, and ZIP integrity. Run `mvn clean verify` in an environment with Maven and network access to resolve dependencies.
