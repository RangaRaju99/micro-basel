# Dockerfile Standard

Each application Dockerfile is runtime-only. Maven runs once in CI; the image copies the
module's prebuilt `target/<module>-1.0.0.jar` from the backend-root build context into a Java 17
JRE image. Images run as the non-root `spring` user, expose only the application port internally,
and write logs to standard output under the `container` profile.

Build the executable JARs with the verified Maven lifecycle before invoking Podman. The root
`.dockerignore` excludes source, credentials, logs, and unrelated build artifacts while
allowlisting only the nine executable service JARs. Dockerfiles do not compile source, copy `.env`,
or contain credentials. No image build was run while preparing these files.
