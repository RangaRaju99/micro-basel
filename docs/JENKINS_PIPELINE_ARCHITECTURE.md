# Jenkins Pipeline Architecture

The Windows Jenkins pipeline performs:

1. Checkout.
2. `mvn -B clean verify` (tests and executable JAR packaging).
3. The aggregate JaCoCo gate (95% lines / 90% branches).
4. Archive only executable application JARs and coverage reports.
5. Optional Podman image build from those prebuilt JARs.
6. Optional registry push using `--password-stdin`.
7. Optional DEV or STAGE deployment using a matching secret-file credential.

Container build, push, and deployment parameters default to false. Deployment requires build and
push to be explicitly enabled and selects exactly one environment. The Jenkinsfile does not load
credentials during Maven verification, does not package a second time, and does not print
credential values. Promotion cannot bypass the current coverage gate.
The default image tag is `<environment>-<build-number>`; an explicit override is supported.

Required Jenkins credentials are documented in `JENKINS_CREDENTIALS_MATRIX.md`. Environment
settings under `deployment/podman/` contain no secrets; per-service runtime environment files are
generated temporarily with service-scoped signing keys and removed after Compose consumes them.
