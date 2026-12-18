# Maven lifecycle notes for this pipeline

| Goal | What it does | In this package |
|---|---|---|
| validate | Validates project structure and required metadata | Jenkins stage 2 |
| clean test | Compiles and runs the reactor unit tests through Surefire from a clean workspace | Jenkins stage 2 |
| JaCoCo report | Produces per-module XML coverage reports from the test execution data | Jenkins stage 3 |
| package | Packages compiled classes/resources into executable JARs | Jenkins stage 4 (`-DskipTests`; tests already ran) |
| verify | Runs checks bound through the verify phase (often integration tests/Failsafe/plugins) | Not currently invoked by the Stage pipeline |
| install | Installs artifacts in the local `~/.m2/repository` | Not needed for container deployment |
| deploy | Publishes Maven artifacts to a remote Maven repository | Not the same as Stage container deployment |

Maven writes module JARs under each module's `target/` directory, e.g. `identity-service/target/identity-service-1.0.0.jar`.
The Dockerfile COPY reads that file from the repository-root build context and places it inside the image as `/app/app.jar`.
The image tag is derived from the JAR, its Dockerfile, and `.dockerignore`.
Matching images are reused, while a changed image receives a new fingerprint
tag under the configured registry.

The Dockerfile's `ENTRYPOINT` starts `java -jar /app/app.jar` when the container starts.
