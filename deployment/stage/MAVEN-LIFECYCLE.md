# Maven lifecycle notes for this pipeline

| Goal | What it does | In this package |
|---|---|---|
| validate | Validates project structure and required metadata | Stage 3 |
| compile | Compiles main Java sources | Stage 4 |
| test | Compiles/runs unit tests through Surefire | Stage 6 |
| JaCoCo report | Produces per-module XML coverage reports from the test execution data | Stage 7 |
| package | Packages compiled classes/resources into JARs | Stage 5 (tests skipped) |
| verify | Runs checks bound through the verify phase (often integration tests/Failsafe/plugins) | Optional extension; not run by this pipeline |
| install | Installs artifacts in the local `~/.m2/repository` | Not needed for container deployment |
| deploy | Publishes Maven artifacts to a remote Maven repository | Not the same as Stage container deployment |

Maven writes module JARs under each module's `target/` directory, e.g. `identity-service/target/identity-service-1.0.0.jar`.
The Dockerfile COPY reads that file from the repository-root build context and places it inside the image as `/app/app.jar`.
The image is then tagged with a registry path and immutable tag such as:
`10.23.242.77:5000/baseltrack/identity-service:stage-123`.

The Dockerfile's `ENTRYPOINT` starts `java -jar /app/app.jar` when the container starts.
